package com.mdelattre.music_network.controller;

import java.util.Collection;

import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class CompletionUtils {

	static MadeLogger logger = MadeUtils.getLogger();

	/**
	 * Returns the completion in % as integer (0..100).
	 * Returns -1 if the track list is empty
	 * @param tracks
	 * @return
	 */
	public static int getCompletion(Collection<Track> tracks) {
		assert tracks != null : "null parameter";
		if (tracks.size() == 0)
			return -1;
		int known = (int) tracks.stream().filter(t -> t.getTag() != Tags.NEW).count();
		int completion = 100 * known / tracks.size();
		return completion;
	}

	private CompletionUtils() {

	}
}
