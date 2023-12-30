package com.mdelattre.music_network.controller;

import java.util.Collection;

import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class CompletionUtils {

	static MadeLogger logger = MadeUtils.getLogger();

	public static int getCompletion(Collection<Track> tracks) {
		if (tracks.size() == 0)
			return -1;
		try {
			int known = (int) tracks.stream().filter(t -> t.getTag() != Tags.NEW).count();
			int completion = 100 * known / tracks.size();
			return completion;
		} catch (Exception e) {
			logger.exception(e);
			return 0;
		}
	}
}
