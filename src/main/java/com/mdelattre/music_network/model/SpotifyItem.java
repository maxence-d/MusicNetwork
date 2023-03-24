package com.mdelattre.music_network.model;

import com.j256.ormlite.field.DatabaseField;

public abstract class SpotifyItem {
	@DatabaseField(id = true)
	private String Id;
	@DatabaseField()
	private String Name;

	public SpotifyItem() {
	}

	public SpotifyItem(String id, String name) {
		super();
		Id = id;
		Name = name;
	}

}
