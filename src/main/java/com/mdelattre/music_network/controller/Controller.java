package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Converters.getAlbumArtists;
import static com.mdelattre.music_network.controller.Converters.getTrackArtists;
import static com.mdelattre.music_network.controller.Converters.toAlbum;
import static com.mdelattre.music_network.controller.Converters.toArtist;
import static com.mdelattre.music_network.controller.Converters.toTrack;
import static com.mdelattre.music_network.controller.Sanitizers.cleanArtistUserInput;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.List;

import com.mdelattre.music_network.controller.events.ArtistInputEvent;
import com.mdelattre.music_network.controller.events.ArtistsAddedEvent;
import com.mdelattre.music_network.controller.events.Event;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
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
			createArtist(event.userInput);
		}
	}

	public void refreshArtists() {
		logger.fine("refreshArtists");
		try {
			model.getArtists().forEach(artist -> refreshArtist(artist));
		} catch (SQLException e) {
			logger.exception(e);
		}
	}

	public void refreshArtist(Artist artist) {
		logger.fine("refreshArtist: %s", artist);
		try {
			if (model.getArtist(artist.getId()) == null) {
				logger.severe("refreshArtist called with artist not in model");
				return;
			}
			loadAlbums(artist);

		} catch (SQLException e) {
			logger.exception(e);
		}
	}

	public boolean createArtist(String userInput) {
		logger.fine("createArtist: %s", userInput);
		String artistId = cleanArtistUserInput(userInput);
		try {
			if (model.getArtist(artistId) == null) {
				model.addArtist(toArtist(sp.getArtist(artistId)));
				return true;
			} else {
				logger.info("Artist %s already in model", artistId);
			}
		} catch (SQLException e) {
			logger.exception(e);
		}
		return false;
	}

	public void addAlbum(Album album, List<Artist> artists) {
		logger.fine("addAlbum: %s", album);
		try {
			if (model.getAlbum(album.getId()) == null)
				model.addAlbum(album);
			for (Artist artist : artists) {
				if (model.getArtist(artist.getId()) == null)
					createArtist(artist.getId());
				if (model.getArtistAlbums(model.getArtist(artist.getId()), album) == null)
					model.linkArtistAlbum(model.getArtist(artist.getId()), album);
			}
		} catch (SQLException e) {
			logger.exception(e);
		}
	}

	public void addTrack(Track track, List<Artist> artists) {
		logger.fine("addTrack: %s", track);
		try {
			if (model.getTrack(track.getId()) == null)
				model.addTrack(track);
			for (Artist artist : artists) {
				if (model.getArtist(artist.getId()) == null)
					createArtist(artist.getId());
				if (model.getArtistTracks(model.getArtist(artist.getId()), track) == null)
					model.linkArtistTrack(model.getArtist(artist.getId()), track);
				if (model.getArtistAlbums(model.getArtist(artist.getId()), track.getAlbum()) == null)
					model.linkArtistAlbum(model.getArtist(artist.getId()), track.getAlbum());
			}
		} catch (SQLException e) {
			logger.exception(e);
		}
	}

	public void loadAlbums(Artist artist) {
		logger.fine("createAndLoadAlbums: %s", artist);
		List<AlbumSimplified> albums = sp.getSimplifiedAlbums(artist.getId());
		albums.forEach(album -> addAlbum(toAlbum(album), getAlbumArtists(album)));
	}

	public void loadTracks(Album album) {
		logger.fine("loadTracks: %s", album);
		if ((album.getTracks() != null) && (album.getTracks().size() > 0)) {
			logger.severe("loadTracks called on non-empty album");
			return;
		}
		List<TrackSimplified> tracks = sp.getAlbumTracks(album.getId());
		tracks.forEach(track -> addTrack(toTrack(track, album), getTrackArtists(track)));
	}
}
