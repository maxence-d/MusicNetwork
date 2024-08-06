package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.CompletionUtils.getCompletion;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.controller.Sanitizers;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class CompletionUtilsTest {
	static MadeLogger logger = MadeUtils.getLogger();

	@Test
	public void test_getCompletion() {

		// Handle null
		assertThrows(AssertionError.class, ()->getCompletion(null));
		
		// Empty list returns -1
		assertEquals(getCompletion(new ArrayList<Track>()), -1);

		// Verify calculation
		Track track1 = new Track().setTag(Tags.NEW);
		Track track2 = new Track().setTag(Tags.NEW);
		Track track3 = new Track().setTag(Tags.NEW);
		List<Track> tracks = Arrays.asList(track1, track2, track3);
		assertEquals(getCompletion(tracks), 0);

		track1.setTag(Tags.KNOW);
		assertEquals(getCompletion(tracks), 100 * 1 / 3);

		track2.setTag(Tags.KNOW);
		track3.setTag(Tags.KNOW);
		assertEquals(getCompletion(tracks), 100);

	}

}
