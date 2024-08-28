package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.ControllerEvents.*;
import static com.mdelattre.music_network.controller.Pcs.pcs;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.hc.core5.http.ParseException;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Controller {

	static MadeLogger logger = MadeUtils.getLogger();
	private SpotifyService sp;
	private Model model;
	private ControllerUtils utils;

	public Controller(Model model) {
		this.model = model;
	}

	public Controller setSp(SpotifyService sp) {
		this.sp = sp;
		this.utils = new ControllerUtils(sp, model);
		return this;
	}

	/**
	 * Add a SpTrack to the model, and link it to its artists
	 * 
	 * @param trackSimplified
	 * @return
	 */
	public Track loadTrack(TrackSimplified trackSimplified) throws Exception {
		logger.fine("loadTrack: %s", trackSimplified);
		Track track = utils.getOrMakeTrack(trackSimplified);

		for (var as : trackSimplified.getArtists())
			model.linkArtistTrack(utils.getOrMakeArtist(as), track);

		track.setArtistNames(
				String.join(":", Arrays.stream(trackSimplified.getArtists()).map(as -> as.getName()).toList()));

		track = model.patchTrack(track);
		return track;
	}

	/**
	 * Add a SpAlbum to the model, and link it to its artists. Iterates each track
	 * and call loadTrack on each track.
	 * 
	 * @param albumSimplified
	 */
	public Album loadAlbum(AlbumSimplified albumSimplified) throws Exception {
		logger.fine("loadAlbum: %s", albumSimplified);
		Album album = utils.getOrMakeAlbum(albumSimplified);

		for (ArtistSimplified artist : albumSimplified.getArtists())
			model.linkArtistAlbum(utils.getOrMakeArtist(artist), album);

		List<TrackSimplified> albumTracks = sp.getAlbumTracks(albumSimplified.getId());

		for (TrackSimplified spTrack : albumTracks) {
			Track track = loadTrack(spTrack);
			track.setAlbum(album);
			model.patchTrack(track);
		}

		album.setShallow(false);
		album.setCount(albumTracks.size());
		album.setCompletion(CompletionUtils.getCompletion(album.getTracks()));
		album = model.patchAlbum(album);
		return album;

	}

	/**
	 * Add a Artist to the model, and fully load it.
	 * 
	 * @param spArtist
	 */
	public void loadArtist(String spId, boolean force) throws Exception {
		logger.fine("loadArtist: %s", spId);
		logger.info("Loading %s (force=%s)", spId, force);
		Pcs.pcs().firePropertyChange(ARTIST_LOAD_START, null, true);

		Artist artist = utils.getOrMakeArtist(spId);

		// Load albums
		List<AlbumSimplified> albumSimplifieds = sp.getSimplifiedAlbums(artist.getId());

		Pcs.pcs().firePropertyChange(ALBUMS_LOAD_START, null, albumSimplifieds.size());
		for (AlbumSimplified albumSimplified : albumSimplifieds) {
			if ((model.getAlbum(albumSimplified.getId())) == null) {
				Album album = loadAlbum(albumSimplified);
				for (Track track : album.getTracks()) {
					for (var trackArtist : model.getArtistsForTrack(track))
						model.linkArtistAlbum(trackArtist, album);
				}
			}
			Pcs.pcs().firePropertyChange(ALBUMS_LOAD_END, null, true);
		}

		// Update completion
		updateArtistStats(artist);

		artist.setShallow(false);
		artist = model.patchArtist(artist);

		// Get related artists
		for (var related : sp.getRelatedArtists(artist.getId())) {
			model.linkArtistArtist(artist, utils.getOrMakeArtist(related));
		}
		Pcs.pcs().firePropertyChange(ARTIST_LOAD_END, null, true);
		logger.info("Loading %s done.", spId);
	}

	public void refreshFollowed() throws SQLException, Exception {
		Set<String> followed = new HashSet<>(sp.getFollowed().stream().map(artist -> artist.getId()).toList());

		int i = 1;
		for (String spId : followed) {			
			if (model.getArtist(spId) == null) {
				logger.info("Loading %d of %d", i++, followed.size());
				loadArtist(spId, false);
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
	}

	public void createPlaylistForArtist(Artist artist, boolean onlyKnown)
			throws SQLException, ParseException, SpotifyWebApiException, IOException {
		List<Track> tracks = model.getAlbumsForArtist(artist).stream().map(album -> album.getTracks())
				.flatMap(c -> c.stream()).toList();
		if (onlyKnown) {
			tracks = tracks.stream().filter(track -> track.getTag() == Tags.NEW).toList();
		}
		sp.createPlaylistWithTracks("mn_" + artist.getName(), tracks, true);
		markKnown(tracks);
	}

	public void createPlaylistForAlbum(Album album, boolean onlyKnown)
			throws SQLException, ParseException, SpotifyWebApiException, IOException {
		Collection<Track> tracks = album.getTracks();
		if (onlyKnown) {
			tracks = tracks.stream().filter(track -> track.getTag() == Tags.NEW).toList();
		}
		sp.createPlaylistWithTracks("mn_" + album.getName(), tracks, true);
		markKnown(tracks);
	}

	public void markKnown(Collection<Track> tracks) throws SQLException {
		Set<Artist> artists = new HashSet<Artist>();
		for (var track : tracks) {
			track.setTag(Tags.KNOW);
			model.patchTrack(track);
			artists.addAll(model.getArtistsForTrack(track));
		}
		for (var artist : artists)
			updateArtistStats(artist);
	}

	public void updateArtistStats(Artist artist) throws SQLException {
		pcs().firePropertyChange(ARTIST_UPDATE_START, false, true);
		var tracks = model.getTracksForArtist(artist);
		artist.setCompletion(CompletionUtils.getCompletion(tracks));
		artist.setTrackCount(tracks.size());
		artist = model.patchArtist(artist);
		for (var album : model.getAlbumsForArtist(artist)) {
			album.setCompletion(CompletionUtils.getCompletion(album.getTracks()));
			model.patchAlbum(album);
		}
		pcs().firePropertyChange(ARTIST_UPDATE_END, false, true);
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

	public void markTracksCompleted(List<Track> tracksForPlaylist) {
		// TODO Auto-generated method stub

	}

	public void loadPlaylist(String playlist) {
		// TODO Auto-generated method stub

	}

	public void loadPlaylist(Playlist at) {
		// TODO Auto-generated method stub

	}

	public void loadArtist(Artist at, boolean force) {
		// TODO Auto-generated method stub

	}

	public void inputPlaylist(String line) {
		// TODO Auto-generated method stub

	}

	public void inputArtist(String text) {
		// TODO Auto-generated method stub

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

	public void cleanPlaylists() {
		// TODO Auto-generated method stub

	}

}
