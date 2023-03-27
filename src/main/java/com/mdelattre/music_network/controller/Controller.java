package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Converters.toArtist;
import static com.mdelattre.music_network.controller.Sanitizers.cleanArtistUserInput;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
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
import se.michaelthelin.spotify.model_objects.specification.Paging;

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
			createAndLoadArtist(event.userInput);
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
			createAndLoadAlbums(artist);

		} catch (SQLException e) {
			logger.exception(e);
		}
	}

	public boolean createAndLoadArtist(String userInput) {
		logger.fine("createAndLoadArtist: %s", userInput);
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

	public void createAndLoadAlbums(Artist artist) {
		logger.fine("createAndLoadAlbums: %s", artist);

		List<AlbumSimplified> albumSimplifieds = new ArrayList<AlbumSimplified>();

		// Collect all AlbumSimplified together
		Paging<AlbumSimplified> albumPaging = sp.getSimplifiedAlbums(artist.getId());
		albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		while (albumPaging.getNext() != null) {
			albumPaging = sp.getSimplifiedAlbums(artist.getId(), albumPaging.getOffset() + albumPaging.getLimit());
			albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		}

		// Convert to Album
		List<Album> albums = albumSimplifieds.stream().map(album -> Converters.toAlbum(album)).toList();

		// Add Albums to model if not exist
		albums.forEach(album -> {
			try {
				if (model.getAlbum(album.getId()) == null) {
					model.addAlbum(album);
				} else {
					logger.info("Album %s already in model", album);
				}
			} catch (SQLException e) {
				logger.exception(e);
			}
		});

		// Albums can have multiple artists; create artists here and link to album
		albumSimplifieds.forEach(albumSimplified -> {
			Arrays.stream(albumSimplified.getArtists()).forEach(artistSimplified -> {
				try {
					if (model.getArtist(artistSimplified.getId()) == null)
						createAndLoadArtist(artistSimplified.getId());
					if (model.getArtistAlbums(model.getArtist(artistSimplified.getId()),
							model.getAlbum(albumSimplified.getId())) == null)
						model.linkArtistAlbum(model.getArtist(artistSimplified.getId()),
								model.getAlbum(albumSimplified.getId()));

				} catch (SQLException e) {
					logger.exception(e);
				}
			});
		});

	}

}
