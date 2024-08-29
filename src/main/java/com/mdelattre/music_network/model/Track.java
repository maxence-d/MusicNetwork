package com.mdelattre.music_network.model;

import java.util.Arrays;
import java.util.List;

import com.j256.ormlite.field.DatabaseField;
import com.mdelattre.music_network.controller.Tags;

public class Track extends SpotifyItem {

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	Album album;

	@DatabaseField(canBeNull = false)
	Tags tag;

	@DatabaseField()
	private String ArtistNames;

	@DatabaseField()
	private String ArtistIds;

	private List<Artist> artists;
	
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

	public List<String> getArtistIds() {
		return Arrays.asList(ArtistNames.split(":"));
	}

	/**
	 * Must be a : separated string
	 * 
	 * @param artistNames
	 */
	public void setArtistNames(String artistNames) {
		ArtistNames = artistNames;
	}

	/**
	 * Must be a : separated string
	 * 
	 * @param artistNames
	 */
	public void setArtistIds(String artistIds) {
		ArtistIds = artistIds;
	}

	public List<Artist> getArtists() {
		return artists;
	}

	public Track setArtists(List<Artist> artists) {
		this.artists = artists;
		return this;
	}

}
