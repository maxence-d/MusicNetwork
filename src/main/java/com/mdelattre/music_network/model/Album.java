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

	@DatabaseField
	String date;

	@DatabaseField
	int newTracks;

	@ForeignCollectionField(eager = false)
	ForeignCollection<ArtistAlbum> artistLinks;

	public Album() {

	}

	public Album(String id, String name, String uri, String date) {
		super(id, name, uri);
		this.date = date;
		completion = 0;
	}

	public Album(String id, String name, String uri) {
		this(id, name, uri, "");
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

	public String getDate() {
		return date;
	}

	public int getNewTracks() {
		return newTracks;
	}

	public void setNewTracks(int newTracks) {
		this.newTracks = newTracks;
	}

}
