package com.mdelattre.music_network.model;

import java.util.List;

import com.j256.ormlite.dao.ForeignCollection;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.ForeignCollectionField;

public class Playlist extends SpotifyItem {

	@DatabaseField()
	String owner;

	@DatabaseField
	int tracks = 0;

	@DatabaseField
	int completion = 0;

	@DatabaseField
	int newTracks;

	@ForeignCollectionField(eager = false)
	ForeignCollection<PlaylistTrack> trackLinks;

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

	public int getTracksCount() {
		return tracks;
	}

	public int getCompletion() {
		return completion;
	}

	public void setCompletion(int completion) {
		this.completion = completion;
	}

	public void setTrackCount(int tracks) {
		this.tracks = tracks;
	}

	public int getNewTracks() {
		return newTracks;
	}

	public void setNewTracks(int newTracks) {
		this.newTracks = newTracks;
	}

	public ForeignCollection<PlaylistTrack> getTrackLinks() {
		return trackLinks;
	}

	public List<Track> getTracks() {
		return trackLinks.stream().map(tl -> tl.getTrack()).toList();
	}

}
