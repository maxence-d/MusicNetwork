package com.mdelattre.music_network.controller;

import java.util.Arrays;
import java.util.List;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Track;
import madeutils.MadeLogger;
import madeutils.MadeUtils;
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

		Artist artist = utils.getOrMakeArtist(spId);
		
		// Load albums
		List<AlbumSimplified> albumSimplifieds = sp.getSimplifiedAlbums(artist.getId());
		for (AlbumSimplified albumSimplified : albumSimplifieds) {
			Album album = loadAlbum(albumSimplified);
			for (Track track : album.getTracks()) {
				for(var trackArtist : model.getArtistsForTrack(track))
					model.linkArtistAlbum(trackArtist, album);
			}
		}
		
		// Update completion
		var tracks = model.getTracksForArtist(artist);
		artist.setCompletion(CompletionUtils.getCompletion(tracks));
		artist.setTrackCount(tracks.size());

		artist.setShallow(false);
		artist = model.patchArtist(artist);
		
		// Get related artists
		for (var related : sp.getRelatedArtists(artist.getId())) {
			model.linkArtistArtist(artist, utils.getOrMakeArtist(related));
		}
		logger.info("Loading %s done.", spId);
	}

}
