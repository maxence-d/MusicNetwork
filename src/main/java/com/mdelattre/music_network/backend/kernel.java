package com.mdelattre.music_network.backend;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.TreeSet;

import com.mdelattre.music_network.dummy.Security;
import com.mdelattre.music_network.events.Events;
import com.mdelattre.music_network.events.EvtGetRelatedArtists;
import com.mdelattre.music_network.events.EvtSaveDb;
import com.mdelattre.music_network.model.Artist;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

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
		var artist = db.getArtist(id);
		if (artist == null) {
			logger.info("Artist %s not in database, getting from Spotify...", id);
			artist = Serializer.deserArtist(sp.getArtist(id));
			if (artist != null) {
				db.addArtist(artist);
			}
		}
		return artist;
	}

	public Set<Artist> loadRelated(Artist artist) {
		var relateds = sp.getRelated(artist.getId());
		Set<Artist> relatedArtists = new TreeSet<Artist>();
		for (var related : relateds) {
			Artist relatedArtist = loadArtist(related.getId());
			relatedArtists.add(relatedArtist);
		}
		artist.setRelated(relatedArtists);
		db.streamArtist(artist);
		return artist.getRelated();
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
		default:
			break;

		}
	}

}
