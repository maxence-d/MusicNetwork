package com.mdelattre.music_network.model;

import com.j256.ormlite.dao.ForeignCollection;

public class Playlist extends SpotifyItem {

	public Playlist() {
	}

	public Playlist(String id, String name) {
		super(id, name);
		// TODO Auto-generated constructor stub
	}

	public ForeignCollection<Track> getTracks() {
		return tracks;
	}

}
