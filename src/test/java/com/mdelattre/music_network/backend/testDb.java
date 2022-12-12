package com.mdelattre.music_network.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
		assertEquals(db.artists, dbRead.artists);

		// Add artist and write
		db.artists.put("test_key", new Artist("test_id"));
		Database.writeToFile(path, db);

		// Read and compare
		dbRead = Database.readFromFile(path);
		assertTrue(db.artists.equals(dbRead.artists));
	}

	@Test
	void testCanWriteDb() {
		var db = new Database();
		assertNotNull(db);
	}

}
