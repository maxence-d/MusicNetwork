package com.mdelattre.music_network.model;

import com.j256.ormlite.dao.ForeignCollection;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.ForeignCollectionField;

public class Album extends SpotifyItem {

	@ForeignCollectionField(eager = false)
	ForeignCollection<Track> tracks;

	@DatabaseField
	int completion;

	@DatabaseField
	int trackCount;

	public Album() {
	}

	public Album(String id, String name, String uri) {
		super(id, name, uri);
		completion = 0;
	}

	public ForeignCollection<Track> getTracks() {
		return tracks;
	}

	public int getCompletion() {
		return completion;
	}

	public void setCompletion(int completion) {
		this.completion = completion;
	}

	public int getTracksCount() {
		return trackCount;
	}

	public void setCount(int size) {
		this.trackCount = size;
	}
}
