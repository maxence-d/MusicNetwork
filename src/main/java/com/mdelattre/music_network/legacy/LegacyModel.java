package com.mdelattre.music_network.legacy;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mdelattre.music_network.controller.Tags;

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class LegacyModel implements Serializable {
	private static final long serialVersionUID = -1019275841635158970L;
	protected Map<String, Artist> artists = new HashMap<>();
	protected Map<String, Album> albums = new HashMap<>();
	protected Map<String, Playlist> playlists = new HashMap<>();

	protected Map<String, TrackSimplified> tracks = new HashMap<>();
	protected Map<Artist, Set<String>> artistTracksByName = new HashMap<>();

	protected Map<Artist, HashSet<Album>> albumsByArtist = new HashMap<>();
	protected Map<Album, HashSet<TrackSimplified>> tracksByAlbum = new HashMap<>();
	protected Map<TrackSimplified, Album> trackToAlbum = new HashMap<>();
	protected Map<TrackSimplified, Tags> tags = new HashMap<>();

	protected Map<Playlist, List<PlaylistTrack>> playlistTracks = new HashMap<>();
	protected Map<Artist, HashSet<Artist>> similarTo = new HashMap<>();
	protected Map<Artist, HashSet<Artist>> similarFrom = new HashMap<>();

	protected Set<Artist> nonLoadedArtists = new HashSet<>();
	protected Set<Artist> ignoredArtists = new HashSet<>();
	protected Set<Artist> followed = new HashSet<>();

	private void readObject(java.io.ObjectInputStream in) throws IOException, ClassNotFoundException {
		in.defaultReadObject();
		if (playlistTracks == null) {
			playlistTracks = new HashMap<>();
		}
		if (followed == null) {
			followed = new HashSet<>();
		}
		if (artistTracksByName == null) {
			artistTracksByName = new HashMap<>();
		}
		if (ignoredArtists == null) {
			ignoredArtists = new HashSet<>();
		}

	}
}
