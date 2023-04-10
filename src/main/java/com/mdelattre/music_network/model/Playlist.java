package com.mdelattre.music_network.model;

import com.j256.ormlite.field.DatabaseField;

public class Playlist extends SpotifyItem {

	@DatabaseField()
	String owner;

	public Playlist() {
	}

	public Playlist(String id, String name, String uri) {
		super(id, name, uri);
	}

	public void setOwner(String displayName) {
		this.owner = displayName;
	}

	public String getOwner() {
		return owner;
	}

}
