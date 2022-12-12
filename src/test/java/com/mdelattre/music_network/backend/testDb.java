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
		var db = new Database();
		// Can write to non existing file
		Path path = Paths.get("h:\\My Drive\\MusicNetwork\\test.txt");
		Database.writeToFile(path, db);
		assertTrue(Files.exists(path));
		// Can read from file
		var dbRead = Database.readFromFile(path);
		assertEquals(db.getArtists(), dbRead.getArtists());

		// Add artist and write
		db.getArtists().put("test_key", new Artist("test_id", "test_name"));
		Database.writeToFile(path, db);

		// Read and compare
		dbRead = Database.readFromFile(path);
		assertTrue(db.getArtists().equals(dbRead.getArtists()));

		try {
			Files.delete(path);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		assertFalse(Files.exists(path));
		// Can create a new DB if it does not exist
		dbRead = Database.readFromFile(path);
		assertNotNull(dbRead);

		// False on can't write DB
		assertFalse(Database.writeToFile(Paths.get("a:\\test.tmp"), db));

	}

	@Test
	void testCanWriteDb() {
		var db = new Database();
		assertNotNull(db);
	}

	@Test
	void testGetArtist() {
		var db = new Database();
		// test artist does not exists
		assertNull(db.getArtist("test_id"));
		// test artist exists
		var artist = new Artist("test_id", "test_name");
		db.addArtist(artist);
		assertEquals(artist, db.getArtist("test_id"));

	}

	@Test
	void testAddArtist() {
		var db = new Database();
		// test artist does not exists
		var artist = new Artist("test_id", "test_name");
		assertTrue(db.addArtist(artist));
		// test artist exists
		assertFalse(db.addArtist(artist));
	}

}
