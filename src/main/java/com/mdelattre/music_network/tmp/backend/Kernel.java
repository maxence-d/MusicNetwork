package com.mdelattre.music_network.backend;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.mdelattre.music_network.controller.Security;
import com.mdelattre.music_network.controller.SpotifyService;
import com.mdelattre.music_network.events.Events;
import com.mdelattre.music_network.events.EvtGetRelatedArtists;
import com.mdelattre.music_network.events.EvtSaveDb;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.Paging;

public class Kernel implements PropertyChangeListener {
	static MadeLogger logger = MadeUtils.getLogger();
	SpotifyService sp;
	Path dbPath;
	DatabaseInterface db = new DatabaseInterface();

	public Kernel() {
	}

	public boolean connectToSpotify() {
		logger.info("Connecting to Spotify...");
		sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET);
		logger.info("Connection: %s", sp.isOnline() ? "Online" : "Offline");
		return sp.isOnline();
	}

	public DatabaseInterface getDb() {
		return db;
	}

	public Artist loadArtist(String id) {
		Artist artist = db.getArtist(id);
		if (artist == null) {
			logger.info("Artist %s not in database, getting from Spotify...", id);
			db.addArtist(artist);
		}
		return artist;
	}

	public void loadRelated(Artist artist) {
		Artist[] relateds = sp.getRelated(artist.getId());
		for (var related : relateds) {
			Artist relatedArtist = loadArtist(related.getId());
			db.addRelatedArtist(artist.getId(), relatedArtist);
		}
		db.streamArtist(artist);
	}

	public void loadDisco(Artist artist) {
		Paging<AlbumSimplified> albums = sp.getAlbums(artist.getId());
		for (AlbumSimplified album : albums.getItems()) {

			logger.info(album);
		}
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		logger.debug("%s : %s", evt.getPropertyName(), evt.getNewValue());
		switch (Events.valueOf(evt.getPropertyName())) {
		case EVT_DB_PATH:
			this.dbPath = Paths.get((String) evt.getNewValue());
			break;
		case EVT_MN_SAVE:
			EvtSaveDb saveEvt = (EvtSaveDb) evt.getNewValue();
			db.writeToFile(saveEvt.getPath());
			break;
		case EVT_SP_ID_ENTERED:
			this.loadArtist((String) evt.getNewValue());
			break;
		case EVT_GET_RELATED_ARTISTS:
			var evtRelated = (EvtGetRelatedArtists) evt.getNewValue();
			loadRelated(loadArtist(evtRelated.getSpId()));

		case EVT_GET_DISCO:
			loadDisco(loadArtist((String) evt.getNewValue()));

		default:
			break;

		}
	}

}
