package com.mdelattre.music_network.controller.events;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.mdelattre.music_network.model.Artist;

/**
 * Multiple artists were added to the model
 * 
 * @author delat
 *
 */
public class ArtistsAddedEvent extends Event {

	public List<Artist> artists;

	public ArtistsAddedEvent(Collection<Artist> artist) {
		super();
		this.artists = new ArrayList<>(artist);
	}
}