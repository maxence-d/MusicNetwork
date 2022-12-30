package com.mdelattre.music_network.controller;

import java.io.Serializable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Model implements Serializable {
	protected Map<String, Artist> artists = new HashMap<>();
	protected Map<String, Album> albums = new HashMap<>();

	protected Map<Artist, HashSet<Album>> albumsByArtist = new HashMap<>();
	protected Map<Album, HashSet<TrackSimplified>> tracksByAlbum = new HashMap<>();
	protected Map<TrackSimplified, Album> trackToAlbum = new HashMap<>();
	protected Map<TrackSimplified, Tags> tags = new HashMap<>();
}
