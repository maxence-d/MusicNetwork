package com.mdelattre.music_network.model;

import java.util.Arrays;
import java.util.List;

import com.j256.ormlite.dao.ForeignCollection;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.field.ForeignCollectionField;
import com.mdelattre.music_network.controller.Tags;

public class Track extends SpotifyItem {

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	Album album;

	@DatabaseField(canBeNull = false)
	Tags tag;

	@DatabaseField()
	private String ArtistNames;

	@ForeignCollectionField(eager = false)
	ForeignCollection<ArtistTrack> artistLinks;

	@ForeignCollectionField(eager = false)
	ForeignCollection<PlaylistTrack> playlistLinks;

	public Track() {

	}

	public Track(String id, String name, String uri) {
		super(id, name, uri);
		tag = Tags.FRESH;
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

	public Track setTag(Tags tag) {
		this.tag = tag;
		return this;
	}

	@Override
	public String toString() {
		return "Track [getId()=" + getId() + ", getName()=" + getName() + "]";
	}

	public List<String> getArtistNames() {
		if (this.ArtistNames != null)
			return Arrays.asList(ArtistNames.split(":"));
		return List.of("");
	}

	/**
	 * Must be a : separated string
	 *
	 * @param artistNames
	 */
	public void setArtistNames(String artistNames) {
		ArtistNames = artistNames;
	}

	public ForeignCollection<ArtistTrack> getArtistLinks() {
		return artistLinks;
	}

	public ForeignCollection<PlaylistTrack> getPlaylistLinks() {
		return playlistLinks;
	}

}
