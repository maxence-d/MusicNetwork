
package com.mdelattre.music_network.controller.events;

import com.mdelattre.music_network.model.Track;

/**
 * An Track was added to the model
 * 
 * @author delat
 *
 */
public class TrackPatchedEvent extends Event {

	public Track track;

	public TrackPatchedEvent(Track track) {
		super();
		this.track = track;
	}
}
