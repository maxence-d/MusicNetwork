package com.mdelattre.music_network.controller.events;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.mdelattre.music_network.model.Playlist;

/**
 * Multiple playlists were added to the model
 * 
 * @author delat
 *
 */
public class PlaylistsAddedEvent extends Event {

	public List<Playlist> playlists;

	public PlaylistsAddedEvent(Collection<Playlist> artist) {
		super();
		this.playlists = new ArrayList<>(artist);
	}
}