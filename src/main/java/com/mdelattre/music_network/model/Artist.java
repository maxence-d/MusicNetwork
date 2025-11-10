package com.mdelattre.music_network.model;

import com.j256.ormlite.dao.ForeignCollection;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.ForeignCollectionField;

public class Artist extends SpotifyItem {

	@DatabaseField
	boolean isFollowed;

	@DatabaseField
	int tracks = 0;

	@DatabaseField
	int completion = 0;

	@DatabaseField
	int newTracks = 0;

	@DatabaseField
	boolean isPlaylistExtracted;

	@ForeignCollectionField(eager = false)
	ForeignCollection<ArtistTrack> trackLinks;

	@ForeignCollectionField(eager = false)
	ForeignCollection<ArtistAlbum> albumLinks;

	public Artist() {
	}

	public Artist(String id, String name, String uri) {
		super(id, name, uri);
	}

	public boolean isFollowed() {
		return isFollowed;
	}

	public void setFollowed(boolean isFollowed) {
		this.isFollowed = isFollowed;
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

	public void setTrackCount(int size) {
		tracks = size;
	}

	public boolean isPlaylistExtracted() {
		return isPlaylistExtracted;
	}

	public void setPlaylistExtracted(boolean isPlaylistExtracted) {
		this.isPlaylistExtracted = isPlaylistExtracted;
	}

	public int getNewTracks() {
		return newTracks;
	}

	public void setNewTracks(int newTracks) {
		this.newTracks = newTracks;
	}

}
