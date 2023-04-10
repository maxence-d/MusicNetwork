package com.mdelattre.music_network.model;

import com.j256.ormlite.field.DatabaseField;

public class Artist extends SpotifyItem {

	@DatabaseField
	int completion;

	@DatabaseField
	boolean isFollowed;

	public Artist() {
	}

	public Artist(String id, String name, String uri) {
		super(id, name, uri);
		completion = 0;
	}

	public void setCompletion(int completion) {
		this.completion = completion;
	}

	public int getCompletion() {
		return completion;
	}

	public boolean isFollowed() {
		return isFollowed;
	}

	public void setFollowed(boolean isFollowed) {
		this.isFollowed = isFollowed;
	}

}
