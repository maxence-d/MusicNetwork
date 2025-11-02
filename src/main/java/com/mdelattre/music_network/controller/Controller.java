package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.ControllerEvents.ALBUMS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ALBUMS_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_UPDATE_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_UPDATE_START;
import static com.mdelattre.music_network.controller.ControllerEvents.PLAYLISTS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.PLAYLISTS_LOAD_START;
import static com.mdelattre.music_network.controller.Converters.toAlbum;
import static com.mdelattre.music_network.controller.Converters.toArtist;
import static com.mdelattre.music_network.controller.Converters.toPlaylist;
import static com.mdelattre.music_network.controller.Converters.toTrack;
import static com.mdelattre.music_network.controller.Pcs.pcs;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.apache.hc.core5.http.ParseException;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.ArtistAlbum;
import com.mdelattre.music_network.model.ArtistTrack;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.PlaylistTrack;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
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

	public void loadArtists(List<String> spIds, boolean force) throws Exception {
		Pcs.pcs().firePropertyChange(ARTIST_LOAD_START, null, spIds.size());
		for (var spId : spIds) {
			loadArtist(spId, force);
			Pcs.pcs().firePropertyChange(ARTIST_LOAD_END, null, true);
		}
	}

	/**
	 * Add a Artist to the model, and fully load it.
	 * 
	 * @param spArtist
	 */
	public void loadArtist(String spId, boolean force) throws Exception {
		logger.fine("loadArtist: %s", spId);
		logger.info("Loading %s (force=%s)", spId, force);

		var artist = toArtist(sp.getArtist(spId));
		if (!model.has(Artist.class, spId))
			model.getOrMake(Artist.class, artist);

		Set<Artist> impactedArtists = new HashSet<>();
		// Collect albums
		List<AlbumSimplified> spAlbums = sp.getSimplifiedAlbums(spId);

		Pcs.pcs().firePropertyChange(ALBUMS_LOAD_START, null, spAlbums.size());
		for (var spAlbum : spAlbums) {
			if ((force == true) || (model.has(Album.class, spAlbum.getId()))) {
				impactedArtists.addAll(loadAlbum(spAlbum));
			}
			Pcs.pcs().firePropertyChange(ALBUMS_LOAD_END, null, true);
		}

		// Refresh impacted artists stats
		for (var impactedArtist : impactedArtists) {
			updateArtistStats(impactedArtist);
		}

		// Mark artist as fully loaded
		model.refresh(Artist.class, artist);
		artist.setShallow(false);
		model.patch(Artist.class, artist);

		// Get related artists
		/*
		 * for (var spRelated : sp.getRelatedArtists(artist.getId())) { var related =
		 * toArtist(spRelated); model.getOrMake(Artist.class, related);
		 * model.getOrMake(ArtistArtist.class, new ArtistArtist(artist, related)); }
		 */

		Pcs.pcs().firePropertyChange(ARTIST_LOAD_END, null, true);
		logger.info("Loading %s done.", spId);
	}

	/**
	 * Add the model and all its tracks to the model. Trace album and tracks to the
	 * artists involved in the album.
	 * 
	 * @param spAlbum
	 * @return
	 * @throws SQLException
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	private Set<Artist> loadAlbum(AlbumSimplified spAlbum) throws Exception {
		Set<Artist> impactedArtists = new HashSet<>();
		// Register album
		var album = model.getOrMake(Album.class, toAlbum(spAlbum));

		// Register tracks
		List<TrackSimplified> spTracks = sp.getAlbumTracks(spAlbum.getId());
		for (var spTrack : spTracks) {
			impactedArtists.addAll(loadTrack(spTrack, album, null));
		}

		// Mark album as fully loaded
		album.setShallow(false);
		album.setCount(spTracks.size());
		model.patch(Album.class, album);
		return impactedArtists;
	}

	private Set<Artist> loadTrack(se.michaelthelin.spotify.model_objects.specification.PlaylistTrack spPlaylistTrack,
			Album album, Playlist playlist) throws Exception {
		var spTrackBuilder = new TrackSimplified.Builder();

		if (spPlaylistTrack.getTrack() instanceof se.michaelthelin.spotify.model_objects.specification.Track track) {
			var spTrack = spTrackBuilder.setName(track.getName()).setId(track.getId()).setUri(track.getUri())
					.setArtists(track.getArtists()).build();
			return loadTrack(spTrack, album, playlist);
		} else {
			return new HashSet<>();
		}

	}

	private Set<Artist> loadTrack(TrackSimplified spTrack, Album album, Playlist playlist) throws Exception {
		Set<Artist> impactedArtists = new HashSet<>();

		var track = model.getOrMake(Track.class, toTrack(spTrack));
		StringBuilder sb = new StringBuilder();
		for (var spArtist : spTrack.getArtists()) {
			var trackArtist = model.getOrMake(Artist.class, toArtist(spArtist));
			// Link track to artist
			model.getOrMake(ArtistTrack.class, new ArtistTrack(trackArtist, track));
			if (album != null) {
				// Link artist to album
				model.getOrMake(ArtistAlbum.class, new ArtistAlbum(trackArtist, album));
			}
			if (playlist != null) {
				// Link track to playlist
				model.getOrMake(PlaylistTrack.class, new PlaylistTrack(playlist, track));
			}
			impactedArtists.add(trackArtist);
			if (!sb.isEmpty())
				sb.append(":");
			sb.append(trackArtist.getName());
		}
		// Link track to album
		track.setAlbum(album);
		// Update track artist shortcut
		track.setArtistNames(sb.toString());
		model.patch(Track.class, track);
		return impactedArtists;
	}

	public void refreshFollowed() throws SQLException, Exception {
		Set<String> followed = new HashSet<>(sp.getFollowed().stream().map(artist -> artist.getId()).toList());

		int i = 1;
		// Load followed
		for (String spId : followed) {
			if (model.has(Artist.class, spId) == false) {
				logger.info("Loading %d of %d", i++, followed.size());
				loadArtist(spId, false);
			}
		}
		// Update followed/unfollowed
		for (Artist artist : model.getDao(Artist.class).queryForAll()) {
			if (followed.contains(artist.getId()) && !artist.isFollowed()) {
				model.refresh(Artist.class, artist);
				artist.setFollowed(true);
				model.patch(Artist.class, artist);
			} else if (!followed.contains(artist.getId()) && artist.isFollowed()) {
				model.refresh(Artist.class, artist);
				artist.setFollowed(false);
				model.patch(Artist.class, artist);
			}
		}
	}

	public void createPlaylistForArtist(Artist artist, boolean onlyNew, boolean authoring)
			throws SQLException, ParseException, SpotifyWebApiException, IOException {
		List<Track> tracks = new ArrayList<>();
		if (authoring) {
			tracks = model.getDao(ArtistTrack.class).queryForEq("artist_id", artist.getId()).stream()
					.map(aa -> aa.getTrack()).toList();
		} else {
			List<Album> albums = model.getAlbumsForArtist(artist);
			for (var album : albums) {
				tracks.addAll(album.getTracks());
			}
		}
		if (onlyNew) {
			tracks = tracks.stream().filter(track -> track.getTag() == Tags.NEW).toList();
		}
		sp.createPlaylistWithTracks("mn_" + artist.getName(), tracks, true);
		markKnownAndUpdateStats(tracks);
	}

	public void createPlaylistForAlbum(Album album, boolean onlyKnown)
			throws SQLException, ParseException, SpotifyWebApiException, IOException {
		Collection<Track> tracks = album.getTracks();
		if (onlyKnown) {
			tracks = tracks.stream().filter(track -> track.getTag() == Tags.NEW).toList();
		}
		sp.createPlaylistWithTracks("mn_" + album.getName(), tracks, true);
		markKnownAndUpdateStats(tracks);
	}

	public void createTopTracksPlaylist(Artist artist) throws Exception {
		logger.info("Loading %s top tracks...", artist.getName());
		var spTracks = sp.getTopTracks(artist.getId());
		var trackDao = model.getDao(Track.class);
		List<Track> tracks = new ArrayList<>();
		for (var spTrack : spTracks) {
			var track = trackDao.queryForId(spTrack.getId());
			if (track == null) {
				logger.info("Track %s(%s) is a ghost track, loading its album...", spTrack.getName(), spTrack.getId());
				Set<Artist> impactedArtists = loadAlbum(spTrack.getAlbum());
				for (var impactedArtist : impactedArtists)
					updateArtistStats(impactedArtist);
				track = trackDao.queryForId(spTrack.getId());
			}
			tracks.add(track);
		}
		// sp.createPlaylistWithTracks("mn_top_" + artist.getName(), tracks, true);
		markKnownAndUpdateStats(tracks);
	}

	public void markKnownAndUpdateStats(Collection<Track> tracks) throws SQLException {
		Set<Artist> artists = new HashSet<Artist>();
		for (var track : tracks) {
			track.setTag(Tags.KNOW);
			model.patch(Track.class, track);
			Stream<Artist> trackArtists = model.getDao(ArtistTrack.class).queryForEq("track_id", track.getId()).stream()
					.map(aa -> aa.getArtist());
			artists.addAll(trackArtists.toList());
		}
		for (var artist : artists)
			updateArtistStats(artist);
	}

	public void updateArtistStats(Artist artist) throws SQLException {
		pcs().firePropertyChange(ARTIST_UPDATE_START, false, true);
		List<Track> tracks = model.getDao(ArtistTrack.class).queryForEq("artist_id", artist.getId()).stream()
				.map(aa -> aa.getTrack()).toList();
		artist.setCompletion(CompletionUtils.getCompletion(tracks));
		artist.setTrackCount((int) tracks.size());
		model.patch(Artist.class, artist);

		Stream<Album> albums = model.getDao(ArtistAlbum.class).queryForEq("artist_id", artist.getId()).stream()
				.map(aa -> aa.getAlbum());
		for (var album : albums.toList()) {
			album.setCompletion(CompletionUtils.getCompletion(album.getTracks()));
			model.patch(Album.class, album);
		}

		pcs().firePropertyChange(ARTIST_UPDATE_END, false, true);
	}

	public void updatePlaylistStats(Playlist playlist) {

	}

	public void setPlaylistExtracted(Artist artist, boolean b) {
		// TODO Auto-generated method stub

	}

	public void sortPlaylist(Playlist at) {
		// TODO Auto-generated method stub

	}

	public void refreshLikedTracks() {
		// TODO Auto-generated method stub

	}

	public void playTrack(Track at) {
		// TODO Auto-generated method stub

	}

	public void moveToPreviouslyLiked(List<Track> tracks) {
		// TODO Auto-generated method stub

	}

	public void merge(List<Playlist> playlists, boolean b) {
		// TODO Auto-generated method stub

	}

	public void markTracksCompleted(List<Track> tracksForPlaylist) throws SQLException {
		markKnownAndUpdateStats(tracksForPlaylist);
	}

	public void loadPlaylist(String spId) throws Exception {
		logger.fine("loadPlaylist: %s", spId);
		Set<Artist> impactedArtists = new HashSet<>();

		var spPlaylist = sp.getPlaylist(spId);
		model.getOrMake(Playlist.class, toPlaylist(spPlaylist));
		var playlist = model.getOrMake(Playlist.class, toPlaylist(spPlaylist));

		var spPlaylistTracks = sp.getPlaylistTracks(spId);
		for (var spPlaylistTrack : spPlaylistTracks) {
			impactedArtists.addAll(loadTrack(spPlaylistTrack, null, playlist));
		}

		// Mark album as fully loaded
		playlist.setShallow(false);
		playlist.setTrackCount(spPlaylistTracks.size());
		model.patch(Playlist.class, playlist);

		for (var impactedArtist : impactedArtists) {
			updateArtistStats(impactedArtist);
		}
	}

	public void loadPlaylist(Playlist at) {
		// TODO Auto-generated method stub

	}

	public void inputPlaylist(String line) throws Exception {
		logger.fine("inputPlaylist: %s", line);
		loadPlaylist(Sanitizers.cleanUserInput(line));
	}

	public void inputArtist(String text) throws Exception {
		loadArtist(Sanitizers.cleanUserInput(text), true);

	}

	public void getRadio(List<Track> tracks) {
		// TODO Auto-generated method stub

	}

	public void extractTracks(Playlist playlist, List<Track> tracks) {
		// TODO Auto-generated method stub

	}

	public void explode(Playlist at, boolean b) {
		// TODO Auto-generated method stub

	}

	public Object deletePlaylist(String id, boolean b) {
		// TODO Auto-generated method stub
		return null;
	}

	public void createPlaylistForPlaylist(Playlist at, boolean b) {
		// TODO Auto-generated method stub

	}

	public void cleanPlaylists() throws Exception {

		var playlists = sp.getCurrentUserPlaylists();
		Pcs.pcs().firePropertyChange(PLAYLISTS_LOAD_START, null, playlists.size());
		for (var playlist : playlists) {
			loadPlaylist(playlist.getId());
			Pcs.pcs().firePropertyChange(PLAYLISTS_LOAD_END, null, true);
		}

	}

	public void markArtistKnown(Artist artist) throws SQLException {
		markKnownAndUpdateStats(model.getTracksForArtist(artist));
	}

}
