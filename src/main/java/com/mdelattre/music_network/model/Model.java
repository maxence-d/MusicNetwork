package com.mdelattre.music_network.model;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import madeutils.HashBag;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.Paging;

public class Model implements Serializable {
	Map<String, Artist> artists = new HashMap<>();
	HashBag<String, AlbumSimplified> albumsByArtist = new HashBag<String, AlbumSimplified>();
	Map<String, AlbumSimplified> albums = new HashMap<>();

	public Artist getArtist(String spId) {
		return artists.getOrDefault(spId, null);
	}

	public void addArtist(Artist artist) {
		artists.put(artist.getId(), artist);
	}

	public Collection<Artist> getArtists() {
		return artists.values();
	}

	public Collection<AlbumSimplified> getAlbumsForArtist(Artist artist) {
		return albumsByArtist.get(artist.getId());
	}

	public void addAlbumsForArtist(Artist artist, Paging<AlbumSimplified> albums) {
		if (albumsByArtist.get(artist.getId()) == null) {
			albumsByArtist.create(artist.getId());
		}
		albumsByArtist.addAll(artist.getId(), Arrays.asList(albums.getItems()));
	}

}
