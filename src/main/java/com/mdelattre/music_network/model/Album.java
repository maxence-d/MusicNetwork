package com.mdelattre.music_network.model;

import com.j256.ormlite.dao.ForeignCollection;
import com.j256.ormlite.field.ForeignCollectionField;

public class Album extends SpotifyItem {

	@ForeignCollectionField
	ForeignCollection<Track> tracks;

	public Album() {
	}

	public Album(String id, String name) {
		super(id, name);
		// TODO Auto-generated constructor stub
	}

	public ForeignCollection<Track> getTracks() {
		return tracks;
	}
}
