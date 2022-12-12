package com.mdelattre.music_network.backend;

import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class testSerializer {

	@Test
	void testDeserArtist() {
		assertNull(Serializer.deserArtist(null));
	}

}
