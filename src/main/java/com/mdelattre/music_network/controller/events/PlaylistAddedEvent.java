
package com.mdelattre.music_network.controller.events;

import com.mdelattre.music_network.model.Playlist;

/**
 * An Playlist was added to the model
 * 
 * @author delat
 *
 */
public class PlaylistAddedEvent extends Event {

	public Playlist playlist;

	public PlaylistAddedEvent(Playlist playlist) {
		super();
		this.playlist = playlist;
	}
}
