package com.mdelattre.music_network;

import static com.mdelattre.music_network.controller.Converters.toArtist;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.model.Artist;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

/**
 * Unit test for simple App.
 */
public class ConvertersTest {
	static MadeLogger logger = MadeUtils.getLogger();

	@Test
	public void test_toArtist() {
		se.michaelthelin.spotify.model_objects.specification.Artist spArtist = new se.michaelthelin.spotify.model_objects.specification.Artist.Builder()
				.setId("1234asdf").setName("Bobson").build();
		Artist eval = new Artist("1234asdf", "Bobson");
		assertEquals(eval, toArtist(spArtist));
		assertEquals(eval.getName(), "Bobson");
		assertEquals(eval.getId(), "1234asdf");
	}

}
