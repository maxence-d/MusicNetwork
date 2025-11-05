package com.mdelattre.music_network.model;

import java.util.List;
import java.util.Set;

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

	private List<Artist> artists;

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

	public List<Artist> getArtists() {
		return artists;
	}

	public Album setArtists(List<Artist> artists) {
		this.artists = artists;
		return this;
	}

	public void setTracks(Set<Track> tracks2) {
		tracks.addAll(tracks2);
	}
}
