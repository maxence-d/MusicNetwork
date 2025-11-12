package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.ControllerEvents.ALBUMS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ALBUMS_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.TRACKS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.TRACKS_LOAD_START;
import static com.mdelattre.music_network.controller.Converters.toAlbum;
import static com.mdelattre.music_network.controller.Converters.toArtist;
import static com.mdelattre.music_network.controller.Converters.toTrack;

import java.util.HashSet;
import java.util.List;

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
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;

public class SpotifyInterface {

	static MadeLogger logger = MadeUtils.getLogger();
	private SpotifyService sp;
	private Model model;

	public SpotifyInterface(Model model, SpotifyService sp) {
		this.model = model;
		this.sp = sp;
	}

	/**
	 * Pulls an artist from Spotify and add all albums and tracks to the database
	 * 
	 * @param spId
	 */
	public void pullArtist(String spId) {
		try {
			var spArtist = sp.getArtist(spId);
			model.getOrMake(Artist.class, Converters.toArtist(spArtist));

			List<AlbumSimplified> spSimpleAlbums = sp.getArtistAlbums(spId);
			Pcs.pcs().firePropertyChange(ALBUMS_LOAD_START, null, spSimpleAlbums.size());
			for (var spSimpleAlbum : spSimpleAlbums) {
				if (!model.has(Album.class, spSimpleAlbum.getId())) {
					var spAlbum = sp.getAlbum(spSimpleAlbum.getId());
					var album = model.getOrMake(Album.class, toAlbum(spAlbum));
					var spTracks = sp.getAlbumTracks(spAlbum.getId());
					Pcs.pcs().firePropertyChange(TRACKS_LOAD_START, null, spTracks.size());
					for (var spTrack : spTracks) {
						var track = model.getOrMake(Track.class, toTrack(spTrack));
						for (var spTrackArtist : spTrack.getArtists()) {
							var trackArtist = model.getOrMake(Artist.class, toArtist(spTrackArtist));
							model.getOrMake(ArtistTrack.class, new ArtistTrack(trackArtist, track));
							model.getOrMake(ArtistAlbum.class, new ArtistAlbum(trackArtist, album));
						}
						track.setAlbum(album);
						model.patch(Track.class, track);
						Pcs.pcs().firePropertyChange(TRACKS_LOAD_END, null, true);
					}
				}
				Pcs.pcs().firePropertyChange(ALBUMS_LOAD_END, null, true);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Pulls a playlist from Spotify and add all its tracks to the database
	 * 
	 * @param spId
	 */
	public void pullPlaylist(String spId) {
		try {
			var spPlaylist = sp.getPlaylist(spId);
			var playlist = model.getOrMake(Playlist.class, Converters.toPlaylist(spPlaylist));

			// Get playlist tracks except podcast episodes
			var spTracks = sp.getPlaylistTracks(spPlaylist.getId());

			var spTrackdIds = new HashSet<String>(spTracks.stream().map(spt -> spt.getId()).toList());

			// Process tracks removed from the playlist
			var toRemoves = model.getTracksForPlaylist(playlist).stream().filter(t -> !spTrackdIds.contains(t.getId()))
					.toList();

			for (var toRemove : toRemoves) {
				model.getDao(PlaylistTrack.class).delete(new PlaylistTrack(playlist, toRemove));
			}

			// Add tracks
			Pcs.pcs().firePropertyChange(TRACKS_LOAD_START, null, spTracks.size());
			for (var spTrack : spTracks) {
				var track = model.getOrMake(Track.class, toTrack(spTrack));
				for (var spTrackArtist : spTrack.getArtists()) {
					var trackArtist = model.getOrMake(Artist.class, toArtist(spTrackArtist));
					model.getOrMake(ArtistTrack.class, new ArtistTrack(trackArtist, track));
					model.getOrMake(PlaylistTrack.class, new PlaylistTrack(playlist, track));
				}
				Pcs.pcs().firePropertyChange(TRACKS_LOAD_END, null, true);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}