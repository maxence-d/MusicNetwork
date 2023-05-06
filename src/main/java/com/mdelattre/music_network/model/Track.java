package com.mdelattre.music_network.model;

import com.j256.ormlite.field.DatabaseField;
import com.mdelattre.music_network.controller.Tags;

public class Track extends SpotifyItem {

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	Album album;

	@DatabaseField(canBeNull = false)
	Tags tag;

	public Track() {

	}

	public Track(String id, String name, String uri) {
		super(id, name, uri);
		tag = Tags.NEW;
	}

	public Album getAlbum() {
		return album;
	}

	public Track setAlbum(Album album) {
		this.album = album;
		return this;
	}

	public Tags getTag() {
		return tag;
	}

	public void setTag(Tags tag) {
		this.tag = tag;
	}

	@Override
	public String toString() {
		return "Track [getId()=" + getId() + ", getName()=" + getName() + "]";
	}

}
