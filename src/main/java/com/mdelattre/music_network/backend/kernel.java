package com.mdelattre.music_network.backend;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.nio.file.Paths;

import com.mdelattre.music_network.dummy.Security;
import com.mdelattre.music_network.events.Events;
import com.mdelattre.music_network.model.Artist;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class Kernel implements PropertyChangeListener {
	SpotifyService sp;

	public Kernel() {
		logger.info("Connecting to Spotify...");
		sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET);
		logger.info("Connection: %s", sp.isOnline() ? "Online" : "Offline");
	}

	static MadeLogger logger = MadeUtils.getLogger();
	Database db = Database.readFromFile(Paths.get("h:\\My Drive\\MusicNetwork\\database.db"));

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

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.EVT_SP_ID_ENTERED) {
			this.loadArtist((String) evt.getNewValue());
		}
	}

}
