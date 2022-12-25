package com.mdelattre.music_network.model;

import java.util.HashMap;
import java.util.Map;

import se.michaelthelin.spotify.model_objects.specification.Artist;

public class Model {
	Map<String, Artist> artists = new HashMap<>();

	public Artist getArtist(String spId) {
		return artists.getOrDefault(spId, null);
	}

	public void addArtist(Artist artist) {
		artists.put(artist.getId(), artist);
	}

}
