package com.mdelattre.music_network.controller.events;

public class ArtistInputEvent extends Event {
	public final String userInput;

	public ArtistInputEvent(String userInput) {
		super();
		this.userInput = userInput;
	}
}
