package com.mdelattre.music_network.legacy;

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

import com.mdelattre.music_network.controller.Completion;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.Security;
import com.mdelattre.music_network.controller.SpotifyService;
import com.mdelattre.music_network.controller.Tags;
import com.mdelattre.music_network.controller.events.PlayPlaylistTrack;
import com.mdelattre.music_network.model.Model;

import madeutils.MadeException;
import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.enums.AlbumType;
import se.michaelthelin.spotify.model_objects.AbstractModelObject;
import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class LegacyController implements PropertyChangeListener {

	static MadeLogger logger = MadeUtils.getLogger();
	private static LegacyModel legacyModel;
	private SpotifyService sp;
	private String pathCss;
	private String pathDb;
	Preferences prefs = Preferences.userRoot().node(this.getClass().getName());
	private PropertyChangeSupport pcs = Pcs.pcs();
	private Model model;

	public LegacyController(Model model) {
		this.model = model;
		pcs.addPropertyChangeListener(this);
	}

	public void init() {
		this.sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
				Security.ACCESS_TOKEN);
		pathCss = prefs.get("pathCss", "");
		pathDb = prefs.get("pathDb", "");
		pcs.firePropertyChange(LegacyEvents.LOAD_PATH_CSS, false, pathCss);
		pcs.firePropertyChange(LegacyEvents.LOAD_PATH_DB, false, pathDb);
		loadModel();
		CompletionUtils.setModel(legacyModel);
		TagUtils.setModel(legacyModel);
		legacyModel.followed = new HashSet<>(sp.getFollowed());
		pcs.firePropertyChange(LegacyEvents.CONTROLLER_INITIALIZED, false, this);

	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.ARTIST_ID_ENTERED) {
			try {
				addArtist(getIdFromUserInput((String) evt.getNewValue()));
			} catch (Exception e) {
				logger.exception(e);
			}
			return;
		}
		if (evt.getPropertyName() == LegacyEvents.PLAYLIST_ID_ENTERED) {
			try {
				addPlaylist(getIdFromUserInput((String) evt.getNewValue()));
			} catch (Exception e) {
				logger.exception(e);
			}
			return;
		} else if (evt.getPropertyName() == LegacyEvents.APP_CLOSING) {
			prefs.put("pathDb", pathDb);
			prefs.put("pathCss", pathCss);
			this.writeModel(legacyModel);
		} else if (evt.getPropertyName() == LegacyEvents.WRITE_PATH_CSS) {
			this.pathCss = (String) evt.getNewValue();
		} else if (evt.getPropertyName() == LegacyEvents.WRITE_PATH_DB) {
			this.pathDb = (String) evt.getNewValue();
		} else if (evt.getPropertyName() == LegacyEvents.SAVE_DB) {
			this.writeModel(legacyModel);
		} else if (evt.getPropertyName() == LegacyEvents.LOAD_DB) {
			this.loadModel();
			pcs.firePropertyChange(LegacyEvents.CONTROLLER_INITIALIZED, false, this);
		} else if (evt.getPropertyName() == LegacyEvents.PLAY_ALBUM) {
			sp.playAlbum((Album) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.PLAY_ALBUMS) {
			sp.playAlbums((List<Album>) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.PLAY_TRACK) {
			sp.playTrack(((TrackSimplified) evt.getNewValue()).getUri());
		} else if (evt.getPropertyName() == LegacyEvents.PLAY_TRACKS) {
			List<TrackSimplified> tracks = (List<TrackSimplified>) evt.getNewValue();
			List<String> uris = tracks.stream().map(track -> track.getUri()).collect(Collectors.toList());
			sp.playTracks(uris);
		} else if (evt.getPropertyName() == LegacyEvents.PLAY_PLAYLIST_TRACK) {
			sp.playTrack(((PlayPlaylistTrack) evt.getNewValue()).getTrack().getTrack().getUri());
		} else if (evt.getPropertyName() == LegacyEvents.PLAY_PLAYLIST_TRACKS) {
			List<TrackSimplified> tracks = (List<TrackSimplified>) evt.getNewValue();
			List<String> uris = tracks.stream().map(track -> track.getUri()).collect(Collectors.toList());
			sp.playTracks(uris);
		} else if (evt.getPropertyName() == LegacyEvents.ALBUM_COMPLETED) {
			Album album = (Album) evt.getNewValue();
			for (TrackSimplified track : album.getTracks().getItems()) {
				legacyModel.tags.put(track, Tags.KNOW);
				pcs.firePropertyChange(LegacyEvents.TRACK_CHANGED, null, track);
			}
		} else if (evt.getPropertyName() == LegacyEvents.ARTIST_GET_TOP_TRACKS) {
			List<Track> tracks = sp.getTopTracks((Artist) evt.getNewValue());
			List<TrackSimplified> simpleTracks = tracks.stream()
					.map(track -> legacyModel.tracks.getOrDefault(track.getId(), null)).collect(Collectors.toList());
			pcs.firePropertyChange(LegacyEvents.TRACKLIST_SET, null, simpleTracks);
		} else if (evt.getPropertyName() == LegacyEvents.CREATE_ARTIST_PLAYLIST) {
			Artist artist = (Artist) evt.getNewValue();
			List<TrackSimplified> tracks = getArtistTracks(artist);
			Collections.reverse(tracks);
			var playlist = sp.createPlaylist(String.format("mn_%s", artist.getName()), tracks);
			if (playlist != null)
				tracks.stream().forEach(track -> legacyModel.tags.put(track, Tags.KNOW));
		} else if (evt.getPropertyName() == LegacyEvents.CREATE_ARTIST_PLAYLIST_FILTERED) {
			createArtistPlaylistFiltered((Artist) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.GET_PLAYLIST_TRACKS) {
			Playlist playlist = (Playlist) evt.getNewValue();

			// Remove episodes
			List<Track> actualTracks = getPlaylistTracks(playlist).stream().map(track -> (Track) track.getTrack())
					.toList();

			// Remove known
			List<Track> validTracks = actualTracks.stream()
					.filter(track -> legacyModel.tracks.get(track.getId()) == null).toList();

			// Get artists IDs filtering out known artists
			List<String> artistIds = validTracks.stream().map(track -> track.getArtists())
					.flatMap(artists -> Arrays.stream(artists)).map(artist -> artist.getId()).distinct()
					.filter(artistId -> legacyModel.artists.containsKey(artistId) == false).toList();
			if (artistIds != null) {
				// Get artists from spotify and add placeholders
				List<Artist> artists = sp.getArtists(artistIds);
				artists.forEach(artist -> addPlaceholderArtist(artist));
			}

			// Create TrackSimplifieds then add to model
			List<TrackSimplified> tracks = createTrackSimplifiedFromTracks(validTracks);

			tracks.forEach(track -> legacyModel.tracks.putIfAbsent(track.getId(), track));
			pcs.firePropertyChange(LegacyEvents.PLAYLIST_CHANGED, null, playlist);

		} else if (evt.getPropertyName() == LegacyEvents.EXTRACT_PLAYLISTS) {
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
		} else if (evt.getPropertyName() == LegacyEvents.CLEAN_PLAYLIST) {
			cleanPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.REFRESH_PLAYLIST) {
			refreshPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.IMPORT_PLAYLIST) {
			importPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.IGNORE_ARTIST) {
			ignoreArtist(legacyModel.artists.get(((ArtistSimplified) evt.getNewValue()).getId()));
		} else if (evt.getPropertyName() == LegacyEvents.MERGE_PLAYLISTS) {
			mergePlaylists((List<Playlist>) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.PLAYLIST_COMPLETED) {
			completePlaylists((Playlist) evt.getNewValue());
		}

	}

	private void completePlaylists(Playlist playlist) {
		getPlaylistTracks(playlist)
				.forEach(track -> legacyModel.tags.put(legacyModel.tracks.get(track.getTrack().getId()), Tags.KNOW));
		pcs.firePropertyChange(LegacyEvents.PLAYLIST_CHANGED, null, playlist);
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
		pcs.firePropertyChange(LegacyEvents.PLAYLIST_CHANGED, null, playlist);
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
			if (getTagForTrack(legacyModel.tracks.get(track.getTrack().getId())) == tag) {
				keepTracks.put(track.getTrack().getName(), track);
			}
		});
		ArrayList<PlaylistTrack> toRemove = new ArrayList<PlaylistTrack>(tracks);
		toRemove.removeAll(keepTracks.values());
		return toRemove;
	}

	private void ignoreArtist(Artist artist) {
		legacyModel.ignoredArtists.add(artist);
		pcs.firePropertyChange(LegacyEvents.ARTIST_CHANGED, null, artist);
	}

	private List<TrackSimplified> getArtistTracks(Artist artist) {
		var albums = legacyModel.albumsByArtist.get(artist);
		if (albums != null) {
			List<HashSet<TrackSimplified>> trackss = albums.stream().map(album -> legacyModel.tracksByAlbum.get(album))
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

		List<TrackSimplified> allTracks = legacyModel.albumsByArtist.get(artist).stream()
				.map(album -> legacyModel.tracksByAlbum.get(album)).flatMap(HashSet::stream).toList();

		List<TrackSimplified> albumTracks = legacyModel.albumsByArtist.get(artist).stream()
				.filter(album -> album.getAlbumType() == AlbumType.ALBUM)
				.map(album -> legacyModel.tracksByAlbum.get(album)).flatMap(HashSet::stream).toList();

		List<TrackSimplified> compilTracks = legacyModel.albumsByArtist.get(artist).stream()
				.filter(album -> album.getAlbumType() != AlbumType.ALBUM)
				.map(album -> legacyModel.tracksByAlbum.get(album)).flatMap(HashSet::stream).toList();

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
			allTracks.forEach(track -> legacyModel.tags.put(track, Tags.KNOW));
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
		Artist artist = legacyModel.artists.getOrDefault(spId, null);
		if (artist != null) {
			if (legacyModel.nonLoadedArtists.contains(artist)) {
				loadArtistDiscography(artist);
				pcs.firePropertyChange(LegacyEvents.SELECT_ARTIST, null, artist);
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
			legacyModel.artists.put(spId, artist);
			legacyModel.similarTo.putIfAbsent(artist, new HashSet<>());
			legacyModel.similarFrom.putIfAbsent(artist, new HashSet<>());
			pcs.firePropertyChange(LegacyEvents.NEW_ARTIST, null, artist);
			loadArtistDiscography(artist);
			pcs.firePropertyChange(LegacyEvents.SELECT_ARTIST, null, artist);
		}
	}

	private void addPlaylist(String spId) {
		Playlist playlist = legacyModel.playlists.getOrDefault(spId, null);
		if (playlist == null) {
			playlist = sp.getPlaylist(spId);
			if (playlist == null) {
				logger.severe("Couldn't get playlist %s", spId);
				return;
			}
			legacyModel.playlists.put(spId, playlist);
			var tracks = sp.getPlaylistItems(spId);
			legacyModel.playlistTracks.put(playlist, tracks);
			pcs.firePropertyChange(LegacyEvents.NEW_PLAYLIST, null, playlist);
		} else {
			logger.info("Playlist %s already in model.", playlist.getId());
		}
	}

	private void refreshPlaylist(Playlist playlist) {
		logger.info("Refreshing %s", playlist.getId());
		if (legacyModel.playlists.containsKey(playlist.getId()) == false) {
			logger.severe("refreshPlaylist called with unknown playlist");
			return;
		}
		var tracks = sp.getPlaylistItems(playlist.getId()).stream().filter(track -> track.getTrack() instanceof Track)
				.toList();
		legacyModel.playlistTracks.put(playlist, tracks);
		pcs.firePropertyChange(LegacyEvents.UPDATED_PLAYLIST, null, playlist);
	}

	private void importPlaylist(Playlist playlist) {
		List<Track> tracks = legacyModel.playlistTracks.get(playlist).stream().map(pTrack -> {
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
		trackSimplifieds.forEach(track -> legacyModel.tracks.putIfAbsent(track.getId(), track));

		ArrayList<TrackSimplified> finalTracks = filterTracks(trackSimplifieds);
		var newPlaylist = sp.createPlaylist(String.format("mn_%s", playlist.getName()), finalTracks);
		if (newPlaylist != null) {
			trackSimplifieds.forEach(track -> legacyModel.tags.put(track, Tags.KNOW));
		}
		addPlaylist(newPlaylist.getId());
		pcs.firePropertyChange(LegacyEvents.PLAYLIST_CHANGED, null, playlist);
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
				legacyModel = new LegacyModel();
			} else {
				FileInputStream fileInputStream = new FileInputStream(pathDb);
				GZIPInputStream gz = new GZIPInputStream(fileInputStream);
				ObjectInputStream objectInputStream = new ObjectInputStream(gz);
				legacyModel = (LegacyModel) objectInputStream.readObject();
				if (legacyModel == null) {
					logger.severe("Couldn't read database at path %s", pathDb);
				}
				objectInputStream.close();
			}

			logger.debug("Loaded %d artists", legacyModel.artists.size());
		} catch (Exception e) {
			logger.severe("Couldn't read database at path %s", pathDb);
			logger.exception(e);
		}
	}

	public void loadArtistDiscography(Artist artist) {
		logger.debug("Getting albums for %s", artist.getName());
		legacyModel.albumsByArtist.putIfAbsent(artist, new HashSet<Album>());
		legacyModel.artistTracksByName.putIfAbsent(artist, new HashSet<String>());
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
			legacyModel.albums.putIfAbsent(album.getId(), album);
			legacyModel.albumsByArtist.get(artist).add(album);
		}

		// Get tracks
		for (Album album : legacyModel.albums.values()) {
			// Add tracks to album
			if (legacyModel.tracksByAlbum.containsKey(album) == false) {
				legacyModel.tracksByAlbum.put(album, new HashSet<TrackSimplified>());
				legacyModel.tracksByAlbum.get(album).addAll(Arrays.asList(album.getTracks().getItems()));
			}
			// Add to reverse lookup map
			for (var track : Arrays.asList(album.getTracks().getItems())) {
				legacyModel.trackToAlbum.putIfAbsent(track, album);
			}
			// Add to track map
			for (var track : Arrays.asList(album.getTracks().getItems())) {
				legacyModel.tracks.putIfAbsent(track.getId(), track);
			}
			// Check name duplicates
			Set<String> trackNames = legacyModel.artistTracksByName.get(artist);
			for (var track : Arrays.asList(album.getTracks().getItems())) {
				if (trackNames.add(track.getName()) == false) {
					legacyModel.tags.put(track, Tags.KNOW);
					logger.info("Track %s duplicate", track.getName());
				}
			}

		}
		// Set as loaded
		legacyModel.nonLoadedArtists.remove(artist);
		// Get similar artists
		List<Artist> relatedArtists = sp.getRelatedArtists(artist.getId());
		for (Artist relatedArtist : relatedArtists) {
			if (legacyModel.artists.containsKey(relatedArtist.getId()) == false) {
				addPlaceholderArtist(relatedArtist);
				legacyModel.artists.put(relatedArtist.getId(), relatedArtist);

			}
			legacyModel.similarTo.get(artist).add(relatedArtist);
			legacyModel.similarFrom.get(relatedArtist).add(artist);
		}
		pcs.firePropertyChange(LegacyEvents.ARTIST_SELECTED, null, artist);
	}

	private void addPlaceholderArtist(Artist artist) {
		if (legacyModel.artists.containsKey(artist.getId()) == true) {
			logger.severe("Trying to add %s as placeholder but it already exists", artist.getName());
		} else {
			legacyModel.nonLoadedArtists.add(artist);
			legacyModel.artists.put(artist.getId(), artist);
			legacyModel.similarTo.putIfAbsent(artist, new HashSet<>());
			legacyModel.similarFrom.putIfAbsent(artist, new HashSet<>());
			pcs.firePropertyChange(LegacyEvents.NEW_ARTIST, null, artist);
		}
	}

	public List<Artist> getArtists() {
		return new ArrayList<Artist>(legacyModel.artists.values());
	}

	public List<Playlist> getPlaylists() {
		return new ArrayList<Playlist>(legacyModel.playlists.values());
	}

	public Set<Album> getAlbumsForArtist(Artist artist) {
		return legacyModel.albumsByArtist.getOrDefault(artist, new HashSet<Album>());
	}

	public Album getAlbumForTrack(TrackSimplified track) {
		return legacyModel.trackToAlbum.get(track);
	}

	public Album getAlbumFromSimplified(AlbumSimplified albumSimplified) {
		return legacyModel.albums.get(albumSimplified.getId());
	}

	public Set<Artist> getSimilarTo(Artist artist) {
		return legacyModel.similarTo.getOrDefault(artist, new HashSet<Artist>());
	}

	public Set<Artist> getSimilarFrom(Artist artist) {
		return legacyModel.similarFrom.getOrDefault(artist, new HashSet<Artist>());
	}

	public Completion getCompletion(AbstractModelObject item) {
		if (item instanceof Playlist)
			return CompletionUtils.getPlaylistCompletion((Playlist) item);
		if (item instanceof Artist)
			return CompletionUtils.getArtistCompletion((Artist) item);
		if (item instanceof Album)
			return CompletionUtils.getAlbumCompletion((Album) item);
		throw new MadeException("getCompletion called with unsupported type");
	}

	public Tags getTagForTrack(TrackSimplified track) {
		return TagUtils.getTagForTrack(track);
	}

	public void rotateTag(TrackSimplified track, boolean direction) {
		TagUtils.rotateTag(track, direction);
		pcs.firePropertyChange(LegacyEvents.TRACK_CHANGED, null, track);
	}

	public Album getAlbumForTrack(String id) {
		return legacyModel.trackToAlbum.getOrDefault(getTrack(id), null);
	}

	public TrackSimplified getTrack(String id) {
		return legacyModel.tracks.get(id);
	}

	public Collection<? extends PlaylistTrack> getPlaylistTracks(Playlist playlist) {
		return legacyModel.playlistTracks.getOrDefault(playlist, new ArrayList<>());
	}

	public boolean isFollowed(Artist artist) {
		return legacyModel.followed.contains(artist);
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

	public static LegacyModel getModel() {
		return legacyModel;
	}

	public Completion getCompletion(com.mdelattre.music_network.model.Artist artist) {
		return new Completion(0, 0);
	}

	public boolean isFollowed(com.mdelattre.music_network.model.Artist artist) {
		// TODO Auto-generated method stub
		return false;
	}

}
