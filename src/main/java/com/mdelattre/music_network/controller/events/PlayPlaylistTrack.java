package com.mdelattre.music_network.controller.events;

import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;

public class PlayPlaylistTrack {
	private PlaylistTrack track;
	private Playlist playlist;

	public PlayPlaylistTrack(PlaylistTrack playlistTrack, Playlist playlist) {
		super();
		this.track = playlistTrack;
		this.playlist = playlist;
	}

	public PlaylistTrack getTrack() {
		return track;
	}

	public Playlist getPlaylist() {
		return playlist;
	}

}
