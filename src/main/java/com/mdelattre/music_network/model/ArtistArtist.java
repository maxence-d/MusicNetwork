package com.mdelattre.music_network.model;

import java.util.Objects;

import com.j256.ormlite.field.DatabaseField;

public class ArtistArtist {

	@DatabaseField(id = true)
	String id;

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
		this.id = from.getId() + to.getId();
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

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ArtistArtist other = (ArtistArtist) obj;
		return Objects.equals(id, other.id);
	}

}
