package com.mdelattre.music_network.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.controller.Security;

class testSpotifyService {

	@Test
	void testConstruction() {
		// Test OK connection
		var sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET);
		assertNotNull(sp.spotifyApi.getAccessToken());
		assertFalse(sp.spotifyApi.getAccessToken().isEmpty());
		// Test NOK connection
		// AccessToken NULL on fail
		sp = new SpotifyService("", "");
		assertNull(sp.spotifyApi.getAccessToken());
	}

	@Test
	void testIsOnline() {
		// Test OK connection
		var sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET);
		assertTrue(sp.isOnline());
		// Test NOK connection
		sp = new SpotifyService("", "");
		assertFalse(sp.isOnline());
		sp = new SpotifyService(Security.CLIENT_ID, "asd");
		assertFalse(sp.isOnline());
	}

	@Test
	void testGetArtist() {
		var sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET);
		var artist = "17MHlwdSz1PIXcfsqaLflw";
		// Test OK
		assertEquals("meme tokyo.", sp.getArtist(artist).getName());
		// Test NOK
		assertNull(sp.getArtist(""));
		assertNull(sp.getArtist("banana"));
		// Test no connection
		var sp_off = new SpotifyService("", "");
		assertNull(sp_off.getArtist(artist));
	}
}
