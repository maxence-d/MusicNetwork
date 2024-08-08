package com.mdelattre.music_network.model;

import java.util.Objects;

import com.j256.ormlite.field.DatabaseField;

public abstract class SpotifyItem {
	@DatabaseField(id = true)
	private String Id;
	@DatabaseField()
	private String Name;
	@DatabaseField()
	private boolean Shallow;
	@DatabaseField //(canBeNull = false)
	String Uri;

	public SpotifyItem() {
	}

	public SpotifyItem(String id, String name, String uri) {
		super();
		Id = id;
		Name = name;
		Shallow = true;
		Uri = uri;
	}

	public String getId() {
		return Id;
	}

	public String getName() {
		return Name;
	}

	@Override
	public int hashCode() {
		return Objects.hash(Id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		SpotifyItem other = (SpotifyItem) obj;
		return Objects.equals(Id, other.Id);
	}

	@Override
	public String toString() {
		return "SpotifyItem [Id=" + Id + ", Name=" + Name + "]";
	}

	public boolean isShallow() {
		return Shallow;
	}

	public void setShallow(boolean shallow) {
		Shallow = shallow;
	}

	public String getUri() {
		return Uri;
	}

	public void setUri(String uri) {
		this.Uri = uri;
	}

	public void setName(String name) {
		Name = name;
	}

}
