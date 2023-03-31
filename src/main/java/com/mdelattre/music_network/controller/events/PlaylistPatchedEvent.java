
package com.mdelattre.music_network.controller.events;

import com.mdelattre.music_network.model.Playlist;

/**
 * An Playlist was added to the model
 * 
 * @author delat
 *
 */
public class PlaylistPatchedEvent extends Event {

	public Playlist playlist;

	public PlaylistPatchedEvent(Playlist playlist) {
		super();
		this.playlist = playlist;
	}
}
