package com.mdelattre.music_network.controller;

import java.util.Arrays;

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class SpUtils {

	public static TrackSimplified trackSimplified(String id, String... artists) {
		return new TrackSimplified.Builder().setId(id).setName("name_" + id).setUri("uri_" + id)
				.setArtists(artistSimplifieds(artists)).build();
	}

	public static Track track(String id, String... artists) {
		return new Track.Builder().setId(id).setName("name_" + id).setUri("uri_" + id)
				.setArtists(artistSimplifieds(artists)).build();
	}

	public static ArtistSimplified[] artistSimplifieds(String... artists) {
		return Arrays.stream(artists)
				.map(a -> new ArtistSimplified.Builder().setId(a).setName("name_" + a).setUri("uri_" + a).build())
				.toArray(ArtistSimplified[]::new);
	}

	public static Artist artist(String id) {
		return new Artist.Builder().setId(id).setName("name_" + id).setUri("uri_" + id).build();
	}

	public static Album album(String id) {
		return new Album.Builder().setId(id).setName("name_" + id).setUri("uri_" + id).build();
	}

	public static AlbumSimplified albumSimplified(String id) {
		return new AlbumSimplified.Builder().setId(id).setName("name_" + id).setUri("uri_" + id).build();
	}

	public static Playlist playlist(String id) {
		return new Playlist.Builder().setId(id).setName("name_" + id).setUri("uri_" + id).build();
	}
}
