
package com.mdelattre.music_network.controller.events;

import java.util.List;

import com.mdelattre.music_network.model.Track;

/**
 * An Track was added to the model
 * 
 * @author delat
 *
 */
public class MarkTracksCompleted extends Event {

	public List<Track> tracks;

	public MarkTracksCompleted(List<Track> tracks) {
		super();
		this.tracks = tracks;
	}
}
