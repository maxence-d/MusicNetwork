package com.mdelattre.music_network.controller;

import java.util.Arrays;
import java.util.List;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Track;

import se.michaelthelin.spotify.model_objects.IPlaylistItem;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class Utils {

	private Utils() {

	}

	public static Artist artist(int idx) {
		return new Artist("ar_id" + idx, "name" + idx, "uri" + idx);
	}

	public static Artist artist(String id) {
		return new Artist(id, "name_" + id, "uri_s" + id);
	}

	public static se.michaelthelin.spotify.model_objects.specification.Artist spartist(int idx) {
		return new se.michaelthelin.spotify.model_objects.specification.Artist.Builder().setId("ar_id" + idx)
				.setName("name" + idx).setUri("uri" + idx).build();
	}

	public static se.michaelthelin.spotify.model_objects.specification.ArtistSimplified spsimpartist(int idx) {
		return new se.michaelthelin.spotify.model_objects.specification.ArtistSimplified.Builder().setId("ar_id" + idx)
				.setName("name" + idx).setUri("uri" + idx).build();
	}

	public static List<Artist> artists(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> artist(id)).toList();
	}

	public static Album album(int idx) {
		return new Album("al_id" + idx, "name" + idx, "uri" + idx);
	}

	public static List<Album> albums(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> album(id)).toList();
	}

	public static se.michaelthelin.spotify.model_objects.specification.AlbumSimplified spsimpalbum(int idx) {
		return new se.michaelthelin.spotify.model_objects.specification.AlbumSimplified.Builder().setId("al_id" + idx)
				.setName("name" + idx).setUri("uri" + idx).build();
	}

	public static se.michaelthelin.spotify.model_objects.specification.Album spalbum(int idx,
			TrackSimplified... tracks) {
		Paging<TrackSimplified> ptracks = new Paging.Builder<TrackSimplified>().setItems(tracks).build();
		return new se.michaelthelin.spotify.model_objects.specification.Album.Builder().setId("al_id" + idx)
				.setName("name" + idx).setUri("uri" + idx).setTracks(ptracks).build();
	}

	public static Track track(int idx) {
		return new Track("t_id" + idx, "name" + idx, "uri" + idx);
	}

	public static se.michaelthelin.spotify.model_objects.specification.Track sptrack(int idx,
			ArtistSimplified... artists) {
		return new se.michaelthelin.spotify.model_objects.specification.Track.Builder().setId("t_id" + idx)
				.setName("name" + idx).setUri("uri" + idx).setArtists(artists).build();
	}

	public static se.michaelthelin.spotify.model_objects.specification.TrackSimplified spsimptrack(int idx,
			ArtistSimplified... artists) {
		return new se.michaelthelin.spotify.model_objects.specification.TrackSimplified.Builder().setId("t_id" + idx)
				.setName("name" + idx).setUri("uri" + idx).setArtists(artists).build();
	}

	public static List<Track> tracks(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> track(id)).toList();
	}

	public static PlaylistTrack spplaylisttrack(int idx, ArtistSimplified... artists) {
		return new se.michaelthelin.spotify.model_objects.specification.PlaylistTrack.Builder()
				.setTrack(sptrack(idx, artists)).build();
	}

	public static se.michaelthelin.spotify.model_objects.specification.Playlist spplaylist(int idx,
			se.michaelthelin.spotify.model_objects.specification.Track... tracks) {
		PlaylistTrack[] playlistTracks = Arrays.stream(tracks).map(t -> (PlaylistTrack) new PlaylistTrack.Builder()
				.setTrack((IPlaylistItem) t).setAddedAt(null).setAddedBy(null).build()).toArray(PlaylistTrack[]::new);

		Paging<PlaylistTrack> ptracks = new Paging.Builder<PlaylistTrack>().setItems(playlistTracks)
				.setTotal(tracks.length).build();
		return new se.michaelthelin.spotify.model_objects.specification.Playlist.Builder().setId("pl_id" + idx)
				.setName("name" + idx).setUri("uri" + idx).setTracks(ptracks).build();
	}
}
