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
	Map<String, Artist> artists = new TreeMap<>();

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
		if (Files.exists(path) == false) {
			logger.severe("Path does not exists: %s", path);
			return null;
		}
		try {
			FileInputStream fileInputStream = new FileInputStream(path.toString());
			ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
			Database db = (Database) objectInputStream.readObject();
			objectInputStream.close();
			return db;
		} catch (Exception e) {
			logger.severe("Couldn't save database at path %s", path);
			logger.exception(e);
		}
		return null;
	}
}
