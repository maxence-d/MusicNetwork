package com.mdelattre.music_network.model;

import com.j256.ormlite.field.DatabaseField;

public class Track extends SpotifyItem {

	@DatabaseField(foreign = true, foreignAutoRefresh = true, canBeNull = false)
	Album album;

	public Track() {
	}

	public Track(String id, String name, Album album) {
		super(id, name);
		this.album = album;
		// TODO Auto-generated constructor stub
	}

	public Album getAlbum() {
		return album;
	}

}
