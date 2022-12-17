package com.mdelattre.music_network.backend;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

import com.mdelattre.music_network.model.Artist;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class Database implements Serializable {
	static MadeLogger logger = MadeUtils.getLogger();
	private final Map<String, Artist> artists = new TreeMap<>();

	public Map<String, Artist> getArtists() {
		return artists;
	}

	public Artist getArtist(String id) {
		return artists.getOrDefault(id, null);
	}

	public static boolean writeToFile(Path path, Database db) {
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

	public static Database readFromFile(Path path) {
		try {
			if (Files.exists(path) == false) {
				logger.info("Path does not exists: %s, creating new database...", path);
				return new Database();
			}
			FileInputStream fileInputStream = new FileInputStream(path.toString());
			ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
			Database db = (Database) objectInputStream.readObject();
			objectInputStream.close();
			return db;
		} catch (Exception e) {
			logger.severe("Couldn't read database at path %s", path);
			logger.exception(e);
		}
		return null;
	}

	public boolean addArtist(Artist artist) {
		if (artists.containsKey(artist.getId())) {
			logger.severe("Artist already exists in the database: %s", artist.getId());
			return false;
		}
		artists.put(artist.getId(), artist);
		return true;
	}
}
