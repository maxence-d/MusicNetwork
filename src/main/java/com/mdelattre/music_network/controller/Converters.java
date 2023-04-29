package com.mdelattre.music_network.controller;

import java.util.Arrays;
import java.util.List;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Converters {

	public static Artist toArtist(se.michaelthelin.spotify.model_objects.specification.Artist spArtist) {
		return new Artist(spArtist.getId(), spArtist.getName(), spArtist.getUri());
	}

	public static Artist toArtist(se.michaelthelin.spotify.model_objects.specification.ArtistSimplified spArtist) {
		return new Artist(spArtist.getId(), spArtist.getName(), spArtist.getUri());
	}

	public static Album toAlbum(se.michaelthelin.spotify.model_objects.specification.Album spAlbum) {
		return new Album(spAlbum.getId(), spAlbum.getName(), spAlbum.getUri());
	}

	public static Album toAlbum(AlbumSimplified spAlbum) {
		return new Album(spAlbum.getId(), spAlbum.getName(), spAlbum.getUri());
	}

	public static Track toTrack(TrackSimplified spTrack) {
		return new Track(spTrack.getId(), spTrack.getName(), spTrack.getUri());
	}

	public static Track toTrack(se.michaelthelin.spotify.model_objects.specification.Track spTrack) {
		return new Track(spTrack.getId(), spTrack.getName(), spTrack.getUri());
	}

	public static Playlist toPlaylist(se.michaelthelin.spotify.model_objects.specification.Playlist spPlaylist) {
		return new Playlist(spPlaylist.getId(), spPlaylist.getName(), spPlaylist.getUri());
	}

	public static Track toTrack(PlaylistTrack track, Album album) {
		se.michaelthelin.spotify.model_objects.specification.Track spTrack = (se.michaelthelin.spotify.model_objects.specification.Track) track
				.getTrack();
		return new Track(spTrack.getId(), spTrack.getName(), spTrack.getUri());
	}

	public static List<ArtistSimplified> getAlbumArtists(AlbumSimplified spAlbum) {
		return Arrays.asList(spAlbum.getArtists());
	}

	public static List<ArtistSimplified> getTrackArtists(TrackSimplified spTrack) {
		return Arrays.asList(spTrack.getArtists());
	}

	public static List<ArtistSimplified> getTrackArtists(
			se.michaelthelin.spotify.model_objects.specification.Track spTrack) {
		return Arrays.asList(spTrack.getArtists());
	}

}
