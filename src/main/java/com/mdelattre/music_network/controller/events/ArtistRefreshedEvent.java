package com.mdelattre.music_network.controller.events;

import com.mdelattre.music_network.model.Artist;

public class ArtistRefreshedEvent extends Event {

	public Artist artist;

	public ArtistRefreshedEvent(Artist artist) {
		super();
		this.artist = artist;
	}
}
