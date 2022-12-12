package com.mdelattre.music_network.model;

import java.io.Serializable;
import java.util.Objects;

public class Artist implements Serializable, Comparable<Artist> {

	private final String id;
	private String name;

	public Artist(String id) {
		super();
		this.id = id;
	}

	@Override
	public int compareTo(Artist o) {
		return o.id.compareTo(this.id);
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
		Artist other = (Artist) obj;
		return Objects.equals(id, other.id);
	}

}
