package com.mdelattre.music_network.controller;

import java.util.List;

import com.mdelattre.music_network.model.Track;

public class CompletionUtils {

	public static int getCompletion(List<Track> tracks) {
		int known = (int) tracks.stream().filter(t -> t.getTag() != Tags.NEW).count();
		int completion = 100 * known / tracks.size();
		return completion;
	}
}
