package com.MusicNetwork.reloaded.model;

import madeutils.MadeException;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.requests.data.artists.GetArtistRequest;

public class MnArtistSpotify extends MnArtist {

	public MnArtistSpotify(String uid) {
		super(uid);
		this.url = "https://open.spotify.com/artist/" + uid;
	}

	public void loadFromWeb(SpotifyApi spotifyApi) {
		try {
			GetArtistRequest getArtistRequest = spotifyApi.getArtist("17MHlwdSz1PIXcfsqaLflw").build();
			Artist artist = getArtistRequest.execute();
			this.name = artist.getName();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}
}
