package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Converters.toAlbum;
import static com.mdelattre.music_network.controller.Converters.toArtist;
import static com.mdelattre.music_network.controller.Converters.toPlaylist;
import static com.mdelattre.music_network.controller.Converters.toTrack;
import static com.mdelattre.music_network.controller.Sanitizers.cleanUserInput;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import org.apache.hc.core5.http.ParseException;

import com.mdelattre.music_network.controller.events.ArtistInputEvent;
import com.mdelattre.music_network.controller.events.ArtistLoadEvent;
import com.mdelattre.music_network.controller.events.ArtistsAddedEvent;
import com.mdelattre.music_network.controller.events.Event;
import com.mdelattre.music_network.controller.events.MarkTracksCompleted;
import com.mdelattre.music_network.controller.events.PlaylistInputEvent;
import com.mdelattre.music_network.controller.events.PlaylistsAddedEvent;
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

public class Controller implements PropertyChangeListener {

	static MadeLogger logger = MadeUtils.getLogger();
	private PropertyChangeSupport pcs = Pcs.pcs();
	private SpotifyService sp;
	private Model model;

	public Controller(Model model) {
		this.model = model;
		pcs.addPropertyChangeListener(this);
		// Sync GUI with the model
		try {
			pcs.firePropertyChange("", null, new ArtistsAddedEvent(model.getArtists()));
			pcs.firePropertyChange("", null, new PlaylistsAddedEvent(model.getPlaylists()));
		} catch (SQLException e) {
			logger.exception(e);
		}
	}

	public Controller setSp(SpotifyService sp) {
		this.sp = sp;
		return this;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (!(evt.getNewValue() instanceof Event))
			return;
		Event e = (Event) evt.getNewValue();

		// ArtistInputEvent
		if (evt.getNewValue() instanceof ArtistInputEvent) {
			var event = e.as(ArtistInputEvent.class);
			Artist artist = createArtist(cleanUserInput(event.userInput));
			if (artist != null)
				loadArtist(artist);
		} else if (evt.getNewValue() instanceof PlaylistInputEvent) {
			var event = e.as(PlaylistInputEvent.class);
			try {
				loadPlaylist(sp.getPlaylist(cleanUserInput(event.userInput)));
			} catch (ParseException | SpotifyWebApiException | IOException e1) {
				logger.exception(e1);
			}
		} else if (evt.getNewValue() instanceof ArtistLoadEvent) {
			var event = e.as(ArtistLoadEvent.class);
			loadArtist(event.artist);
		} else if (evt.getNewValue() instanceof MarkTracksCompleted) {
			var event = e.as(MarkTracksCompleted.class);
			markTracksCompleted(event.tracks);
		}
	}

	public void markTracksCompleted(List<Track> tracks) {
		tracks.forEach(track -> {
			track.setTag(Tags.KNOW);
			try {
				model.patchTrack(track);
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		});
	}

	public void refreshFollowed() {
		try {
			for (se.michaelthelin.spotify.model_objects.specification.Artist spArtist : sp.getFollowed()) {
				Artist artist = createArtist(spArtist);
				artist.setFollowed(true);
				model.patchArtist(artist);
			}
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	/**
	 * Create an empty Artist, or return it if existing.
	 * 
	 * @param spId
	 * @return
	 */
	public Artist createArtist(String spId) {
		try {
			return createArtist(sp.getArtist(spId));
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}
	}

	/**
	 * Create an empty Artist, or return it if existing.
	 * 
	 * @param spId
	 * @return
	 */
	public Artist createArtist(ArtistSimplified artistSimplified) {
		logger.fine("createArtist: %s", artistSimplified);
		try {
			Artist artist = model.getArtist(artistSimplified.getId());
			return (artist != null) ? artist : model.addArtist(toArtist(artistSimplified));
		} catch (Exception e) {
			logger.exception(e);
		}
		return null;
	}

	public Artist createArtist(se.michaelthelin.spotify.model_objects.specification.Artist spArtist) {
		logger.fine("createArtist: %s", spArtist);
		try {
			Artist artist = model.getArtist(spArtist.getId());
			return (artist != null) ? artist : model.addArtist(Converters.toArtist(spArtist));
		} catch (Exception e) {
			logger.exception(e);
		}
		return null;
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
			for (ArtistSimplified artist : Converters.getTrackArtists(trackSimplified)) {
				if (model.getArtistTracks(createArtist(artist), track) == null)
					model.linkArtistTrack(createArtist(artist), track);
			}
			track = model.patchTrack(track);
			return track;
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}

	}

	/**
	 * Add a SpTrack to the model, and link it to its artists and album
	 * 
	 * @param spTrack
	 */
	public void loadTrack(se.michaelthelin.spotify.model_objects.specification.Track spTrack) {
		logger.fine("loadTrack: %s", spTrack);
		try {
			Track track = createTrack(spTrack);
			for (ArtistSimplified artist : spTrack.getArtists()) {
				if (model.getArtistTracks(createArtist(artist), track) == null)
					model.linkArtistTrack(createArtist(artist), track);
			}
			Album album = createAlbum(spTrack.getAlbum());
			track.setAlbum(album);
			track.setShallow(false);
			model.patchTrack(track);
		} catch (Exception e) {
			logger.exception(e);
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
			for (ArtistSimplified artist : Converters.getAlbumArtists(albumSimplified)) {
				if (model.getArtistAlbums(createArtist(artist), album) == null)
					model.linkArtistAlbum(createArtist(artist), album);
			}
			for (TrackSimplified spTrack : sp.getAlbumTracks(albumSimplified.getId())) {
				Track track = loadTrack(spTrack);
				if (track != null) {
					track.setAlbum(album);
					model.patchTrack(track);
					// Make sure to credit uncredited artists
					for (ArtistSimplified spArtist : spTrack.getArtists()) {
						if (model.getArtistAlbums(createArtist(spArtist), album) == null)
							model.linkArtistAlbum(createArtist(spArtist), album);
						if (model.getArtistTracks(createArtist(spArtist), track) == null)
							model.linkArtistTrack(createArtist(spArtist), track);
					}
				}
			}
			album.setShallow(false);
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
	public void loadArtist(Artist artist) {
		logger.fine("loadArtist: %s", artist);
		try {
			List<AlbumSimplified> albumSimplifieds = sp.getSimplifiedAlbums(artist.getId());

			for (AlbumSimplified albumSimplified : albumSimplifieds) {
				Album album = loadAlbum(albumSimplified);
				if (model.getArtistAlbums(artist, album) == null)
					model.linkArtistAlbum(artist, album);
				for (Track track : album.getTracks()) {
					if (model.getArtistTracks(artist, track) == null)
						model.linkArtistTrack(artist, track);
				}
			}

			artist.setShallow(false);
			artist = model.patchArtist(artist);
		} catch (Exception e) {
			logger.exception(e);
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
		logger.fine("loadPlaylist: %s", spPlaylist);
		try {
			Playlist playlist = createPlaylist(spPlaylist);
			List<se.michaelthelin.spotify.model_objects.specification.Track> tracks = sp
					.getPlaylistItems(playlist.getId()).stream()
					.map(track -> (se.michaelthelin.spotify.model_objects.specification.Track) track.getTrack())
					.toList();

			for (var track : tracks) {
				loadTrack(track);
				if (model.getPlaylistTracks(createPlaylist(spPlaylist), createTrack(track)) == null)
					model.linkPlaylistTrack(createPlaylist(spPlaylist), createTrack(track));
			}

			playlist.setOwner(spPlaylist.getOwner().getDisplayName());
			playlist.setShallow(false);
			model.patchPlaylist(playlist);
		} catch (Exception e) {
			logger.exception(e);
		}
	}

}
