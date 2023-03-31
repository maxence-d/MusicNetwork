
package com.mdelattre.music_network.controller.events;

import com.mdelattre.music_network.model.Album;

/**
 * An Album was added to the model
 * 
 * @author delat
 *
 */
public class AlbumPatchedEvent extends Event {

	public Album album;

	public AlbumPatchedEvent(Album album) {
		super();
		this.album = album;
	}
}
