package com.mdelattre.music_network.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

public class Artist implements Serializable, Comparable<Artist> {

	private final String id;
	private Set<Artist> related = new TreeSet<>();

	public String getId() {
		return id;
	}

	private final String name;

	public Artist(String id, String name) {
		super();
		this.id = id;
		this.name = name;
	}

	public String getName() {
		return name;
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

	public Set<Artist> getRelated() {
		return related;
	}

	public void setRelated(Set<Artist> neighbors) {
		this.related = neighbors;
	}

}
