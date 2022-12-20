package com.mdelattre.music_network.backend;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import com.mdelattre.music_network.events.Events;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class DatabaseInterface {
	static MadeLogger logger = MadeUtils.getLogger();
	private Database db;

	public Map<String, Artist> getArtists() {
		return db.artists;
	}

	public Artist getArtist(String id) {
		return db.artists.getOrDefault(id, null);
	}

	public boolean writeToFile(Path path) {
		try {
			FileOutputStream fileOutputStream = new FileOutputStream(path.toString());
			ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
			objectOutputStream.writeObject(db);
			objectOutputStream.flush();
			objectOutputStream.close();
			return true;
		} catch (Exception e) {
			logger.severe("Couldn't save database at path %s", path);
			logger.exception(e);
		}
		return false;
	}

	public Database readFromFile(Path path) {
		logger.debug("Read database from path %s", path);
		try {
			if (Files.exists(path) == false) {
				logger.info("Path does not exists: %s, creating new database...", path);
				db = new Database();
			} else {
				FileInputStream fileInputStream = new FileInputStream(path.toString());
				ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
				db = (Database) objectInputStream.readObject();
				if (db == null) {
					logger.severe("Couldn't read database at path %s", path);
				}
				objectInputStream.close();
			}

			logger.debug("Loaded %d artists", db.artists.size());
			return db;
		} catch (Exception e) {
			logger.severe("Couldn't read database at path %s", path);
			logger.exception(e);
		}
		return null;
	}

	public boolean addArtist(Artist artist) {
		if (db.artists.containsKey(artist.getId())) {
			logger.severe("Artist already exists in the database: %s", artist.getId());
			return false;
		}
		db.artists.put(artist.getId(), artist);
		pcs.firePropertyChange(Events.DB_ARTIST_ADD.toString(), null, artist);
		return true;
	}

	public void streamArtists() {
		if (this.db == null)
			return;

		for (Artist artist : this.db.artists.values()) {
			pcs.firePropertyChange(Events.DB_ARTIST_INFO.toString(), null, artist);
		}
	}

	public void streamArtist(Artist artist) {
		if (this.db == null)
			return;
		pcs.firePropertyChange(Events.DB_ARTIST_INFO.toString(), null, artist);
	}

	/* PCS Boilerplate */
	private PropertyChangeSupport pcs = new PropertyChangeSupport(this);

	public void addPropertyChangeListener(PropertyChangeListener pcl) {
		pcs.addPropertyChangeListener(pcl);
	}

	public void removePropertyChangeListener(PropertyChangeListener pcl) {
		pcs.removePropertyChangeListener(pcl);
	}

	public void addRelatedArtist(String id, Artist relatedArtist) {
		db.relatedArtists.add(id, relatedArtist);
	}

}
