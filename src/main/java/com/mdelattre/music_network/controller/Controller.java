package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Converters.getAlbumArtists;
import static com.mdelattre.music_network.controller.Converters.toAlbum;
import static com.mdelattre.music_network.controller.Converters.toArtist;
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

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;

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

	private void refreshArtists() {
		logger.fine("refreshArtists");
		try {
			model.getArtists().forEach(artist -> refreshArtist(artist));
		} catch (SQLException e) {
			logger.exception(e);
		}
	}

	public void refreshArtist(Artist artist) {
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

	public void loadAlbums(Artist artist) {
		logger.fine("createAndLoadAlbums: %s", artist);

		// Convert to Album
		List<AlbumSimplified> albumSimplifieds = sp.getSimplifiedAlbums(artist.getId());
		albumSimplifieds
				.forEach(albumSimplified -> addAlbum(toAlbum(albumSimplified), getAlbumArtists(albumSimplified)));

	}

}
