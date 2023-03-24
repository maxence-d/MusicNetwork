package com.mdelattre.music_network.model;

import com.j256.ormlite.field.DatabaseField;

public class Track extends SpotifyItem {

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	Album album;

	public Track() {
	}

	public Track(String id, String name) {
		super(id, name);
		// TODO Auto-generated constructor stub
	}

}
