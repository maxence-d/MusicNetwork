package com.mdelattre.music_network.controller;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.credentials.AuthorizationCodeCredentials;
import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.requests.authorization.authorization_code.AuthorizationCodeRefreshRequest;

public class SpotifyService {
	static MadeLogger logger = MadeUtils.getLogger();
	SpotifyApi spotifyApi;

	public SpotifyService(String clientId, String clientSecret, String refreshToken, String accessToken) {
		try {

			spotifyApi = new SpotifyApi.Builder().setClientId(clientId).setClientSecret(clientSecret)
					.setRefreshToken(refreshToken).build();
			AuthorizationCodeRefreshRequest authorizationCodeRefreshRequest = spotifyApi.authorizationCodeRefresh()
					.build();

			AuthorizationCodeCredentials authorizationCodeCredentials = authorizationCodeRefreshRequest.execute();

			spotifyApi.setAccessToken(authorizationCodeCredentials.getAccessToken());

			logger.info("Connected to Spotify. Expires in: %s", authorizationCodeCredentials.getExpiresIn());
		} catch (Exception e) {
			logger.exception(e);
			logger.severe("Couldn't connect to Spotify.");
		} catch (AssertionError e) {
			logger.exception(e);
			logger.severe("Couldn't connect to Spotify.");
			logger.exception(e);
		}

	}

	public boolean isOnline() {
		return this.spotifyApi.getAccessToken() != null;
	}

	public Artist getArtist(String spId) {
		try {
			var request = spotifyApi.getArtist(spId).build();
			return request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getArtist with parameter %s", spId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getArtist with parameter %s", spId);
			logger.exception(e);
			return null;
		}
	}

	public Artist[] getRelated(String spId) {
		try {
			var request = spotifyApi.getArtistsRelatedArtists(spId).build();
			return request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getRelated with parameter %s", spId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getRelated with parameter %s", spId);
			logger.exception(e);
			return null;
		}
	}

	public Paging<AlbumSimplified> getSimplifiedAlbums(String spId) {
		return getSimplifiedAlbums(spId, 0);
	}

	public Paging<AlbumSimplified> getSimplifiedAlbums(String spId, int offset) {
		try {
			var request = spotifyApi.getArtistsAlbums(spId).limit(5).offset(offset).build();
			return request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getSimplifiedAlbums with parameter %s", spId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getSimplifiedAlbums with parameter %s", spId);
			logger.exception(e);
			return null;
		}
	}

	public Album getAlbums(String spId) {
		return getAlbum(spId);
	}

	public Album getAlbum(String spId) {
		try {
			var request = spotifyApi.getAlbum(spId).build();
			return request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getAlbum with parameter %s", spId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getAlbum with parameter %s", spId);
			logger.exception(e);
			return null;
		}
	}

	public void playSong(String spId) {

		try {
			var request = spotifyApi.startResumeUsersPlayback().build();
			request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at playSong with parameter %s", spId);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at playSong with parameter %s", spId);
			logger.exception(e);
		}

	}
}
