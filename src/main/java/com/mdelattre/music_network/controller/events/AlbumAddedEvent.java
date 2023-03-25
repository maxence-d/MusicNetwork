
package com.mdelattre.music_network.controller.events;

import com.mdelattre.music_network.model.Album;

/**
 * An Album was added to the model
 * 
 * @author delat
 *
 */
public class AlbumAddedEvent extends Event {

	public Album album;

	public AlbumAddedEvent(Album album) {
		super();
		this.album = album;
	}
}
