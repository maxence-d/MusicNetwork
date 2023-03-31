package com.mdelattre.music_network.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.hc.core5.http.ParseException;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.neovisionaries.i18n.CountryCode;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.enums.ModelObjectType;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.credentials.AuthorizationCodeCredentials;
import se.michaelthelin.spotify.model_objects.miscellaneous.Device;
import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.PagingCursorbased;
import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;
import se.michaelthelin.spotify.requests.authorization.authorization_code.AuthorizationCodeRefreshRequest;

public class SpotifyService {
	static MadeLogger logger = MadeUtils.getLogger();
	SpotifyApi spotifyApi;
	Device device;

	public SpotifyService(String clientId, String clientSecret, String refreshToken, String accessToken) {
		try {

			spotifyApi = new SpotifyApi.Builder().setClientId(clientId).setClientSecret(clientSecret)
					.setRefreshToken(refreshToken).build();
			AuthorizationCodeRefreshRequest authorizationCodeRefreshRequest = spotifyApi.authorizationCodeRefresh()
					.build();

			AuthorizationCodeCredentials authorizationCodeCredentials = authorizationCodeRefreshRequest.execute();

			spotifyApi.setAccessToken(authorizationCodeCredentials.getAccessToken());

			logger.info("Connected to Spotify. Expires in: %s", authorizationCodeCredentials.getExpiresIn());
			setDevice();
		} catch (Exception e) {
			logger.exception(e);
			logger.severe("Couldn't connect to Spotify.");
		} catch (AssertionError e) {
			logger.exception(e);
			logger.severe("Couldn't connect to Spotify.");
			logger.exception(e);
		}

	}

	private void setDevice() {
		try {
			device = spotifyApi.getUsersAvailableDevices().build().execute()[0];
			logger.info("Device set: %s", device.getName());
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SpotifyWebApiException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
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

	public List<Artist> getArtists(final List<String> spIds) {
		if (spIds.isEmpty())
			return new ArrayList<Artist>();
		try {
			List<String> queue = new ArrayList<>(spIds);
			List<Artist> artists = new ArrayList<>();
			do {
				var REQ_SIZE = 50;
				List<String> view = queue.subList(0, Math.min(REQ_SIZE, queue.size()));
				String[] uris = view.toArray(new String[0]);
				artists.addAll(Arrays.asList(spotifyApi.getSeveralArtists(uris).build().execute()));
				view.clear();
			} while (queue.size() > 0);
			return artists;
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getArtists with parameter %s", spIds);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getArtists with parameter %s", spIds);
			logger.exception(e);
			return null;
		}
	}

	public List<Artist> getRelatedArtists(String spId) {
		try {
			var request = spotifyApi.getArtistsRelatedArtists(spId).build();
			return Arrays.asList(request.execute());
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getRelatedArtists with parameter %s", spId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getRelatedArtists with parameter %s", spId);
			logger.exception(e);
			return null;
		}
	}

	public List<AlbumSimplified> getSimplifiedAlbums(String spId) {
		List<AlbumSimplified> albumSimplifieds = new ArrayList<AlbumSimplified>();

		// Collect all AlbumSimplified together
		Paging<AlbumSimplified> albumPaging = getSimplifiedAlbums(spId, 0);
		albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		while (albumPaging.getNext() != null) {
			albumPaging = getSimplifiedAlbums(spId, albumPaging.getOffset() + albumPaging.getLimit());
			albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		}
		return albumSimplifieds;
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

	public List<Track> getTracks(List<String> spIds) {
		try {
			List<String> queue = new ArrayList<>(spIds);
			List<Track> tracks = new ArrayList<>();
			do {
				var REQ_SIZE = 50;
				var view = queue.subList(0, Math.min(REQ_SIZE, queue.size()));
				String[] uris = view.toArray(new String[0]);
				tracks.addAll(Arrays.asList(spotifyApi.getSeveralTracks(uris).build().execute()));
				view.clear();
			} while (queue.size() > 0);
			return tracks;
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getTracks with parameter %s", spIds);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getTracks with parameter %s", spIds);
			logger.exception(e);
			return null;
		}
	}

	public Playlist getPlaylist(String spId) {
		try {
			var request = spotifyApi.getPlaylist(spId).build();
			return request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getPlaylist with parameter %s", spId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getPlaylist with parameter %s", spId);
			logger.exception(e);
			return null;
		}
	}

	public List<PlaylistTrack> getPlaylistItems(String spId) {
		try {
			List<PlaylistTrack> tracks = new ArrayList<>();
			var offset = 0;
			do {
				var request = spotifyApi.getPlaylistsItems(spId).offset(offset).build();
				var result = request.execute();
				tracks.addAll(Arrays.asList(result.getItems()));
				if (result.getNext() == null) {
					break;
				}
				offset += result.getItems().length;
			} while (true);
			return tracks;
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getPlaylistItems with parameter %s", spId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getPlaylistItems with parameter %s", spId);
			logger.exception(e);
			return null;
		}
	}

	public List<TrackSimplified> getAlbumTracks(String albumId) {
		try {
			List<TrackSimplified> trackSimplified = new ArrayList<TrackSimplified>();

			Paging<TrackSimplified> trackPaging = getAlbumTracks(albumId, 0);
			trackSimplified.addAll(Arrays.asList(trackPaging.getItems()));
			while (trackPaging.getNext() != null) {
				trackPaging = getAlbumTracks(albumId, trackPaging.getOffset() + trackPaging.getLimit());
				trackSimplified.addAll(Arrays.asList(trackPaging.getItems()));
			}
			return trackSimplified;

		} catch (Exception e) {
			logger.severe("SpotifyService: error at getTracks with parameter %s", albumId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getTracks with parameter %s", albumId);
			logger.exception(e);
			return null;
		}
	}

	public Paging<TrackSimplified> getAlbumTracks(String albumId, int offset) {
		try {
			var request = spotifyApi.getAlbumsTracks(albumId).limit(50).offset(offset).build();
			return request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getAlbumTracks with parameter %s", albumId);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getAlbumTracks with parameter %s", albumId);
			logger.exception(e);
			return null;
		}
	}

	public void playTrack(String uri) {
		try {
			String string = String.format("[\"%s\"]", uri);
			JsonArray json = JsonParser.parseString(string).getAsJsonArray();
			var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId()).uris(json).build();
			request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at playTrack with parameter %s", uri);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at playTrack with parameter %s", uri);
			logger.exception(e);
		}
	}

	public void playAlbum(Album album) {
		try {
			var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId()).context_uri(album.getUri())
					.build();
			request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at playAlbum with parameter %s", album);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at playAlbum with parameter %s", album);
			logger.exception(e);
		}
	}

	public void playAlbums(List<Album> albums) {
		try {
			var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId())
					.context_uri(albums.get(0).getUri()).build();
			request.execute();
			albums.remove(0);
			for (Album album : albums) {
				List<String> uris = Arrays.asList(album.getTracks().getItems()).stream().map(track -> track.getUri())
						.collect(Collectors.toList());
				playTracks(uris);
			}
		} catch (Exception e) {
			logger.severe("SpotifyService: error at playAlbums with parameter %s", albums);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at playAlbums with parameter %s", albums);
			logger.exception(e);
		}
	}

	public void playTracks(List<String> uris) {
		try {
			for (String uri : uris) {
				spotifyApi.addItemToUsersPlaybackQueue(uri).device_id(device.getId()).build().execute();
			}
		} catch (Exception e) {
			logger.severe("SpotifyService: error at playTracks with parameter %s", uris);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at playTracks with parameter %s", uris);
			logger.exception(e);
		}
	}

	public void playPlaylistTrack(PlaylistTrack track, Playlist playlist) {
		try {
			var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId()).context_uri(playlist.getUri())
					.build();
			request.execute();
		} catch (Exception e) {
			logger.severe("SpotifyService: error at playPlaylistTrack with parameter %s", track);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at playPlaylistTrack with parameter %s", track);
			logger.exception(e);
		}

	}

	public List<Track> getTopTracks(Artist artist) {
		try {
			var request = spotifyApi.getArtistsTopTracks(artist.getId(), CountryCode.JP).build();
			return Arrays.asList(request.execute());
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getTopTracks with parameter %s", artist);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getTopTracks with parameter %s", artist);
			logger.exception(e);
		}
		return null;
	}

	public Playlist createPlaylist(String name, List<TrackSimplified> tracks) {
		try {
			var user = spotifyApi.getCurrentUsersProfile().build().execute();
			var playlist = spotifyApi.createPlaylist(user.getId(), name).build().execute();
			if (tracks.isEmpty()) {
				logger.info("Created empty playlist %s", name);
				return playlist;
			}

			List<String> uris = tracks.stream().map(track -> track.getUri()).collect(Collectors.toList());
			logger.info("Adding %d songs", uris.size());
			while (uris.size() > 100) {
				String string = String.join("\",\"", uris.subList(0, 99));
				string = String.format("[\"%s\"]", string);
				JsonArray json = JsonParser.parseString(string).getAsJsonArray();
				logger.info(json);
				spotifyApi.addItemsToPlaylist(playlist.getId(), json).build().execute();
				uris.subList(0, 99).clear();
			}
			String string = String.join("\",\"", uris);
			string = String.format("[\"%s\"]", string);
			JsonArray json = JsonParser.parseString(string).getAsJsonArray();
			// logger.info(json);
			spotifyApi.addItemsToPlaylist(playlist.getId(), json).build().execute();
			// return Arrays.asList(request.execute());
			return playlist;
		} catch (Exception e) {
			logger.severe("SpotifyService: error at createPlaylist with parameter %s", name);
			logger.exception(e);
			return null;
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at createPlaylist with parameter %s", name);
			logger.exception(e);
			return null;
		}
	}

	public void removeItemsFromPlaylist(String playlistId, Collection<PlaylistTrack> tracks) {
		List<PlaylistTrack> tracksBuffer = new ArrayList<>(tracks);
		try {
			while (tracksBuffer.size() > 0) {
				List<PlaylistTrack> batch = tracksBuffer.subList(0, Math.min(tracksBuffer.size(), 99));
				// List URIs
				List<String> uris = batch.stream().map(item -> item.getTrack().getUri()).toList();
				// Replace URIs with the dict form
				uris = uris.stream().map(uri -> String.format("{\"uri\":\"%s\"}", uri)).toList();
				// join and encapsulate
				String string = String.format("[%s]", String.join(",", uris));
				JsonElement json = JsonParser.parseString(string);
				logger.info(json);
				var request = spotifyApi.removeItemsFromPlaylist(playlistId, json.getAsJsonArray());
				request.build().execute();
				tracksBuffer.removeAll(batch);
			}
		} catch (Exception e) {
			logger.severe("SpotifyService: error at removeItemsFromPlaylist with parameter %s", playlistId);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at removeItemsFromPlaylist with parameter %s", playlistId);
			logger.exception(e);
		}
	}

	public void addItemsToPlaylist(String playlistId, Collection<PlaylistTrack> tracks) {
		List<PlaylistTrack> tracksBuffer = new ArrayList<>(tracks);
		try {
			while (tracksBuffer.size() > 0) {
				List<PlaylistTrack> batch = tracksBuffer.subList(0, Math.min(tracksBuffer.size(), 99));
				// List URIs
				List<String> uris = batch.stream().map(item -> item.getTrack().getUri()).distinct().toList();
				logger.info(uris);
				var request = spotifyApi.addItemsToPlaylist(playlistId, uris.toArray(new String[0]));
				request.build().execute();
				tracksBuffer.removeAll(batch);
			}
		} catch (Exception e) {
			logger.severe("SpotifyService: error at addItemsToPlaylist with parameter %s", playlistId);
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at addItemsToPlaylist with parameter %s", playlistId);
			logger.exception(e);
		}
	}

	public ArrayList<Artist> getFollowed() {
		try {
			logger.info("Getting followed artists...");
			PagingCursorbased<Artist> paging = spotifyApi.getUsersFollowedArtists(ModelObjectType.ARTIST).limit(50)
					.build().execute();
			logger.info("%d artists followed", paging.getTotal());

			ArrayList<Artist> artists = new ArrayList<>(Arrays.asList(paging.getItems()));
			while (paging.getNext() != null) {
				paging = spotifyApi.getUsersFollowedArtists(ModelObjectType.ARTIST).limit(50)
						.after(artists.get(artists.size() - 1).getId()).build().execute();
				artists.addAll(Arrays.asList(paging.getItems()));
			}
			logger.info("%d artists found", artists.size());
			return artists;
		} catch (Exception e) {
			logger.severe("SpotifyService: error at getFollowed");
			logger.exception(e);
		} catch (AssertionError e) {
			logger.severe("SpotifyService: error at getFollowed");
			logger.exception(e);
		}
		return null;
	}

}
