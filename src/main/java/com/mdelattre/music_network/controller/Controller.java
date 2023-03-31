package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Converters.toAlbum;
import static com.mdelattre.music_network.controller.Converters.toArtist;
import static com.mdelattre.music_network.controller.Converters.toPlaylist;
import static com.mdelattre.music_network.controller.Converters.toTrack;
import static com.mdelattre.music_network.controller.Sanitizers.cleanArtistUserInput;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;

import com.mdelattre.music_network.controller.events.ArtistInputEvent;
import com.mdelattre.music_network.controller.events.ArtistsAddedEvent;
import com.mdelattre.music_network.controller.events.Event;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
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
			createArtist(cleanArtistUserInput(event.userInput));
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

	public void loadTrack(TrackSimplified trackSimplified) {
		logger.fine("loadTrack: %s", trackSimplified);
		try {
			Track track = createTrack(trackSimplified);
			for (ArtistSimplified artist : Converters.getTrackArtists(trackSimplified)) {
				if (model.getArtistTracks(createArtist(artist), track) == null)
					model.linkArtistTrack(createArtist(artist), track);
			}
			track.setShallow(false);
			model.patchTrack(track);
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	public void loadAlbum(AlbumSimplified albumSimplified) {
		logger.fine("loadAlbum: %s", albumSimplified);
		try {
			Album album = createAlbum(albumSimplified);
			for (ArtistSimplified artist : Converters.getAlbumArtists(albumSimplified)) {
				if (model.getArtistAlbums(createArtist(artist), album) == null)
					model.linkArtistAlbum(createArtist(artist), album);
			}
			for (TrackSimplified track : sp.getAlbumTracks(albumSimplified.getId())) {
				loadTrack(track);
			}
			album.setShallow(false);
			model.patchAlbum(album);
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

}
