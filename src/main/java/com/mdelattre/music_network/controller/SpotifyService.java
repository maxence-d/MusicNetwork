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

import madeutils.MadeException;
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
import se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.Recommendations;
import se.michaelthelin.spotify.model_objects.specification.SavedTrack;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;
import se.michaelthelin.spotify.requests.authorization.authorization_code.AuthorizationCodeRefreshRequest;

public class SpotifyService {
	static MadeLogger logger = MadeUtils.getLogger();
	public SpotifyApi spotifyApi;
	Device device;
	// Batch size for big operations.
	private int batchSize = 50;

	public SpotifyService(String clientId, String clientSecret, String refreshToken, String accessToken)
			throws ParseException, SpotifyWebApiException, IOException {
		spotifyApi = new SpotifyApi.Builder().setClientId(clientId).setClientSecret(clientSecret)
				.setRefreshToken(refreshToken).build();
		AuthorizationCodeRefreshRequest authorizationCodeRefreshRequest = spotifyApi.authorizationCodeRefresh().build();

		AuthorizationCodeCredentials authorizationCodeCredentials = authorizationCodeRefreshRequest.execute();

		spotifyApi.setAccessToken(authorizationCodeCredentials.getAccessToken());

		logger.info("Connected to Spotify. Expires in: %s", authorizationCodeCredentials.getExpiresIn());

		device = spotifyApi.getUsersAvailableDevices().build().execute()[0];
		logger.info("Device set: %s", device.getName());
	}

	public SpotifyService setBatchSize(int size) {
		this.batchSize  = size;
		return this;
	}
	/**
	 * Fetch the Artist for the given ID
	 * @param spId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public Artist getArtist(String spId) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getArtist(spId).build();
		return request.execute();
	}

	/**
	 * Fetch all Artist from their IDs
	 * @param spIds
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<Artist> getArtists(final List<String> spIds)
			throws ParseException, SpotifyWebApiException, IOException {
		List<String> queue = new ArrayList<>(spIds);
		List<Artist> artists = new ArrayList<>();
		do {
			List<String> view = queue.subList(0, Math.min(batchSize, queue.size()));
			String[] uris = view.toArray(new String[0]);
			artists.addAll(Arrays.asList(spotifyApi.getSeveralArtists(uris).build().execute()));
			view.clear();
		} while (queue.size() > 0);
		return artists;
	}

	/**
	 * Returns the artist related to the given artist ID
	 * @param spId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<Artist> getRelatedArtists(String spId) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getArtistsRelatedArtists(spId).build();
		return Arrays.asList(request.execute());
	}

	/**
	 * Get simplified albums for the given artist ID
	 * @param spId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<AlbumSimplified> getSimplifiedAlbums(String spId)
			throws ParseException, SpotifyWebApiException, IOException {
		List<AlbumSimplified> albumSimplifieds = new ArrayList<AlbumSimplified>();

		// Collect all AlbumSimplified together
		Paging<AlbumSimplified> albumPaging = getSimplifiedAlbums(spId, 0);
		albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		while (albumPaging.getNext() != null) {
			albumPaging = getSimplifiedAlbums(spId, albumPaging.getOffset() + batchSize - 1);
			albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		}
		return albumSimplifieds;
	}

	public Paging<AlbumSimplified> getSimplifiedAlbums(String spId, int offset)
			throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getArtistsAlbums(spId).limit(batchSize).offset(offset).build();
		return request.execute();
	}

	public Album getAlbums(String spId) throws ParseException, SpotifyWebApiException, IOException {
		return getAlbum(spId);
	}

	public Album getAlbum(String spId) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getAlbum(spId).build();
		return request.execute();
	}

	public List<Track> getTracks(List<String> spIds) throws ParseException, SpotifyWebApiException, IOException {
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
	}

	public Track getTrack(String spId) throws ParseException, SpotifyWebApiException, IOException {
		return spotifyApi.getTrack(spId).build().execute();
	}

	public Playlist getPlaylist(String spId) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getPlaylist(spId).build();
		return request.execute();
	}

	public List<PlaylistTrack> getPlaylistItems(String spId)
			throws ParseException, SpotifyWebApiException, IOException {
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
	}

	public List<TrackSimplified> getAlbumTracks(String albumId)
			throws ParseException, SpotifyWebApiException, IOException {
		List<TrackSimplified> trackSimplified = new ArrayList<TrackSimplified>();

		Paging<TrackSimplified> trackPaging = getAlbumTracks(albumId, 0);
		trackSimplified.addAll(Arrays.asList(trackPaging.getItems()));
		while (trackPaging.getNext() != null) {
			trackPaging = getAlbumTracks(albumId, trackPaging.getOffset() + trackPaging.getLimit());
			trackSimplified.addAll(Arrays.asList(trackPaging.getItems()));
		}
		return trackSimplified;
	}

	public Paging<TrackSimplified> getAlbumTracks(String albumId, int offset)
			throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getAlbumsTracks(albumId).limit(50).offset(offset).build();
		return request.execute();
	}

	public void playTrack(String uri) throws ParseException, SpotifyWebApiException, IOException {
		String string = String.format("[\"%s\"]", uri);
		JsonArray json = JsonParser.parseString(string).getAsJsonArray();
		var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId()).uris(json).build();
		request.execute();
	}

	public void playAlbum(Album album) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId()).context_uri(album.getUri())
				.build();
		request.execute();
	}

	public void playAlbums(List<Album> albums) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId())
				.context_uri(albums.get(0).getUri()).build();
		request.execute();
		albums.remove(0);
		for (Album album : albums) {
			List<String> uris = Arrays.asList(album.getTracks().getItems()).stream().map(track -> track.getUri())
					.collect(Collectors.toList());
			playTracks(uris);
		}
	}

	public void playTracks(List<String> uris) throws ParseException, SpotifyWebApiException, IOException {
		for (String uri : uris) {
			spotifyApi.addItemToUsersPlaybackQueue(uri).device_id(device.getId()).build().execute();
		}
	}

	public void playPlaylistTrack(PlaylistTrack track, Playlist playlist)
			throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId()).context_uri(playlist.getUri())
				.build();
		request.execute();
	}

	public List<Track> getTopTracks(Artist artist) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getArtistsTopTracks(artist.getId(), CountryCode.JP).build();
		return Arrays.asList(request.execute());
	}

	public Playlist createPlaylist(String name, List<com.mdelattre.music_network.model.Track> tracks)
			throws ParseException, SpotifyWebApiException, IOException {
		var user = spotifyApi.getCurrentUsersProfile().build().execute();
		var playlist = spotifyApi.createPlaylist(user.getId(), name).public_(false).build().execute();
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
		logger.info(json);
		spotifyApi.addItemsToPlaylist(playlist.getId(), json).build().execute();
		// return Arrays.asList(request.execute());
		return playlist;
	}

	public void removeItemsFromPlaylist(String playlistId, Collection<PlaylistTrack> tracks)
			throws ParseException, SpotifyWebApiException, IOException {
		List<PlaylistTrack> tracksBuffer = new ArrayList<>(tracks);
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
	}

	public void removeItemsFromPlaylist(String playlistId, List<String> uris)
			throws ParseException, SpotifyWebApiException, IOException {
		List<String> tracksBuffer = new ArrayList<>(uris);
		while (tracksBuffer.size() > 0) {
			List<String> batch = tracksBuffer.subList(0, Math.min(tracksBuffer.size(), 99));
			// Replace URIs with the dict form
			uris = uris.stream().map(uri -> String.format("{\"uri\":\"%s\"}", uri)).toList();
			uris = batch.stream().map(uri -> String.format("{\"uri\":\"%s\"}", uri)).toList();
			// join and encapsulate
			String string = String.format("[%s]", String.join(",", uris));
			JsonElement json = JsonParser.parseString(string);
			logger.info(json);
			var request = spotifyApi.removeItemsFromPlaylist(playlistId, json.getAsJsonArray());
			request.build().execute();
			tracksBuffer.removeAll(batch);
		}
	}

	public void addItemsToPlaylist(String playlistId, Collection<PlaylistTrack> tracks)
			throws ParseException, SpotifyWebApiException, IOException {
		List<PlaylistTrack> tracksBuffer = new ArrayList<>(tracks);
		while (tracksBuffer.size() > 0) {
			List<PlaylistTrack> batch = tracksBuffer.subList(0, Math.min(tracksBuffer.size(), 99));
			// List URIs
			List<String> uris = batch.stream().map(item -> item.getTrack().getUri()).distinct().toList();
			logger.info(uris);
			var request = spotifyApi.addItemsToPlaylist(playlistId, uris.toArray(new String[0]));
			request.build().execute();
			tracksBuffer.removeAll(batch);
		}
	}

	public void addItemsToPlaylist(String playlistId, List<String> tracksUri)
			throws ParseException, SpotifyWebApiException, IOException {
		List<String> tracksBuffer = new ArrayList<>(tracksUri);
		while (tracksBuffer.size() > 0) {
			List<String> batch = tracksBuffer.subList(0, Math.min(tracksBuffer.size(), 49));
			logger.info(batch);
			var request = spotifyApi.addItemsToPlaylist(playlistId, batch.toArray(new String[0]));
			request.build().execute();
			tracksBuffer.removeAll(batch);
		}
	}

	public ArrayList<Artist> getFollowed() throws ParseException, SpotifyWebApiException, IOException {
		logger.info("Getting followed artists...");
		PagingCursorbased<Artist> paging = spotifyApi.getUsersFollowedArtists(ModelObjectType.ARTIST).limit(50).build()
				.execute();
		logger.info("%d artists followed", paging.getTotal());

		ArrayList<Artist> artists = new ArrayList<>(Arrays.asList(paging.getItems()));
		while (paging.getNext() != null) {
			paging = spotifyApi.getUsersFollowedArtists(ModelObjectType.ARTIST).limit(50)
					.after(artists.get(artists.size() - 1).getId()).build().execute();
			artists.addAll(Arrays.asList(paging.getItems()));
		}
		logger.info("%d artists found", artists.size());
		return artists;
	}

	public List<PlaylistSimplified> getUserPlaylists(String userId) {
		try {
			int offset = 0;
			List<PlaylistSimplified> retList = new ArrayList<>();
			Paging<PlaylistSimplified> paging = spotifyApi.getListOfUsersPlaylists(userId).build().execute();
			retList.addAll(Arrays.asList(paging.getItems()));
			while (paging.getNext() != null) {
				offset += paging.getLimit();
				paging = spotifyApi.getListOfUsersPlaylists(userId).offset(offset).build().execute();
				retList.addAll(Arrays.asList(paging.getItems()));
			}
			return retList;
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			logger.exception(e);
			return null;
		}
	}

	public List<PlaylistSimplified> getCurrentUserPlaylists() {
		try {
			int offset = 0;
			List<PlaylistSimplified> retList = new ArrayList<>();
			Paging<PlaylistSimplified> paging = spotifyApi.getListOfCurrentUsersPlaylists().build().execute();
			retList.addAll(Arrays.asList(paging.getItems()));
			while (paging.getNext() != null) {
				offset += paging.getLimit();
				paging = spotifyApi.getListOfCurrentUsersPlaylists().offset(offset).build().execute();
				retList.addAll(Arrays.asList(paging.getItems()));
			}
			return retList;
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			logger.exception(e);
			return null;
		}
	}

	public void deletePlaylist(String id) {
		try {
			spotifyApi.unfollowPlaylist(id).build().execute();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<SavedTrack> getLikedTracks() {
		try {
			int offset = 0;
			List<SavedTrack> retList = new ArrayList<>();
			Paging<SavedTrack> paging = spotifyApi.getUsersSavedTracks().build().execute();
			retList.addAll(Arrays.asList(paging.getItems()));
			while (paging.getNext() != null) {
				offset += paging.getLimit();
				paging = spotifyApi.getUsersSavedTracks().offset(offset).build().execute();
				retList.addAll(Arrays.asList(paging.getItems()));
			}
			return retList;
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<TrackSimplified> getRelatedTracks(com.mdelattre.music_network.model.Track track) {

		try {
			Recommendations result = spotifyApi.getRecommendations().seed_tracks(track.getId()).limit(50).build()
					.execute();
			return Arrays.asList(result.getTracks());
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public void unlike(List<com.mdelattre.music_network.model.Track> tracks) {
		try {
			List<String> ids = tracks.stream().map(t -> t.getId()).toList();
			spotifyApi.removeUsersSavedTracks(String.join(",", ids.toArray(new String[] {}))).build().execute();

		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

}
