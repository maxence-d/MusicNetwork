package com.mdelattre.music_network.model;

import com.j256.ormlite.field.DatabaseField;

public class ArtistArtist {

	@DatabaseField(generatedId = true)
	int id;

	@DatabaseField(foreign = true, foreignAutoRefresh = false, index = true, uniqueCombo = true)
	Artist from;

	@DatabaseField(foreign = true, foreignAutoRefresh = false, index = true, uniqueCombo = true)
	Artist to;

	ArtistArtist() {
		// for ormlite
	}

	public ArtistArtist(Artist from, Artist to) {
		this.from = from;
		this.to = to;
	}

	public Artist getFrom() {
		return from;
	}

	public void setFrom(Artist from) {
		this.from = from;
	}

	public Artist getTo() {
		return to;
	}

	public void setTo(Artist to) {
		this.to = to;
	}

}
