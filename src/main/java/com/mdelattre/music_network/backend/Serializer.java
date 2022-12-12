package com.mdelattre.music_network.backend;

import com.mdelattre.music_network.model.Artist;

public class Serializer {

	public static Artist deserArtist(se.michaelthelin.spotify.model_objects.specification.Artist artist) {
		if (artist == null) {
			return null;
		}
		Artist retVal = new Artist(artist.getId(), artist.getName());
		return retVal;
	}
}
