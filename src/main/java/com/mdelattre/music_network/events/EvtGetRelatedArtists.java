package com.mdelattre.music_network.events;

public class EvtGetRelatedArtists {

	private String spId;

	public EvtGetRelatedArtists(String spId) {
		this.spId = spId;
	}

	public String getSpId() {
		return spId;
	}

}
