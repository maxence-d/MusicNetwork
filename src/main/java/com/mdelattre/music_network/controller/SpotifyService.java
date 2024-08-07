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
import se.michaelthelin.spotify.requests.data.player.StartResumeUsersPlaybackRequest;
import se.michaelthelin.spotify.requests.data.playlists.AddItemsToPlaylistRequest;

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
		this.batchSize = size;
		return this;
	}

	/**
	 * Fetch the Artist for the given ID
	 * 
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
	 * 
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
	 * 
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
	 * 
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
			// Somehow, the behavior is different from other paging. Possible 3rd party
			// library bug?
			// In any case, -1 is required to avoid fetching the same album on each page
			albumPaging = getSimplifiedAlbums(spId, albumPaging.getOffset() + batchSize - 1);
			albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		}
		return albumSimplifieds;
	}

	private Paging<AlbumSimplified> getSimplifiedAlbums(String spId, int offset)
			throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getArtistsAlbums(spId).limit(batchSize).offset(offset).build();
		return request.execute();
	}

	// Get the given album
	public Album getAlbum(String spId) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getAlbum(spId).build();
		return request.execute();
	}

	/**
	 * Get the tracks for the given track IDs
	 * 
	 * @param spIds
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<Track> getTracks(List<String> spIds) throws ParseException, SpotifyWebApiException, IOException {
		List<String> queue = new ArrayList<>(spIds);
		List<Track> tracks = new ArrayList<>();
		do {
			var view = queue.subList(0, Math.min(batchSize, queue.size()));
			String[] uris = view.toArray(new String[0]);
			tracks.addAll(Arrays.asList(spotifyApi.getSeveralTracks(uris).build().execute()));
			view.clear();
		} while (queue.size() > 0);
		return tracks;
	}

	/**
	 * Returns the track information for the given ID
	 * 
	 * @param spId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public Track getTrack(String spId) throws ParseException, SpotifyWebApiException, IOException {
		return spotifyApi.getTrack(spId).build().execute();
	}

	/**
	 * Returns the playlist information for the given ID
	 * 
	 * @param spId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public Playlist getPlaylist(String spId) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getPlaylist(spId).build();
		return request.execute();
	}

	/**
	 * Returns a playlist tracks
	 * 
	 * @param spId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<PlaylistTrack> getPlaylistTracks(String spId)
			throws ParseException, SpotifyWebApiException, IOException {
		List<PlaylistTrack> albumSimplifieds = new ArrayList<PlaylistTrack>();

		// Collect all PlaylistTrack together
		Paging<PlaylistTrack> albumPaging = getPlaylistTracks(spId, 0);
		albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		while (albumPaging.getNext() != null) {
			albumPaging = getPlaylistTracks(spId, albumPaging.getOffset() + batchSize);
			albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		}
		return albumSimplifieds;
	}

	private Paging<PlaylistTrack> getPlaylistTracks(String spId, int offset)
			throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getPlaylistsItems(spId).limit(batchSize).offset(offset).build();
		return request.execute();
	}

	/**
	 * Returns an album's tracks.
	 * 
	 * @param spId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<TrackSimplified> getAlbumTracks(String spId)
			throws ParseException, SpotifyWebApiException, IOException {
		List<TrackSimplified> albumSimplifieds = new ArrayList<TrackSimplified>();

		// Collect all AlbumTrack together
		Paging<TrackSimplified> albumPaging = getAlbumTracks(spId, 0);
		albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		while (albumPaging.getNext() != null) {
			albumPaging = getAlbumTracks(spId, albumPaging.getOffset() + batchSize);
			albumSimplifieds.addAll(Arrays.asList(albumPaging.getItems()));
		}
		return albumSimplifieds;
	}

	private Paging<TrackSimplified> getAlbumTracks(String spId, int offset)
			throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getAlbumsTracks(spId).limit(batchSize).offset(offset).build();
		return request.execute();
	}

	/**
	 * Plays the track on Spotify
	 * 
	 * @param uri
	 * @param send
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public StartResumeUsersPlaybackRequest playTrack(String uri, boolean send)
			throws ParseException, SpotifyWebApiException, IOException {
		String string = String.format("[\"%s\"]", uri);
		JsonArray json = JsonParser.parseString(string).getAsJsonArray();
		var request = spotifyApi.startResumeUsersPlayback().device_id(device.getId()).uris(json).build();
		if (send)
			request.execute();
		return request;
	}

	/**
	 * Returns an artist top trackss
	 * 
	 * @param spId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<Track> getTopTracks(String spId) throws ParseException, SpotifyWebApiException, IOException {
		var request = spotifyApi.getArtistsTopTracks(spId, CountryCode.JP).build();
		return Arrays.asList(request.execute());
	}

	/**
	 * Creates an empty playlist
	 * 
	 * @param name
	 * @param send
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public Playlist createPlaylist(String name, boolean send)
			throws ParseException, SpotifyWebApiException, IOException {
		var user = spotifyApi.getCurrentUsersProfile().build().execute();
		var builder = spotifyApi.createPlaylist(user.getId(), name).public_(false).build();
		if (send) {
			return builder.execute();
		}
		return null;
	}

	/**
	 * Adds tracks to a playlist Returns the requests for testing purpose; these
	 * should not be used otherwise.
	 * 
	 * @param playlistId
	 * @param tracksIds
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public void addItemsToPlaylist(String playlistId, List<String> tracksIds)
			throws ParseException, SpotifyWebApiException, IOException {

		int originalSize = getPlaylistSize(playlistId);

		logger.info("Inserting %d items in %s", tracksIds.size(), playlistId);
		int offset = 0;
		do {
			List<String> ids = tracksIds.subList(offset, Math.min(tracksIds.size(), offset + batchSize));
			JsonArray json = makeUrisJsonArrayForInsert(ids);
			spotifyApi.addItemsToPlaylist(playlistId, json).build().execute();
			offset += batchSize;
		} while (offset < tracksIds.size());

		// Verify operation
		checkPlaylistSize(playlistId, originalSize + tracksIds.size());
	}

	/**
	 * JSON array for insert
	 * 
	 * @param ids
	 * @return
	 */
	protected JsonArray makeUrisJsonArrayForInsert(List<String> ids) {
		// The library recommends this method for faster access.
		String string = String.join("\",\"spotify:track:", ids);
		string = String.format("[\"spotify:track:%s\"]", string);
		JsonArray json = JsonParser.parseString(string).getAsJsonArray();
		return json;

	}

	/**
	 * JSON array for remove
	 * 
	 * @param ids
	 * @return
	 */
	protected JsonArray makeUrisJsonArrayForRemove(List<String> ids) {
		// The library recommends this method for faster access.
		List<String> uris = ids.stream().map(id -> "spotify:track:" + id).toList();
		// Replace URIs with the dict form
		uris = uris.stream().map(uri -> String.format("{\"uri\":\"%s\"}", uri)).toList();
		// join and encapsulate
		String string = String.format("[%s]", String.join(",", uris));
		JsonArray json = JsonParser.parseString(string).getAsJsonArray();
		return json;

	}

	protected boolean checkPlaylistSize(String playlistId, int expected)
			throws ParseException, SpotifyWebApiException, IOException {
		int size = getPlaylistSize(playlistId);
		if (size == expected) {
			logger.info("Playlist %s has %d tracks", playlistId, size);
			return true;
		} else {
			logger.severe("Playlist %s has %d tracks but expected %d", playlistId, size, expected);
			return false;
		}
	}

	/**
	 * Creates a playlist and add the given tracks to it
	 * 
	 * @param name
	 * @param tracks
	 * @param send   TODO
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public Playlist createPlaylistWithTracks(String name, List<com.mdelattre.music_network.model.Track> tracks,
			boolean send) throws ParseException, SpotifyWebApiException, IOException {

		Playlist playlist = createPlaylist(name, send);
		logger.info("Created playlist %s", playlist.getName());
		if (tracks.isEmpty()) {
			logger.info("Playlist %s is empty", playlist.getName());
			return playlist;
		}

		List<String> uris = tracks.stream().map(track -> track.getUri()).collect(Collectors.toList());
		logger.info("Adding %d songs", uris.size());
		addItemsToPlaylist(playlist.getId(), uris);

		return playlist;
	}

	/**
	 * Returns a playlist number of items
	 * 
	 * @param playlistId
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public int getPlaylistSize(String playlistId) throws ParseException, SpotifyWebApiException, IOException {
		return spotifyApi.getPlaylist(playlistId).build().execute().getTracks().getTotal();
	}

	/**
	 * Removes items from a playlist
	 * 
	 * @param playlistId
	 * @param tracksIds
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public void removeItemsFromPlaylist(String playlistId, List<String> tracksIds)
			throws ParseException, SpotifyWebApiException, IOException {

		logger.info("Removing %d items in %s", tracksIds.size(), playlistId);
		int originalSize = getPlaylistSize(playlistId);
		int offset = 0;
		do {
			List<String> ids = tracksIds.subList(offset, Math.min(tracksIds.size(), offset + batchSize));
			JsonArray json = makeUrisJsonArrayForRemove(ids);
			spotifyApi.removeItemsFromPlaylist(playlistId, json).build().execute();
			offset += batchSize;
		} while (offset < tracksIds.size());

		// Verify operation
		checkPlaylistSize(playlistId, originalSize + tracksIds.size());
	}

	/**
	 * Get all artists followed by the user
	 * 
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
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

	/**
	 * Get all playlists owned by the user
	 * 
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<PlaylistSimplified> getCurrentUserPlaylists()
			throws ParseException, SpotifyWebApiException, IOException {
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
	}

	/**
	 * Unfollow a playlist (Spotify doesn't allow deleting a playlist)
	 * 
	 * @param id
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public void deletePlaylist(String id) throws ParseException, SpotifyWebApiException, IOException {
		spotifyApi.unfollowPlaylist(id).build().execute();
	}

	/**
	 * Get all liked tracks for the current user
	 * 
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<SavedTrack> getLikedTracks() throws ParseException, SpotifyWebApiException, IOException {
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
	}

	/**
	 * Get related tracks to the given track
	 * 
	 * @param track
	 * @return
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public List<Track> getRelatedTracks(com.mdelattre.music_network.model.Track track)
			throws ParseException, SpotifyWebApiException, IOException {

		Recommendations result = spotifyApi.getRecommendations().seed_tracks(track.getId()).limit(50).build().execute();
		return Arrays.asList(result.getTracks());
	}

	/**
	 * Unlike a track
	 * 
	 * @param tracks
	 * @throws ParseException
	 * @throws SpotifyWebApiException
	 * @throws IOException
	 */
	public void unlike(List<com.mdelattre.music_network.model.Track> tracks)
			throws ParseException, SpotifyWebApiException, IOException {
		List<String> ids = tracks.stream().map(t -> t.getId()).toList();
		spotifyApi.removeUsersSavedTracks(String.join(",", ids.toArray(new String[] {}))).build().execute();
	}

}
