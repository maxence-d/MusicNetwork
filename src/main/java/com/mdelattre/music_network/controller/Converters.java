package com.mdelattre.music_network.controller;

import java.util.Arrays;
import java.util.List;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;

import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;

public class Converters {

	public static Artist toArtist(se.michaelthelin.spotify.model_objects.specification.Artist spArtist) {
		return new Artist(spArtist.getId(), spArtist.getName());
	}

	public static Artist toArtist(se.michaelthelin.spotify.model_objects.specification.ArtistSimplified spArtist) {
		return new Artist(spArtist.getId(), spArtist.getName());
	}

	public static Album toAlbum(AlbumSimplified spAlbum) {
		return new Album(spAlbum.getId(), spAlbum.getName());
	}

	public static List<Artist> getAlbumArtists(AlbumSimplified spAlbum) {
		return Arrays.stream(spAlbum.getArtists()).map(spArtist -> toArtist(spArtist)).toList();
	}
}
