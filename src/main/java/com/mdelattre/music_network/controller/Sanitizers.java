package com.mdelattre.music_network.controller;


public class Sanitizers {

	public static String cleanUserInput(String input) {
		if (input.contains("https://open.spotify.com")) {
			if (input.indexOf("?") >= 0)
				input = input.substring(input.lastIndexOf("/") + 1, input.indexOf("?"));
			else
				input = input.substring(input.lastIndexOf("/") + 1);
		}
		return input;
	}

	private Sanitizers() {
		
	}
}
