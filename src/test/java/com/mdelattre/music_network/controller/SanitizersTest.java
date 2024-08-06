package com.mdelattre.music_network.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.controller.Sanitizers;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

/**
 * Unit test for simple App.
 */
public class SanitizersTest {
	static MadeLogger logger = MadeUtils.getLogger();

	@Test
	public void test_cleanArtistUserInput() {

		// Can handle raw ID
		assertEquals(Sanitizers.cleanUserInput("24YRwiUM8Lj1bamuYNbeEr"), "24YRwiUM8Lj1bamuYNbeEr");
		
		// Can handle URL
		assertEquals(Sanitizers.cleanUserInput("https://open.spotify.com/artist/6mEQK9m2krja6X1cfsAjfl"),
				"6mEQK9m2krja6X1cfsAjfl");
		
		// Can handle URL with ?si
		assertEquals(
				Sanitizers.cleanUserInput(
						"https://open.spotify.com/artist/7rNZaXvNg2hfUGxQqd0nPe?si=p7EfTgC8SsuSqLD0dc7eIQ"),
				"7rNZaXvNg2hfUGxQqd0nPe");
	}

}
