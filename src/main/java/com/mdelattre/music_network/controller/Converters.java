package com.mdelattre.music_network.controller;

import java.util.Arrays;
import java.util.List;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Converters {

	public static Artist toArtist(se.michaelthelin.spotify.model_objects.specification.Artist spArtist) {
		return new Artist(spArtist.getId(), spArtist.getName(), spArtist.getUri());
	}

	public static Artist toArtist(se.michaelthelin.spotify.model_objects.specification.ArtistSimplified spArtist) {
		return new Artist(spArtist.getId(), spArtist.getName(), spArtist.getUri());
	}

	public static List<Artist> toArtists(se.michaelthelin.spotify.model_objects.specification.ArtistSimplified spArtists[]) {
		return Arrays.stream(spArtists).map(sp -> toArtist(sp)).toList();
	}

	public static List<Artist> toArtists(se.michaelthelin.spotify.model_objects.specification.Artist spArtists[]) {
		return Arrays.stream(spArtists).map(sp -> toArtist(sp)).toList();
	}

	public static Album toAlbum(se.michaelthelin.spotify.model_objects.specification.Album spAlbum) {
		return new Album(spAlbum.getId(), spAlbum.getName(), spAlbum.getUri(), spAlbum.getReleaseDate());
	}

	public static Album toAlbum(AlbumSimplified spAlbum) {
		return new Album(spAlbum.getId(), spAlbum.getName(), spAlbum.getUri(), spAlbum.getReleaseDate());
	}

	public static List<Album> toAlbums(se.michaelthelin.spotify.model_objects.specification.AlbumSimplified spAlbums[]) {
		return Arrays.stream(spAlbums).map(sp -> toAlbum(sp)).toList();
	}

	public static List<Album> toAlbums(se.michaelthelin.spotify.model_objects.specification.Album spAlbums[]) {
		return Arrays.stream(spAlbums).map(sp -> toAlbum(sp)).toList();
	}
	public static Track toTrack(TrackSimplified spTrack) {
		return new Track(spTrack.getId(), spTrack.getName(), spTrack.getUri()).setArtists(toArtists(spTrack.getArtists()));;
	}

	public static Track toTrack(se.michaelthelin.spotify.model_objects.specification.Track spTrack) {
		return new Track(spTrack.getId(), spTrack.getName(), spTrack.getUri());
	}

	public static List<Track> toTracks(se.michaelthelin.spotify.model_objects.specification.TrackSimplified spTracks[]) {
		return Arrays.stream(spTracks).map(sp -> toTrack(sp)).toList();
	}

	public static List<Track> toTracks(se.michaelthelin.spotify.model_objects.specification.Track spTracks[]) {
		return Arrays.stream(spTracks).map(sp -> toTrack(sp)).toList();
	}

	public static List<Track> toTracks(se.michaelthelin.spotify.model_objects.specification.SavedTrack spTracks[]) {
		return Arrays.stream(spTracks).map(sp -> toTrack(sp.getTrack())).toList();
	}
	
	public static List<Track> toTracks(se.michaelthelin.spotify.model_objects.specification.PlaylistTrack spTracks[]) {
		return Arrays.stream(spTracks).map(sp -> new Track(sp.getTrack().getId(), sp.getTrack().getName(), sp.getTrack().getUri())).toList();
	}
	
	public static Playlist toPlaylist(se.michaelthelin.spotify.model_objects.specification.Playlist spPlaylist) {
		return new Playlist(spPlaylist.getId(), spPlaylist.getName(), spPlaylist.getUri());
	}

	public static Playlist toPlaylist(se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified spPlaylist) {
		return new Playlist(spPlaylist.getId(), spPlaylist.getName(), spPlaylist.getUri());
	}

	public static List<Playlist> toPlaylists(se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified spPlaylists[]) {
		return Arrays.stream(spPlaylists).map(sp -> toPlaylist(sp)).toList();
	}

	public static List<Playlist> toPlaylists(se.michaelthelin.spotify.model_objects.specification.Playlist spPlaylists[]) {
		return Arrays.stream(spPlaylists).map(sp -> toPlaylist(sp)).toList();
	}
	private Converters() {
		
	}
}
