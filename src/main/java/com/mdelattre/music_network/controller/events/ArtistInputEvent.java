package com.mdelattre.music_network.controller.events;

/**
 * Event fired when a user enters an artist ID via the GUI
 * 
 * @author delat
 *
 */
public class ArtistInputEvent extends Event {
	public final String userInput;

	public ArtistInputEvent(String userInput) {
		super();
		this.userInput = userInput;
	}
}
