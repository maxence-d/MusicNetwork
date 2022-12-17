package com.mdelattre.music_network.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.model.Artist;

class testDb {

	@Test
	void testCanCreateDb() {
		var db = new DatabaseInterface();
		// Can write to non existing file
		Path path = Paths.get("h:\\My Drive\\MusicNetwork\\test.txt");
		DatabaseInterface.writeToFile(path, db);
		assertTrue(Files.exists(path));
		// Can read from file
		var dbRead = DatabaseInterface.readFromFile(path);
		assertEquals(db.getArtists(), dbRead.getArtists());

		// Add artist and write
		db.getArtists().put("test_key", new Artist("test_id", "test_name"));
		DatabaseInterface.writeToFile(path, db);

		// Read and compare
		dbRead = DatabaseInterface.readFromFile(path);
		assertTrue(db.getArtists().equals(dbRead.getArtists()));

		try {
			Files.delete(path);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		assertFalse(Files.exists(path));
		// Can create a new DB if it does not exist
		dbRead = DatabaseInterface.readFromFile(path);
		assertNotNull(dbRead);

		// False on can't write DB
		assertFalse(DatabaseInterface.writeToFile(Paths.get("a:\\test.tmp"), db));

	}

	@Test
	void testCanWriteDb() {
		var db = new DatabaseInterface();
		assertNotNull(db);
	}

	@Test
	void testGetArtist() {
		var db = new DatabaseInterface();
		// test artist does not exists
		assertNull(db.getArtist("test_id"));
		// test artist exists
		var artist = new Artist("test_id", "test_name");
		db.addArtist(artist);
		assertEquals(artist, db.getArtist("test_id"));

	}

	@Test
	void testAddArtist() {
		var db = new DatabaseInterface();
		// test artist does not exists
		var artist = new Artist("test_id", "test_name");
		assertTrue(db.addArtist(artist));
		// test artist exists
		assertFalse(db.addArtist(artist));
	}

}
