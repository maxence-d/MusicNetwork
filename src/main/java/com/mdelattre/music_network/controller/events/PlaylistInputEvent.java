package com.mdelattre.music_network.controller.events;

/**
 * Event fired when a user enters an playlist ID via the GUI
 * 
 * @author delat
 *
 */
public class PlaylistInputEvent extends Event {
	public final String userInput;

	public PlaylistInputEvent(String userInput) {
		super();
		this.userInput = userInput;
	}
}
