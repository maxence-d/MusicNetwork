package com.mdelattre.music_network.model;

import com.j256.ormlite.field.DatabaseField;

public class Track extends SpotifyItem {

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	Album album;

	public Track() {

	}

	public Track(String id, String name) {
		super(id, name);
	}

	public Album getAlbum() {
		return album;
	}

	public Track setAlbum(Album album) {
		this.album = album;
		return this;
	}

}
