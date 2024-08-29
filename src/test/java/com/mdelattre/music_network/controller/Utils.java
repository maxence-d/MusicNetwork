package com.mdelattre.music_network.controller;

import java.util.Arrays;
import java.util.List;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Track;

public class Utils {

	public static final String TRACK_1_ARTIST = "TRACK_1_ARTIST";
	public static final String ARTIST_1 = "ARTIST_1";

	private Utils() {

	}

	public static Artist artist(int idx) {
		return new Artist("id" + idx, "name" + idx, "uri" + idx);
	}

	public static List<Artist> artists(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> artist(id)).toList();
	}

	public static Album album(int idx) {
		return new Album("id" + idx, "name" + idx, "uri" + idx);
	}

	public static List<Album> albums(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> album(id)).toList();
	}

	public static Track track(int idx) {
		return new Track("id" + idx, "name" + idx, "uri" + idx);
	}

	public static List<Track> tracks(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> track(id)).toList();
	}

}
