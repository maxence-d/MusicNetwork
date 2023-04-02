package com.mdelattre.music_network.controller;

import java.util.List;

import com.mdelattre.music_network.model.Track;

public class CompletionUtils {

	public static long getCompletion(List<Track> tracks) {
		long known = tracks.stream().filter(t -> t.getTag() != Tags.NEW).count();
		long completion = 100 * known / tracks.size();
		return completion;
	}
}
