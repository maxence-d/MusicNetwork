package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.Main.time;
import static com.mdelattre.music_network.controller.Converters.toAlbum;
import static com.mdelattre.music_network.controller.Converters.toArtist;
import static com.mdelattre.music_network.controller.Converters.toPlaylist;
import static com.mdelattre.music_network.controller.Converters.toTrack;
import static com.mdelattre.music_network.controller.Pcs.pcs;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JOptionPane;

import org.apache.hc.core5.http.ParseException;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.stmt.DeleteBuilder;
import com.j256.ormlite.stmt.UpdateBuilder;
import com.mdelattre.music_network.Main;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.PlaylistTrack;
import com.mdelattre.music_network.model.Track;
import com.mdelattre.music_network.view.GuiEvents;

import madeutils.HashBag;
import madeutils.MadeException;
import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified;
import se.michaelthelin.spotify.model_objects.specification.SavedTrack;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Controller {

	static MadeLogger logger = MadeUtils.getLogger();
	private SpotifyService sp;
	private Model model;

	public Controller(Model model) {
		this.model = model;
	}

	public Controller setSp(SpotifyService sp) {
		this.sp = sp;
		return this;
	}

	/**
	 * Create an empty Artist from its ID, or return it if existing.
	 * 
	 * @param spId
	 * @return
	 * @throws IOException
	 * @throws SpotifyWebApiException
	 * @throws ParseException
	 * @throws SQLException
	 */
	public <T> Artist getOrMakeArtist(T spId) throws ParseException, SpotifyWebApiException, IOException, SQLException {
		// Get or make from raw ID
		if (spId instanceof String id) {
			Artist artist = model.getArtist(id);
			return (artist != null) ? artist : model.addArtist(Converters.toArtist(sp.getArtist(id)));
		}
		// Get or make from ArtistSimplified
		else if (spId instanceof ArtistSimplified as) {
			Artist artist = model.getArtist(as.getId());
			return (artist != null) ? artist : model.addArtist(Converters.toArtist(as));
		}
		// Get or make from Artist
		else if (spId instanceof se.michaelthelin.spotify.model_objects.specification.Artist as) {
			Artist artist = model.getArtist(as.getId());
			return (artist != null) ? artist : model.addArtist(Converters.toArtist(as));
		} else
			throw new MadeException("Unsuported input type");
	}

	public void markTracksCompleted(Collection<Track> tracks) {
		long start = time();
		logger.info("Marking tracks completed: %s", tracks);

		Set<Artist> artists = new HashSet<>();
		Set<Album> albums = new HashSet<>();
		Set<Playlist> playlists = new HashSet<>();

		tracks.forEach(track -> {
			track.setTag(Tags.KNOW);
			model.patchTrack(track);
			model.getArtistsForTrack(track).forEach(artisttrack -> {
				artists.add(artisttrack.getArtist());
			});
			model.getPlaylistsForTrack(track).forEach(playlisttrack -> {
				playlists.add(playlisttrack.getPlaylist());
			});
			albums.add(track.getAlbum());
		});
		// logger.info(time() - start);

		artists.forEach(artist -> {
			artist.setCompletion(CompletionUtils.getCompletion(model.getTracksForArtist(artist)));
			model.patchArtist(artist);
		});
		// logger.info(time() - start);

		playlists.forEach(playlist -> {
			playlist.setCompletion(CompletionUtils.getCompletion(model.getTracksForPlaylist(playlist)));
			model.patchPlaylist(playlist);
		});

		// logger.info(time() - start);
		albums.forEach(album -> {
			album.setCompletion(
					CompletionUtils.getCompletion(Arrays.asList(album.getTracks().toArray(new Track[] {}))));
			model.patchAlbum(album);
		});
		// logger.info(time() - start);

	}

	public void refreshFollowed() {
		try {
			Set<String> followed = new HashSet<>(sp.getFollowed().stream().map(artist -> artist.getId()).toList());

			for (String spId : followed) {
				if (model.getArtist(spId) == null) {
					inputArtist(spId);
				}
			}

			for (Artist artist : model.getArtists()) {
				if (followed.contains(artist.getId()) && !artist.isFollowed()) {
					artist.setFollowed(true);
					model.patchArtist(artist);
				} else if (!followed.contains(artist.getId()) && artist.isFollowed()) {
					artist.setFollowed(false);
					model.patchArtist(artist);
				}
			}
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	public void inputArtist(String text) {
		Artist artist;
		try {
			artist = getOrMakeArtist(Sanitizers.cleanUserInput(text));
			loadArtist(artist);
		} catch (ParseException | SpotifyWebApiException | IOException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void inputPlaylist(String text) {
		try {
			loadPlaylist(sp.getPlaylist(Sanitizers.cleanUserInput(text)));
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Create an empty Album, or return it if existing.
	 * 
	 * @param spId
	 * @return
	 */
	public Album createAlbum(String spId) {
		try {
			return createAlbum(sp.getAlbum(spId));
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}
	}

	/**
	 * Create an empty Album, or return it if existing.
	 * 
	 * @param spId
	 * @return
	 */
	public Album createAlbum(AlbumSimplified albumSimplified) {
		logger.fine("createAlbum: %s", albumSimplified);
		try {
			Album album = model.getAlbum(albumSimplified.getId());
			return (album != null) ? album : model.addAlbum(toAlbum(albumSimplified));
		} catch (Exception e) {
			logger.exception(e);
		}
		return null;
	}

	public Album createAlbum(se.michaelthelin.spotify.model_objects.specification.Album spAlbum) {
		logger.fine("createAlbum: %s", spAlbum);
		try {
			Album album = model.getAlbum(spAlbum.getId());
			return (album != null) ? album : model.addAlbum(Converters.toAlbum(spAlbum));
		} catch (Exception e) {
			logger.exception(e);
		}
		return null;
	}

	/**
	 * Create a Track from a TrackSimplified, or return if existing.
	 * 
	 * @param trackSimplified
	 * @return
	 */
	public Track createTrack(TrackSimplified trackSimplified) {
		logger.fine("createTrack: %s", trackSimplified.getId());
		try {
			Track track = model.getTrack(trackSimplified.getId());
			return (track != null) ? track : model.addTrack(toTrack(trackSimplified));
		} catch (Exception e) {
			logger.exception(e);
		}
		return null;
	}

	/**
	 * Create a Track from a Track, or return if existing.
	 * 
	 * @param spTrack
	 * @return
	 */
	public Track createTrack(se.michaelthelin.spotify.model_objects.specification.Track spTrack) {
		logger.fine("createTrack: %s", spTrack.getId());
		try {
			Track track = model.getTrack(spTrack.getId());
			return (track != null) ? track : model.addTrack(toTrack(spTrack));
		} catch (Exception e) {
			logger.exception(e);
		}
		return null;
	}

	/**
	 * Add a SpTrack to the model, and link it to its artists
	 * 
	 * @param trackSimplified
	 * @return
	 */
	public Track loadTrack(TrackSimplified trackSimplified) {
		logger.fine("loadTrack: %s", trackSimplified);
		try {
			Track track = createTrack(trackSimplified);
			List<ArtistSimplified> artists = new ArrayList<>();
			for (ArtistSimplified artist : trackSimplified.getArtists()) {
				model.linkArtistTrack(getOrMakeArtist(artist), track);
				artists.add(artist);
			}

			List<String> artistIds = artists.stream().map(at -> at.getId()).toList();
			List<String> artistNames = artists.stream().map(at -> at.getName()).toList();
			track.setArtistIds(String.join(":", artistIds));
			track.setArtistNames(String.join(":", artistNames));

			track = model.patchTrack(track);
			return track;
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}

	}

	public List<Track> loadTracks(List<String> ids, boolean markCompleted) {
		try {
			ids = new ArrayList<>(ids);
			// Filter loaded tracks
			Dao<Track, String> dao = model.getDao(Track.class);
			List<String> toRemove = dao.query(
					dao.queryBuilder().selectColumns("Id").where().eq("Shallow", 0).and().in("Id", ids).prepare())
					.stream().map(r -> r.getId()).toList();
			ids.removeAll(toRemove);

			logger.info("Loading %d tracks...", ids.size());
			// Get new tracks from SP
			long start = System.currentTimeMillis();
			logger.info("Get from Spotify", ids.size());
			List<se.michaelthelin.spotify.model_objects.specification.Track> spTracks = sp.getTracks(ids);

			// Load new tracks
			logger.info("Load each tracks...", ids.size());
			spTracks.forEach(track -> loadTrack(track, false));

			if (markCompleted) {
				logger.info("Mark tracks read...", ids.size());
				UpdateBuilder<Track, String> ub = dao.updateBuilder();
				ub.updateColumnValue("Tag", Tags.KNOW);
				ub.where().in("Id", ids);
				dao.update(ub.prepare());
			}

			return null;
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}
	}

	/**
	 * Add a SpTrack to the model, and link it to its artists and album
	 * 
	 * @param spTrack
	 * @return
	 */
	public Track loadTrack(se.michaelthelin.spotify.model_objects.specification.Track spTrack, boolean markCompleted) {
		logger.fine("loadTrack: %s", spTrack);
		try {
			Track track = createTrack(spTrack);
			for (ArtistSimplified artist : spTrack.getArtists()) {
				model.linkArtistTrack(getOrMakeArtist(artist), track);
			}
			Album album = createAlbum(spTrack.getAlbum());
			track.setAlbum(album);
			track.setShallow(false);
			if (markCompleted == true)
				track.setTag(Tags.KNOW);

			List<String> artistIds = Arrays.stream(spTrack.getArtists()).map(at -> at.getId()).toList();
			List<String> artistNames = Arrays.stream(spTrack.getArtists()).map(at -> at.getName()).toList();
			track.setArtistIds(String.join(":", artistIds));
			track.setArtistNames(String.join(":", artistNames));

			track = model.patchTrack(track);
			return track;
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}
	}

	/**
	 * Add a SpAlbum to the model, and link it to its artists. Iterates each track
	 * and call loadTrack on each track.
	 * 
	 * @param albumSimplified
	 */
	public Album loadAlbum(AlbumSimplified albumSimplified) {
		logger.fine("loadAlbum: %s", albumSimplified);
		try {
			Album album = createAlbum(albumSimplified);
			for (ArtistSimplified artist : albumSimplified.getArtists()) {
				model.linkArtistAlbum(getOrMakeArtist(artist), album);
			}
			List<TrackSimplified> albumTracks = sp.getAlbumTracks(albumSimplified.getId());
			for (TrackSimplified spTrack : albumTracks) {
				Track track = loadTrack(spTrack);
				if (track != null) {
					track.setAlbum(album);
					model.patchTrack(track);
					// Make sure to credit uncredited artists
					for (ArtistSimplified spArtist : spTrack.getArtists()) {
						model.linkArtistAlbum(getOrMakeArtist(spArtist), album);
						model.linkArtistTrack(getOrMakeArtist(spArtist), track);
					}
				}
			}
			album.setShallow(false);
			album.setCount(albumTracks.size());
			album.setCompletion(
					CompletionUtils.getCompletion(Arrays.asList(album.getTracks().toArray(new Track[] {}))));
			album = model.patchAlbum(album);
			return album;
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}
	}

	/**
	 * Add a Artist to the model, and fully load it.
	 * 
	 * @param spArtist
	 */
	public void loadArtist(Artist artist, boolean force) throws Exception {
		logger.fine("loadArtist: %s", artist);
		try {
			logger.info("Loading %s", artist.getName());
			List<AlbumSimplified> albumSimplifieds = sp.getSimplifiedAlbums(artist.getId());

			if (force == false)
				albumSimplifieds = albumSimplifieds.stream().filter(spAlbum -> {
					Album album = createAlbum(spAlbum);
					return album.isShallow();
				}).toList();

			for (AlbumSimplified albumSimplified : albumSimplifieds) {
				Album album = loadAlbum(albumSimplified);
				model.linkArtistAlbum(artist, album);
				for (Track track : album.getTracks()) {
					model.linkArtistTrack(artist, track);
				}
			}

			artist.setShallow(false);
			var tracks = model.getTracksForArtist(artist);
			artist.setCompletion(CompletionUtils.getCompletion(tracks));
			artist.setTrackCount(tracks.size());

			List<Artist> relatedArtists = sp.getRelatedArtists(artist.getId()).stream().map(a -> {
				try {
					return getOrMakeArtist(a);
				} catch (ParseException | SpotifyWebApiException | IOException | SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					return null;
				}
			}).toList();

			for (Artist relatedArtist : relatedArtists) {
				model.linkArtistArtist(artist, relatedArtist);
			}

			artist = model.patchArtist(artist);
			logger.info("Done.");

		} catch (Exception e) {
			logger.exception(e);
		}
	}

	public void loadArtist(Artist artist) {
		try {
			loadArtist(artist, false);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Create an empty Playlist, or return it if existing.
	 * 
	 * @param spId
	 * @return
	 */
	public Playlist createPlaylist(String spId) {
		try {
			return createPlaylist(sp.getPlaylist(spId));
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}
	}

	/**
	 * Create an empty Playlist, or return it if existing.
	 * 
	 * @param spId
	 * @return
	 */
	public Playlist createPlaylist(se.michaelthelin.spotify.model_objects.specification.Playlist playlistSimplified) {
		logger.fine("createPlaylist: %s", playlistSimplified);
		try {
			Playlist playlist = model.getPlaylist(playlistSimplified.getId());
			return (playlist != null) ? playlist : model.addPlaylist(toPlaylist(playlistSimplified));
		} catch (Exception e) {
			logger.exception(e);
		}
		return null;
	}

	/**
	 * Add a Playlist to the model, and link it to its artists. Iterates each track
	 * and call loadTrack on each track.
	 * 
	 * @param spPlaylist
	 */
	public void loadPlaylist(se.michaelthelin.spotify.model_objects.specification.Playlist spPlaylist) {
		logger.info("loadPlaylist: %s", spPlaylist.getName());
		try {
			Playlist playlist = createPlaylist(spPlaylist);
			List<se.michaelthelin.spotify.model_objects.specification.Track> tracks = sp
					.getPlaylistTracks(playlist.getId()).stream()
					.map(track -> (se.michaelthelin.spotify.model_objects.specification.Track) track.getTrack())
					.filter(track -> track.getId() != null).toList();

			// Clear playlist before re-add all
			Dao<PlaylistTrack, String> dao = model.getDao(PlaylistTrack.class);
			dao.delete(dao.queryForEq("playlist_id", spPlaylist.getId()));
			// Add all
			for (var track : tracks) {
				loadTrack(track, false);
				model.linkPlaylistTrack(createPlaylist(spPlaylist), createTrack(track));
			}
			// Update playlist
			playlist.setOwner(spPlaylist.getOwner().getDisplayName());
			playlist.setName(spPlaylist.getName());
			playlist.setCompletion(CompletionUtils.getCompletion(model.getTracksForPlaylist(playlist)));
			playlist.setTrackCount(tracks.size());
			playlist.setShallow(false);
			model.patchPlaylist(playlist);
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	/**
	 * Add a Playlist to the model, and link it to its artists. Iterates each track
	 * and call loadTrack on each track.
	 * 
	 * @param playlist
	 */
	public void loadPlaylist(Playlist playlist) {
		try {
			if (playlist.getId().equals("0") == false)
				loadPlaylist(sp.getPlaylist(playlist.getId()));
			else
				refreshLikedTracks();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public void createPlaylistForArtist(Artist artist, boolean filter) {
		if (!artist.isShallow()) {

			try {
				List<Track> tracks = model.getTracksForArtist(artist);
				if (filter == true) {
					tracks = tracks.stream().filter(track -> track.getTag() == Tags.NEW).toList();
				}
				var playlist = sp.createPlaylistWithTracks(String.format("mn_%s", artist.getName()), tracks, true);
				if (playlist != null)
					markTracksCompleted(tracks);
			} catch (Exception e) {
				logger.exception(e);
			}
		} else {
			logger.severe("Can't create playlist for shallow artist, please load first");
		}
	}

	public void createPlaylistForPlaylist(Playlist playlist, boolean filter) {
		try {
			List<Track> tracks = model.getTracksForPlaylist(playlist);
			if (filter == true) {
				tracks = tracks.stream().filter(track -> track.getTag() == Tags.NEW).toList();
			}
			var sp_playlist = sp.createPlaylistWithTracks(String.format("mn_%s", playlist.getName()), tracks, true);
			loadPlaylist(sp_playlist);
			if (sp_playlist != null)
				markTracksCompleted(tracks);
			pcs().firePropertyChange(GuiEvents.PLAYLIST_CHANGED, null, playlist);
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	public void refresh(String value) {
		String db = (value == "JPN") ? "MN_JPN" : "MN_WES";
		try {
			model = new Model(db, false);
			Main.setModel(model);
			pcs().firePropertyChange(Event.BackendReady, false, true);
		} catch (ClassNotFoundException | SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Check if playlist exists, delete if not, refresh otherwise.
	 */
	public void cleanPlaylists() {

		logger.info("Getting user playlists...");
		List<PlaylistSimplified> curPlaylists;
		try {
			curPlaylists = sp.getCurrentUserPlaylists();

			List<String> ids = curPlaylists.stream().map(p -> p.getId()).toList();

			logger.info("Removing deleted playlists...");
			model.getPlaylists().forEach(playlist -> {
				if (playlist.getOwner().equals("gramm87")) {
					if (ids.contains(playlist.getId()) == false) {
						deletePlaylist(playlist.getId(), false);
					}
				}
			});

			logger.info("Loading new playlists...");
			curPlaylists.forEach(playlist -> {
				if (playlist.getName().startsWith("mn")) {
					inputPlaylist(playlist.getId());
				}
			});
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		logger.info("Done.");
	}

	public void deletePlaylist(String id, boolean alsoOnSpotify) {
		try {
			Playlist playlist = model.getPlaylist(id);
			logger.info("Delete %s(%s)", playlist.getName(), playlist.getId());
			Dao<PlaylistTrack, String> ptDao = model.getDao(PlaylistTrack.class);
			DeleteBuilder<PlaylistTrack, String> db = ptDao.deleteBuilder();
			db.where().eq("playlist_id", playlist.getId());
			db.delete();
			model.getDao(Playlist.class).delete(playlist);
			if (alsoOnSpotify == true)
				sp.deletePlaylist(playlist.getId());
			pcs().firePropertyChange(Event.PlaylistsDeleted, false, playlist);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public void deleteTracksFromPlaylist(Playlist playlist, List<Track> tracks) {
		try {
			logger.info("Delete %s tracks from %s", tracks.size(), playlist.getName());
			Dao<PlaylistTrack, String> ptDao = model.getDao(PlaylistTrack.class);
			DeleteBuilder<PlaylistTrack, String> db = ptDao.deleteBuilder();

			List<String> ids = tracks.stream().map(t -> t.getId()).toList();
			db.where().in("track_id", ids);
			logger.info(db.prepareStatementString());
			db.delete();

			sp.removeItemsFromPlaylist(playlist.getId(), ids);
			pcs().firePropertyChange(Event.PlaylistsPatched, false, List.of(playlist));
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	public void explode(Playlist playlist, boolean thenDelete) {
		// Sort all songs by artist (first if multiple)
		HashBag<Artist, Track> groups = new HashBag<Artist, Track>();
		model.getTracksForPlaylist(playlist).forEach(track -> {
			groups.add(model.getArtistsForTrack(track).iterator().next().getArtist(), track);
		});

		ArrayList<Track> singleTracks = new ArrayList<Track>();
		groups.entrySet().forEach(group -> {
			logger.info("Create playlist for %s", group.getKey().getName());
			List<Track> tracks = group.getValue();
			try {
				if (tracks.size() > 1)
					sp.createPlaylistWithTracks("mn_" + group.getKey().getName(), tracks, true);
				else
					singleTracks.add(tracks.get(0));
			} catch (Exception e) {
				throw new MadeException(e.getMessage());
			}
		});

		logger.info("Create common remainder playlist");
		try {
			sp.createPlaylistWithTracks("mn_Remainder", singleTracks, true);
		} catch (Exception e2) {
			throw new MadeException(e2.getMessage());
		}
		if (thenDelete) {
			deletePlaylist(playlist.getId(), true);
		}
	}

	public void merge(List<Playlist> playlists, boolean thenDelete) {

		List<Track> tracks = new ArrayList<>();
		try {
			playlists.forEach(playlist -> tracks.addAll(model.getTracksForPlaylist(playlist)));
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Error when gathering all tracks");
			logger.exception(e);
			return;
		}

		int dialogResult = JOptionPane.showConfirmDialog(null,
				String.format("Create a playlist with %d items?", tracks.size()), "Warning", JOptionPane.YES_NO_OPTION);
		if (dialogResult == JOptionPane.NO_OPTION) {
			return;
		}

		// Add all tracks to playlist and refresh
		se.michaelthelin.spotify.model_objects.specification.Playlist spPlaylist = null;
		try {
			spPlaylist = sp.createPlaylistWithTracks("mn_merge", tracks, true);
			loadPlaylist(spPlaylist);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}

		Playlist playlist = model.getPlaylist(spPlaylist.getId());
		JOptionPane.showMessageDialog(null, String.format("Created playlist %s with %d items", playlist.getName(),
				model.getTracksForPlaylist(playlist).size()));

		dialogResult = JOptionPane.showConfirmDialog(null,
				String.format("Delete %d original playlists?", playlists.size()), "Warning", JOptionPane.YES_NO_OPTION);
		if (dialogResult == JOptionPane.NO_OPTION) {
			return;
		}
		playlists.forEach(p -> deletePlaylist(p.getId(), true));
	}

	public void extractTracks(Playlist playlist, List<Track> tracks) {
		logger.info("Extracting %s tracks...", tracks.size());
		if (playlist == null) {
			logger.info("extractTracks called with null playlist");
			return;
		}

		try {
			se.michaelthelin.spotify.model_objects.specification.Playlist spPlaylist = sp
					.createPlaylistWithTracks(playlist.getName() + "_ex", tracks, true);
			inputPlaylist(spPlaylist.getId());
			Playlist newPlaylist = model.getPlaylist(spPlaylist.getId());
			logger.info("Playlist %s created with %s tracks", newPlaylist.getName(), newPlaylist.getTracksCount());
			deleteTracksFromPlaylist(playlist, tracks);
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	public void refreshLikedTracks() {
		logger.info("Refreshing liked songs...");
		if (model.getPlaylist("0") == null) {
			try {
				model.getDao(Playlist.class).create(new Playlist("0", "Liked", ""));
			} catch (Exception e) {
				logger.exception(e);
			}
		}
		final Playlist playlist = model.getPlaylist("0");

		// Clear existing links
		try {
			Dao<PlaylistTrack, String> dao = model.getDao(PlaylistTrack.class);
			DeleteBuilder<PlaylistTrack, String> db = dao.deleteBuilder();
			db.where().eq("playlist_id", playlist.getId());
			db.delete();
		} catch (Exception e) {
			logger.exception(e);
		}

		// Load track and link
		List<SavedTrack> spTracks;
		try {
			spTracks = sp.getLikedTracks();

			spTracks.forEach(spTrack -> {
				Track track = loadTrack(spTrack.getTrack(), true);
				model.linkPlaylistTrack(playlist, track);
			});
			playlist.setTrackCount(spTracks.size());
			playlist.setOwner("-");
			playlist.setCompletion(CompletionUtils.getCompletion(model.getTracksForPlaylist(playlist)));
			model.patchPlaylist(playlist);
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		logger.info("Done.");
	}

	public void playTrack(Track track) {
		try {
			sp.playTrack(track.getUri(), true);
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	public void getRadio(List<Track> tracks) {
		tracks.forEach(track -> {
			List<se.michaelthelin.spotify.model_objects.specification.Track> spRelatedTracks;
			try {
				spRelatedTracks = sp.getRelatedTracks(track);

				// remove known
				List<Track> relatedTracks = spRelatedTracks.stream().map(spTrack -> loadTrack(spTrack, false))
						.filter(t -> t.getTag() != Tags.KNOW).toList();

				// load tracks
				List<String> trackIds = relatedTracks.stream().map(t -> t.getId()).toList();
				loadTracks(trackIds, true);
				se.michaelthelin.spotify.model_objects.specification.Playlist playlist = sp
						.createPlaylistWithTracks(String.format("mn_radio_%s", track.getName()), relatedTracks, true);
				loadPlaylist(playlist);
			} catch (Exception e) {
				logger.exception(e);
			}
		});
	}

	public void sortPlaylist(Playlist playlist) {
		List<Track> tracks = new ArrayList<>(model.getTracksForPlaylist(playlist));
		Collections.sort(tracks, new Comparator<Track>() {
			@Override
			public int compare(Track o1, Track o2) {
				// TODO Auto-generated method stub
				return String.join(":", o1.getArtistNames()).compareTo(String.join(":", o2.getArtistNames()));
			}
		});
		List<String> uris = tracks.stream().map(t -> t.getUri()).toList();
		try {
			sp.removeItemsFromPlaylist(playlist.getId(), uris);
			sp.addItemsToPlaylist(playlist.getId(), uris);
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			logger.exception(e);
		}
	}

	private void emptyPlaylist(Playlist playlist) {
		Dao<PlaylistTrack, String> dao = model.getDao(PlaylistTrack.class);
		try {
			dao.delete(dao.queryForEq("playlist_id", playlist.getId()));
		} catch (SQLException e) {
			logger.exception(e);
		}
	}

	public void moveToPreviouslyLiked(List<Track> tracks) {
		List<String> uris = tracks.stream().map(t -> t.getUri()).toList();
		try {
			sp.addItemsToPlaylist("520aylVd2MiS4I4mtROGFy", uris);
		} catch (Exception e) {
			logger.exception(e);
		}
		try {
			sp.unlike(tracks);
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void setPlaylistExtracted(Artist artist, boolean b) {
		artist.setPlaylistExtracted(b);
		model.patchArtist(artist);
	}

	/**
	 * Load a playlist if it isn't known yet
	 * 
	 * @param playlist
	 */
	public void loadPlaylist(String playlistId) {
		Playlist playlist = model.getPlaylist(playlistId);
		if (playlist == null)
			inputPlaylist(playlistId);
	}

}
