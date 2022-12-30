package com.mdelattre.music_network.controller;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import madeutils.HashBag;
import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Model implements Serializable {
	protected Map<String, Artist> artists = new HashMap<>();
	protected HashBag<String, AlbumSimplified> albumsByArtist = new HashBag<String, AlbumSimplified>();
	protected Map<String, AlbumSimplified> albumSimplifieds = new HashMap<>();
	protected Map<String, Album> albums = new HashMap<>();
	protected Map<TrackSimplified, Tags> tags = new HashMap<>();
}
