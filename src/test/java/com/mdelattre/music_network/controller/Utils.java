package com.mdelattre.music_network.controller;

import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Utils {

	public static final String TRACK_1_ARTIST = "TRACK_1_ARTIST"; 
	public static final String ARTIST_1 = "ARTIST_1"; 
	private Utils() {
		
	}
	
	public static TrackSimplified makeArtist(String id) {
		
	}
	
	public static TrackSimplified makeTrack(String id) {
		var builder = new TrackSimplified.Builder();
		builder.setId(id);
		switch (id) {
		case TRACK_1_ARTIST: {
			builder.setArtists(null)
		}
		default:
			throw new IllegalArgumentException("Unexpected value: " + key);
		}
	}
}
