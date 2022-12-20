package com.mdelattre.music_network.backend;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;

import madeutils.HashBag;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class Database implements Serializable {
	final Map<String, Artist> artists = new TreeMap<>();
	final Map<String, AlbumSimplified> simpleAlbums = new TreeMap<>();
	final HashBag<String, Artist> relatedArtists = new HashBag<>();
}