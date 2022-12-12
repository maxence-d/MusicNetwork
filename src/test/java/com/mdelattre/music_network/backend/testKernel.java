package com.mdelattre.music_network.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.model.Artist;

class testKernel {

	@Test
	void testLoadArtist() {
		var kernel = new Kernel();
		// load incorrect ID is Null
		assertNull(kernel.loadArtist("hello"));
		// load correct ID is ok
		var artist_id = "17MHlwdSz1PIXcfsqaLflw";
		var artist_name = "meme tokyo.";
		var expected_artist = new Artist(artist_id, artist_name);
		assertEquals(expected_artist, kernel.loadArtist(artist_id));

		// load artist from DB is OK
		assertEquals(expected_artist, kernel.loadArtist(artist_id));

	}

}
