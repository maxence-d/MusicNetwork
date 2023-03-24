package com.mdelattre.music_network.controller;

import com.mdelattre.music_network.model.Artist;

public class Converters {

	public static Artist toArtist(se.michaelthelin.spotify.model_objects.specification.Artist spArtist) {
		return new Artist(spArtist.getId(), spArtist.getName());
	}
}
