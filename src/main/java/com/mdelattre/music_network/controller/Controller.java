package com.mdelattre.music_network.controller;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import com.mdelattre.music_network.controller.events.PlayPlaylistTrack;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.enums.AlbumType;
import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Controller implements PropertyChangeListener {

	static MadeLogger logger = MadeUtils.getLogger();
	private Model model;
	private SpotifyService sp;
	private String pathCss;
	private String pathDb;
	Preferences prefs = Preferences.userRoot().node(this.getClass().getName());
	private PropertyChangeSupport pcs = Pcs.pcs();

	public Controller(Model model) {
		pcs.addPropertyChangeListener(this);
		this.model = model;
	}

	public void init() {
		this.sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
				Security.ACCESS_TOKEN);
		pathCss = prefs.get("pathCss", "");
		pathDb = prefs.get("pathDb", "");
		pcs.firePropertyChange(Events.LOAD_PATH_CSS, false, pathCss);
		pcs.firePropertyChange(Events.LOAD_PATH_DB, false, pathDb);
		loadModel();
		model.followed = new HashSet<>(sp.getFollowed());
		pcs.firePropertyChange(Events.CONTROLLER_INITIALIZED, false, this);

	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.ARTIST_ID_ENTERED) {
			try {
				addArtist(getIdFromUserInput((String) evt.getNewValue()));
			} catch (Exception e) {
				logger.exception(e);
			}
			return;
		}
		if (evt.getPropertyName() == Events.PLAYLIST_ID_ENTERED) {
			try {
				addPlaylist(getIdFromUserInput((String) evt.getNewValue()));
			} catch (Exception e) {
				logger.exception(e);
			}
			return;
		} else if (evt.getPropertyName() == Events.APP_CLOSING) {
			prefs.put("pathDb", pathDb);
			prefs.put("pathCss", pathCss);
			this.writeModel(model);
		} else if (evt.getPropertyName() == Events.WRITE_PATH_CSS) {
			this.pathCss = (String) evt.getNewValue();
		} else if (evt.getPropertyName() == Events.WRITE_PATH_DB) {
			this.pathDb = (String) evt.getNewValue();
		} else if (evt.getPropertyName() == Events.SAVE_DB) {
			this.writeModel(model);
		} else if (evt.getPropertyName() == Events.LOAD_DB) {
			this.loadModel();
			pcs.firePropertyChange(Events.CONTROLLER_INITIALIZED, false, this);
		} else if (evt.getPropertyName() == Events.PLAY_ALBUM) {
			sp.playAlbum((Album) evt.getNewValue());
		} else if (evt.getPropertyName() == Events.PLAY_ALBUMS) {
			sp.playAlbums((List<Album>) evt.getNewValue());
		} else if (evt.getPropertyName() == Events.PLAY_TRACK) {
			sp.playTrack(((TrackSimplified) evt.getNewValue()).getUri());
		} else if (evt.getPropertyName() == Events.PLAY_TRACKS) {
			List<TrackSimplified> tracks = (List<TrackSimplified>) evt.getNewValue();
			List<String> uris = tracks.stream().map(track -> track.getUri()).collect(Collectors.toList());
			sp.playTracks(uris);
		} else if (evt.getPropertyName() == Events.PLAY_PLAYLIST_TRACK) {
			sp.playTrack(((PlayPlaylistTrack) evt.getNewValue()).getTrack().getTrack().getUri());
		} else if (evt.getPropertyName() == Events.PLAY_PLAYLIST_TRACKS) {
			List<TrackSimplified> tracks = (List<TrackSimplified>) evt.getNewValue();
			List<String> uris = tracks.stream().map(track -> track.getUri()).collect(Collectors.toList());
			sp.playTracks(uris);
		} else if (evt.getPropertyName() == Events.ALBUM_COMPLETED) {
			Album album = (Album) evt.getNewValue();
			for (TrackSimplified track : album.getTracks().getItems()) {
				model.tags.put(track, Tags.KNOW);
				pcs.firePropertyChange(Events.TRACK_CHANGED, null, track);
			}
		} else if (evt.getPropertyName() == Events.ARTIST_GET_TOP_TRACKS) {
			List<Track> tracks = sp.getTopTracks((Artist) evt.getNewValue());
			List<TrackSimplified> simpleTracks = tracks.stream()
					.map(track -> model.tracks.getOrDefault(track.getId(), null)).collect(Collectors.toList());
			pcs.firePropertyChange(Events.TRACKLIST_SET, null, simpleTracks);
		} else if (evt.getPropertyName() == Events.CREATE_ARTIST_PLAYLIST) {
			Artist artist = (Artist) evt.getNewValue();
			List<TrackSimplified> tracks = getArtistTracks(artist);
			Collections.reverse(tracks);
			var playlist = sp.createPlaylist(String.format("mn_%s", artist.getName()), tracks);
			if (playlist != null)
				tracks.stream().forEach(track -> model.tags.put(track, Tags.KNOW));
		} else if (evt.getPropertyName() == Events.CREATE_ARTIST_PLAYLIST_FILTERED) {
			createArtistPlaylistFiltered((Artist) evt.getNewValue());
		} else if (evt.getPropertyName() == Events.GET_PLAYLIST_TRACKS) {
			Playlist playlist = (Playlist) evt.getNewValue();

			// Remove episodes
			List<Track> actualTracks = getPlaylistTracks(playlist).stream().map(track -> (Track) track.getTrack())
					.toList();

			// Remove known
			List<Track> validTracks = actualTracks.stream().filter(track -> model.tracks.get(track.getId()) == null)
					.toList();

			// Get artists IDs filtering out known artists
			List<String> artistIds = validTracks.stream().map(track -> track.getArtists())
					.flatMap(artists -> Arrays.stream(artists)).map(artist -> artist.getId()).distinct()
					.filter(artistId -> model.artists.containsKey(artistId) == false).toList();
			if (artistIds != null) {
				// Get artists from spotify and add placeholders
				List<Artist> artists = sp.getArtists(artistIds);
				artists.forEach(artist -> addPlaceholderArtist(artist));
			}

			// Create TrackSimplifieds then add to model
			List<TrackSimplified> tracks = createTrackSimplifiedFromTracks(validTracks);

			tracks.forEach(track -> model.tracks.putIfAbsent(track.getId(), track));
			pcs.firePropertyChange(Events.PLAYLIST_CHANGED, null, playlist);

		} else if (evt.getPropertyName() == Events.EXTRACT_PLAYLISTS) {
			Artist artist = (Artist) evt.getNewValue();

			System.setProperty("webdriver.chrome.driver", "D:\\chromedriver.exe");
			WebDriver driver = new ChromeDriver();
			driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
			driver.manage().window().maximize();
			driver.get("https://open.spotify.com/artist/" + artist.getId());
			try {
				Thread.sleep(2000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			var doc = Jsoup.parse(driver.getPageSource());
			Elements links = doc.select("a[href]");
			List<Element> links_filtered = links.stream().filter(link -> link.attr("href").contains("playlist"))
					.toList();
			var playlists = links_filtered.stream().map(link -> {
				return link.attr("href").replaceAll("/playlist/", "");
			}).collect(Collectors.toSet());
			playlists.forEach(playlist -> addPlaylist(playlist));
			driver.close();
		} else if (evt.getPropertyName() == Events.CLEAN_PLAYLIST) {
			cleanPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == Events.REFRESH_PLAYLIST) {
			refreshPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == Events.IMPORT_PLAYLIST) {
			importPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == Events.IGNORE_ARTIST) {
			ignoreArtist(model.artists.get(((ArtistSimplified) evt.getNewValue()).getId()));
		} else if (evt.getPropertyName() == Events.MERGE_PLAYLISTS) {
			mergePlaylists((List<Playlist>) evt.getNewValue());
		} else if (evt.getPropertyName() == Events.PLAYLIST_COMPLETED) {
			completePlaylists((Playlist) evt.getNewValue());
		}

	}

	private void completePlaylists(Playlist playlist) {
		getPlaylistTracks(playlist)
				.forEach(track -> model.tags.put(model.tracks.get(track.getTrack().getId()), Tags.KNOW));
		pcs.firePropertyChange(Events.PLAYLIST_CHANGED, null, playlist);
	}

	private void mergePlaylists(List<Playlist> playlists) {
		Playlist target = sp.createPlaylist("mn_merge_" + playlists.get(0).getName(), new ArrayList<>());
		playlists.forEach(playlist -> {
			sp.addItemsToPlaylist(target.getId(), new ArrayList<>(getPlaylistTracks(playlist)));
		});
		addPlaylist(target.getId());
	}

	private void cleanPlaylist(Playlist playlist) {

		Set<PlaylistTrack> toRemove = new HashSet<PlaylistTrack>();

		toRemove.addAll(removeDuplicateByIds(playlist));
		sp.removeItemsFromPlaylist(playlist.getId(), toRemove);
		sp.addItemsToPlaylist(playlist.getId(), toRemove);
		toRemove.clear();

		toRemove.addAll(removeDuplicateByName(playlist));
		toRemove.addAll(keepTagged(playlist, Tags.NEW));
		sp.removeItemsFromPlaylist(playlist.getId(), toRemove);

		refreshPlaylist(playlist);
		pcs.firePropertyChange(Events.PLAYLIST_CHANGED, null, playlist);
	}

	private List<PlaylistTrack> removeDuplicateByName(Playlist playlist) {
		// Remove duplicates via name (within playlist)
		Map<String, PlaylistTrack> uniqueTracks = new TreeMap<>();
		List<PlaylistTrack> tracks = sp.getPlaylistItems(playlist.getId());
		tracks.forEach(track -> {
			if (uniqueTracks.containsKey(track.getTrack().getName()) == false) {
				uniqueTracks.put(track.getTrack().getName(), track);
			}
		});
		List<PlaylistTrack> toRemove = new ArrayList<PlaylistTrack>(tracks);
		toRemove.removeAll(uniqueTracks.values());
		return toRemove;
	}

	private List<PlaylistTrack> removeDuplicateByIds(Playlist playlist) {
		// Find duplicates via ID
		List<PlaylistTrack> tracks = sp.getPlaylistItems(playlist.getId());
		Map<String, PlaylistTrack> uniqueTracks = new TreeMap<>();
		tracks.forEach(track -> {
			if (uniqueTracks.containsKey(track.getTrack().getId()) == false) {
				uniqueTracks.put(track.getTrack().getId(), track);
			}
		});
		List<PlaylistTrack> toRemove = new ArrayList<PlaylistTrack>(tracks);
		toRemove.removeAll(uniqueTracks.values());
		return toRemove;
	}

	private List<PlaylistTrack> keepTagged(Playlist playlist, Tags tag) {
		// Remove duplicates via name (within playlist)
		Map<String, PlaylistTrack> keepTracks = new TreeMap<>();
		List<PlaylistTrack> tracks = sp.getPlaylistItems(playlist.getId());
		tracks.forEach(track -> {
			if (getTagForTrack(model.tracks.get(track.getTrack().getId())) == tag) {
				keepTracks.put(track.getTrack().getName(), track);
			}
		});
		ArrayList<PlaylistTrack> toRemove = new ArrayList<PlaylistTrack>(tracks);
		toRemove.removeAll(keepTracks.values());
		return toRemove;
	}

	private void ignoreArtist(Artist artist) {
		model.ignoredArtists.add(artist);
		pcs.firePropertyChange(Events.ARTIST_CHANGED, null, artist);
	}

	private List<TrackSimplified> getArtistTracks(Artist artist) {
		var albums = model.albumsByArtist.get(artist);
		if (albums != null) {
			List<HashSet<TrackSimplified>> trackss = albums.stream().map(album -> model.tracksByAlbum.get(album))
					.collect(Collectors.toList());
			List<TrackSimplified> tracks = trackss.stream().flatMap(HashSet::stream).collect(Collectors.toList());
			return tracks;
		}
		return new ArrayList<TrackSimplified>();
	}

	private List<TrackSimplified> createTrackSimplifiedFromTracks(List<Track> tracks) {
		return new ArrayList<TrackSimplified>(tracks.stream()
				.map(track -> new TrackSimplified.Builder().setId(track.getId()).setName(track.getName())
						.setUri(track.getUri()).setExplicit(track.getIsExplicit()).setArtists(track.getArtists())
						.build())
				.toList());
	}

	private void createArtistPlaylistFiltered(Artist artist) {

		List<TrackSimplified> allTracks = model.albumsByArtist.get(artist).stream()
				.map(album -> model.tracksByAlbum.get(album)).flatMap(HashSet::stream).toList();

		List<TrackSimplified> albumTracks = model.albumsByArtist.get(artist).stream()
				.filter(album -> album.getAlbumType() == AlbumType.ALBUM).map(album -> model.tracksByAlbum.get(album))
				.flatMap(HashSet::stream).toList();

		List<TrackSimplified> compilTracks = model.albumsByArtist.get(artist).stream()
				.filter(album -> album.getAlbumType() != AlbumType.ALBUM).map(album -> model.tracksByAlbum.get(album))
				.flatMap(HashSet::stream).toList();

		var allowedTracks = new ArrayList<TrackSimplified>();
		var names = new HashSet<String>();

		albumTracks.forEach(track -> {
			if (!names.contains(track.getName())) {
				names.add(track.getName());
				allowedTracks.add(track);
			}
		});
		compilTracks.forEach(compilsTrack -> {
			if (!names.contains(compilsTrack.getName())) {
				names.add(compilsTrack.getName());
				allowedTracks.add(compilsTrack);
			}
		});

		logger.info("Adding %d album tracks and %d compilation tracks (originally %d), total %d tracks.",
				albumTracks.size(), (names.size() - albumTracks.size()), compilTracks.size(), allowedTracks.size());

		var karaokes = allowedTracks.stream().filter(track -> track.getName().contains("Less Vocal"))
				.filter(track -> track.getName().contains("instrumental")).toList();
		allowedTracks.removeAll(karaokes);
		logger.info("Reducing to %d tracks (%d karaoke tracks)", allowedTracks.size(), karaokes.size());

		var lives = allowedTracks.stream().filter(track -> track.getName().contains("Live")).toList();
		allowedTracks.removeAll(lives);
		logger.info("Reducing to %d tracks (%d live tracks)", allowedTracks.size(), lives.size());

		var known = allowedTracks.stream().filter(track -> getTagForTrack(track) != Tags.NEW).toList();
		allowedTracks.removeAll(known);
		logger.info("Reducing to %d tracks (%d known tracks)", allowedTracks.size(), known.size());

		Collections.reverse(allowedTracks);
		var playlist = sp.createPlaylist(String.format("mn_%s", artist.getName()), allowedTracks);
		if (playlist != null) {
			allTracks.forEach(track -> model.tags.put(track, Tags.KNOW));
		}

	}

	private String getIdFromUserInput(String userInput) {
		if (userInput.contains("https://open.spotify.com")) {
			if (userInput.indexOf("?") >= 0)
				userInput = userInput.substring(userInput.lastIndexOf("/") + 1, userInput.indexOf("?"));
			else
				userInput = userInput.substring(userInput.lastIndexOf("/") + 1);
		}
		return userInput;
	}

	private void addArtist(String spId) {
		Artist artist = model.artists.getOrDefault(spId, null);
		if (artist != null) {
			if (model.nonLoadedArtists.contains(artist)) {
				loadArtistDiscography(artist);
				pcs.firePropertyChange(Events.SELECT_ARTIST, null, artist);
			} else {
				logger.info("Artist %s already in the model (%s)", artist.getId(), artist.getName());
				return;
			}
		} else {
			// Try to get artist
			artist = this.sp.getArtist(spId);
			if (artist == null) {
				logger.severe("Couldn't get artist %s", spId);
				return;
			}
			model.artists.put(spId, artist);
			model.similarTo.putIfAbsent(artist, new HashSet<>());
			model.similarFrom.putIfAbsent(artist, new HashSet<>());
			pcs.firePropertyChange(Events.NEW_ARTIST, null, artist);
			loadArtistDiscography(artist);
			pcs.firePropertyChange(Events.SELECT_ARTIST, null, artist);
		}
	}

	private void addPlaylist(String spId) {
		Playlist playlist = model.playlists.getOrDefault(spId, null);
		if (playlist == null) {
			playlist = sp.getPlaylist(spId);
			if (playlist == null) {
				logger.severe("Couldn't get playlist %s", spId);
				return;
			}
			model.playlists.put(spId, playlist);
			var tracks = sp.getPlaylistItems(spId);
			model.playlistTracks.put(playlist, tracks);
			pcs.firePropertyChange(Events.NEW_PLAYLIST, null, playlist);
		} else {
			logger.info("Playlist %s already in model.", playlist.getId());
		}
	}

	private void refreshPlaylist(Playlist playlist) {
		logger.info("Refreshing %s", playlist.getId());
		if (model.playlists.containsKey(playlist.getId()) == false) {
			logger.severe("refreshPlaylist called with unknown playlist");
			return;
		}
		var tracks = sp.getPlaylistItems(playlist.getId()).stream().filter(track -> track.getTrack() instanceof Track)
				.toList();
		model.playlistTracks.put(playlist, tracks);
		pcs.firePropertyChange(Events.UPDATED_PLAYLIST, null, playlist);
	}

	private void importPlaylist(Playlist playlist) {
		List<Track> tracks = model.playlistTracks.get(playlist).stream().map(pTrack -> {
			try {
				return (Track) pTrack.getTrack();
			} catch (Exception e) {
				return null;
			}
		}).toList();
		tracks = new ArrayList<>(tracks);
		while (tracks.remove(null)) {
		}
		List<TrackSimplified> trackSimplifieds = createTrackSimplifiedFromTracks(tracks);
		trackSimplifieds.forEach(track -> model.tracks.putIfAbsent(track.getId(), track));

		ArrayList<TrackSimplified> finalTracks = filterTracks(trackSimplifieds);
		var newPlaylist = sp.createPlaylist(String.format("mn_%s", playlist.getName()), finalTracks);
		if (newPlaylist != null) {
			trackSimplifieds.forEach(track -> model.tags.put(track, Tags.KNOW));
		}
		pcs.firePropertyChange(Events.PLAYLIST_CHANGED, null, playlist);
	}

	private ArrayList<TrackSimplified> filterTracks(List<TrackSimplified> tracks) {
		ArrayList<TrackSimplified> allowedTracks = new ArrayList<>(tracks);
		var karaokes = tracks.stream().filter(track -> track.getName().contains("Less Vocal"))
				.filter(track -> track.getName().contains("instrumental"))
				.filter(track -> track.getName().contains("Instrumental"))
				.filter(track -> track.getName().contains("Off Vocal")).toList();
		allowedTracks.removeAll(karaokes);
		logger.info("Reducing to %d tracks (%d karaoke tracks)", allowedTracks.size(), karaokes.size());

		var lives = allowedTracks.stream().filter(track -> track.getName().contains("Live")).toList();
		allowedTracks.removeAll(lives);
		logger.info("Reducing to %d tracks (%d live tracks)", allowedTracks.size(), lives.size());

		var known = allowedTracks.stream().filter(track -> getTagForTrack(track) != Tags.NEW).toList();
		allowedTracks.removeAll(known);
		logger.info("Reducing to %d tracks (%d known tracks)", allowedTracks.size(), known.size());

		return allowedTracks;
	}

	void writeModel(Object model) {
		try {
			FileOutputStream fileOutputStream = new FileOutputStream(pathDb.toString());
			GZIPOutputStream gz = new GZIPOutputStream(fileOutputStream);
			ObjectOutputStream objectOutputStream = new ObjectOutputStream(gz);
			objectOutputStream.writeObject(model);
			objectOutputStream.flush();
			objectOutputStream.close();
		} catch (Exception e) {
			logger.severe("Couldn't save database at path %s", pathDb);
			logger.exception(e);
		}
	}

	void loadModel() {
		logger.debug("Read database from path %s", pathDb);
		try {
			if (Files.exists(Paths.get(pathDb)) == false) {
				logger.info("Path does not exists: %s, creating new database...", pathDb);
				model = new Model();
			} else {
				FileInputStream fileInputStream = new FileInputStream(pathDb);
				GZIPInputStream gz = new GZIPInputStream(fileInputStream);
				ObjectInputStream objectInputStream = new ObjectInputStream(gz);
				model = (Model) objectInputStream.readObject();
				if (model == null) {
					logger.severe("Couldn't read database at path %s", pathDb);
				}
				objectInputStream.close();
			}

			logger.debug("Loaded %d artists", model.artists.size());
		} catch (Exception e) {
			logger.severe("Couldn't read database at path %s", pathDb);
			logger.exception(e);
		}
	}

	public void loadArtistDiscography(Artist artist) {
		logger.debug("Getting albums for %s", artist.getName());
		model.albumsByArtist.putIfAbsent(artist, new HashSet<Album>());
		model.artistTracksByName.putIfAbsent(artist, new HashSet<String>());
		// List all albumSimplified
		List<AlbumSimplified> albumSimplifieds = new ArrayList<AlbumSimplified>();
		Paging<AlbumSimplified> albumPaging = sp.getSimplifiedAlbums(artist.getId());
		do {
			albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
			if (albumPaging.getNext() == null) {
				break;
			} else {
				albumPaging = sp.getSimplifiedAlbums(artist.getId(), albumPaging.getOffset() + albumPaging.getLimit());
			}
		} while (true);

		// Get albums
		for (AlbumSimplified albumSimplified : albumSimplifieds) {
			Album album = sp.getAlbum(albumSimplified.getId());
			model.albums.putIfAbsent(album.getId(), album);
			model.albumsByArtist.get(artist).add(album);
		}

		// Get tracks
		for (Album album : model.albums.values()) {
			// Add tracks to album
			if (model.tracksByAlbum.containsKey(album) == false) {
				model.tracksByAlbum.put(album, new HashSet<TrackSimplified>());
				model.tracksByAlbum.get(album).addAll(Arrays.asList(album.getTracks().getItems()));
			}
			// Add to reverse lookup map
			for (var track : Arrays.asList(album.getTracks().getItems())) {
				model.trackToAlbum.putIfAbsent(track, album);
			}
			// Add to track map
			for (var track : Arrays.asList(album.getTracks().getItems())) {
				model.tracks.putIfAbsent(track.getId(), track);
			}
			// Check name duplicates
			Set<String> trackNames = model.artistTracksByName.get(artist);
			for (var track : Arrays.asList(album.getTracks().getItems())) {
				if (trackNames.add(track.getName()) == false) {
					model.tags.put(track, Tags.KNOW);
					logger.info("Track %s duplicate", track.getName());
				}
			}

		}
		// Set as loaded
		model.nonLoadedArtists.remove(artist);
		// Get similar artists
		List<Artist> relatedArtists = sp.getRelatedArtists(artist.getId());
		for (Artist relatedArtist : relatedArtists) {
			if (model.artists.containsKey(relatedArtist.getId()) == false) {
				addPlaceholderArtist(relatedArtist);
				model.artists.put(relatedArtist.getId(), relatedArtist);

			}
			model.similarTo.get(artist).add(relatedArtist);
			model.similarFrom.get(relatedArtist).add(artist);
		}
		pcs.firePropertyChange(Events.ARTIST_SELECTED, null, artist);
	}

	private void addPlaceholderArtist(Artist artist) {
		if (model.artists.containsKey(artist.getId()) == true) {
			logger.severe("Trying to add %s as placeholder but it already exists", artist.getName());
		} else {
			model.nonLoadedArtists.add(artist);
			model.artists.put(artist.getId(), artist);
			model.similarTo.putIfAbsent(artist, new HashSet<>());
			model.similarFrom.putIfAbsent(artist, new HashSet<>());
			pcs.firePropertyChange(Events.NEW_ARTIST, null, artist);
		}
	}

	public List<Artist> getArtists() {
		return new ArrayList<Artist>(model.artists.values());
	}

	public List<Playlist> getPlaylists() {
		return new ArrayList<Playlist>(model.playlists.values());
	}

	public Tags getTagForTrack(TrackSimplified track) {
		if (track == null) {
			return Tags.NA;
		} else if (model.tags.get(track) == null) {
			model.tags.put(track, Tags.NEW);
		} else if (model.tags.get(track) == Tags.NEW) {
			boolean hasIgnored = Arrays.stream(track.getArtists())
					.filter(artist -> model.ignoredArtists.contains(model.artists.get(artist.getId())) == false)
					.toList().isEmpty() == true;
			if (hasIgnored) {
				model.tags.put(track, Tags.IGNORED);
			}
		}
		return model.tags.get(track);
	}

	public void rotateTag(TrackSimplified track, boolean direction) {
		Tags tag = getTagForTrack(track);
		switch (tag) {
		case NEW:
			if (direction)
				model.tags.put(track, Tags.KNOW);
			else
				model.tags.put(track, Tags.DISLIKE);
			break;
		case KNOW:
			if (direction)
				model.tags.put(track, Tags.LIKE);
			else
				model.tags.put(track, Tags.NEW);
			break;
		case LIKE:
			if (direction)
				model.tags.put(track, Tags.DISLIKE);
			else
				model.tags.put(track, Tags.KNOW);
			break;
		case DISLIKE:
			if (direction)
				model.tags.put(track, Tags.NEW);
			else
				model.tags.put(track, Tags.LIKE);
			break;
		}
		pcs.firePropertyChange(Events.TRACK_CHANGED, null, track);
	}

	public Set<Album> getAlbumsForArtist(Artist artist) {
		return model.albumsByArtist.getOrDefault(artist, new HashSet<Album>());
	}

	public Album getAlbumForTrack(TrackSimplified track) {
		return model.trackToAlbum.get(track);
	}

	public Album getAlbumFromSimplified(AlbumSimplified albumSimplified) {
		return model.albums.get(albumSimplified.getId());
	}

	public Set<Artist> getSimilarTo(Artist artist) {
		return model.similarTo.getOrDefault(artist, new HashSet<Artist>());
	}

	public Set<Artist> getSimilarFrom(Artist artist) {
		return model.similarFrom.getOrDefault(artist, new HashSet<Artist>());
	}

	public String getAlbumCompletion(Album album) {
		int listened = 0;
		int total = album.getTracks().getItems().length;
		if (total == 0)
			return "N/A";

		for (TrackSimplified track : album.getTracks().getItems()) {
			if (MainWindow.controller().getTagForTrack(track) != Tags.NEW) {
				listened += 1;
			}
		}
		return String.format("%d%%", 100 * listened / total);
	}

	public String getArtistCompletion(Artist artist) {

		int listened = 0;
		int total = 0;
		if (model.nonLoadedArtists.contains(artist)) {
			return "Artist not loaded";
		}
		for (Album album : MainWindow.controller().getAlbumsForArtist(artist)) {
			for (TrackSimplified track : album.getTracks().getItems()) {
				if (getTagForTrack(track) != Tags.NEW) {
					listened += 1;
				}
				total += 1;
			}
		}

		if (total == 0)
			return "N/A";

		return String.format("%d%%", 100 * listened / total);
	}

	public String getPlaylistCompletion(Playlist playlist) {
		try {
			int listened = 0;
			int total = 0;
			if (model.playlistTracks.get(playlist) == null) {
				return "N/A";
			}
			for (PlaylistTrack playlistTrack : model.playlistTracks.get(playlist)) {
				TrackSimplified trackSimplified = model.tracks.getOrDefault(playlistTrack.getTrack().getId(), null);
				if ((trackSimplified != null) && (getTagForTrack(trackSimplified) != Tags.NEW)) {
					listened += 1;
				}
				total += 1;
			}

			if (total == 0)
				return "N/A";

			return String.format("%d%%", 100 * listened / total);
		} catch (Exception e) {
			return "N/A";
		}
	}

	public Album getAlbumForTrack(String id) {
		return model.trackToAlbum.getOrDefault(getTrack(id), null);
	}

	public TrackSimplified getTrack(String id) {
		return model.tracks.get(id);
	}

	public Collection<? extends PlaylistTrack> getPlaylistTracks(Playlist playlist) {
		return model.playlistTracks.getOrDefault(playlist, new ArrayList<>());
	}

	public boolean isFollowed(Artist artist) {
		return model.followed.contains(artist);
	}

	@SuppressWarnings("unchecked")
	public Set<Artist> getArtistsForItems(Collection<? extends Object> items) {
		List<Artist> artists = items.stream().map(item -> {
			if (item instanceof Track) {
				return Arrays.asList(((Track) item).getArtists());
			} else if (item instanceof TrackSimplified) {
				return Arrays.asList(((TrackSimplified) item).getArtists());
			} else if (item instanceof Artist) {
				return Arrays.asList(new Artist[] { (Artist) item });
			} else if (item instanceof Album) {
				return Arrays.asList(((Album) item).getArtists());
			} else {
				return new ArrayList<>();
			}
		}).flatMap(item -> ((List<Artist>) item).stream()).toList();
		return new HashSet<Artist>(artists);
	}

}
