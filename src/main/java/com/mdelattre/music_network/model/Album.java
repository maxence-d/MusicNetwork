package com.mdelattre.music_network.model;

import java.sql.SQLException;

import com.j256.ormlite.dao.ForeignCollection;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.ForeignCollectionField;

public class Album extends SpotifyItem {

	@ForeignCollectionField
	ForeignCollection<Track> tracks;

	@DatabaseField
	int completion;

	public Album() {
	}

	public Album(String id, String name, String uri) {
		super(id, name, uri);
		completion = 0;
	}

	public ForeignCollection<Track> getTracks() {
		try {
			tracks.refreshCollection();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return tracks;
	}

	public int getCompletion() {
		return completion;
	}

	public void setCompletion(int completion) {
		this.completion = completion;
	}
}
