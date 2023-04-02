
package com.mdelattre.music_network.controller.events;

import com.mdelattre.music_network.model.Artist;

/**
 * An Artist was added to the model
 * 
 * @author delat
 *
 */
public class ArtistLoadEvent extends Event {

	public Artist artist;

	public ArtistLoadEvent(Artist artist) {
		super();
		this.artist = artist;
	}
}
