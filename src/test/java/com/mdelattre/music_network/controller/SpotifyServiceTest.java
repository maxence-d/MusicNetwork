package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.CompletionUtils.getCompletion;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.hc.core5.http.ParseException;
import org.junit.BeforeClass;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mdelattre.music_network.controller.Sanitizers;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.SavedTrack;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;
import se.michaelthelin.spotify.requests.data.player.StartResumeUsersPlaybackRequest;

/**
 * Requires a Spotify device to be available (i.e. Spotify must be running)
 * 
 * @author
 *
 */
public class SpotifyServiceTest {
	static MadeLogger logger = MadeUtils.getLogger();
	private static SpotifyService sp;
	// artists
	private final String beatles = "3WrFJ7ztbogyGnTHbHJFl2";
	private final String stones = "22bE4uQ6baNwSHPVcDxLCe";
	// albums
	private final String letitbe = "0jTGHV5xqHPvEcwL8f6YU5";
	// tracks
	private final String twoofus = "0CaBBQsaAiRHhiLmzi7ZRp";
	private final String digapony = "4OUmlC67FoPLvQNuE5C7kF";
	// playlists
	private final String release = "37i9dQZEVXbxH8qRCpLJMM";

	// useful to test many albums
	private final String bucket = "0fDF0jjmdouCIeWhNnblwV";

	@BeforeAll
	public static void onlyOnce() {
		sp = assertDoesNotThrow(() -> new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET,
				Security.REFRESH_TOKEN, Security.ACCESS_TOKEN));
		assertNotNull(sp.spotifyApi.getAccessToken());
	}

	@Test
	public void test_getArtist() {
		Artist artist = assertDoesNotThrow(() -> sp.getArtist(beatles));

		assertEquals(beatles, artist.getId());
	}

	@Test
	public void test_getArtists() {
		var ids = Arrays.asList(beatles, stones);

		// Test in 2 batches
		{
			sp.setBatchSize(1);
			List<Artist> artists = assertDoesNotThrow(() -> sp.getArtists(ids));
			assertEquals(2, artists.size());
			assertEquals(beatles, artists.get(0).getId());
			assertEquals(stones, artists.get(1).getId());
		}

		// Test in 1 batch
		{
			sp.setBatchSize(5);
			List<Artist> artists = assertDoesNotThrow(() -> sp.getArtists(ids));
			assertEquals(2, artists.size());
			assertEquals(beatles, artists.get(0).getId());
			assertEquals(stones, artists.get(1).getId());
		}
	}

	@Test
	public void test_getRelatedArtists() {
		List<Artist> artists = assertDoesNotThrow(() -> sp.getRelatedArtists(beatles));
		assertEquals(20, artists.size());
	}

	@Test
	public void test_getSimplifiedAlbums() {
		{
			// Test no loop
			sp.setBatchSize(50);
			List<AlbumSimplified> albums = assertDoesNotThrow(() -> sp.getSimplifiedAlbums(beatles));
			assertEquals(36, albums.size());
		}

		{
			// Tests multiple loops
			sp.setBatchSize(15);
			List<AlbumSimplified> albums = assertDoesNotThrow(() -> sp.getSimplifiedAlbums(beatles));
			assertEquals(36, albums.size());
		}
	}

	@Test
	public void test_getAlbum() {
		Album album = assertDoesNotThrow(() -> sp.getAlbum(letitbe));
		assertEquals("Let It Be (Remastered)", album.getName());
	}

	@Test
	public void test_getTracks() {
		List<String> source = Arrays.asList(twoofus, digapony);
		{
			// Test no loop
			sp.setBatchSize(15);
			var tracks = assertDoesNotThrow(() -> sp.getTracks(source));
			assertEquals(2, tracks.size());
		}
		{
			// Tests multiple loops
			sp.setBatchSize(1);
			var tracks = assertDoesNotThrow(() -> sp.getTracks(source));
			assertEquals(2, tracks.size());
		}
	}

	@Test
	public void test_getTrack() {
		var track = assertDoesNotThrow(() -> sp.getTrack(twoofus));
		assertNotNull(track);
	}

	@Test
	public void test_getPlaylist() {
		var playlist = assertDoesNotThrow(() -> sp.getPlaylist(release));
		assertNotNull(playlist);
	}

	@Test
	public void test_getPlaylistItems() {
		{
			// Test no loop
			sp.setBatchSize(50);
			List<PlaylistTrack> tracks = assertDoesNotThrow(() -> sp.getPlaylistTracks(release));
			assertEquals(30, tracks.size());
		}

		{
			// Tests multiple loops
			sp.setBatchSize(13);
			List<PlaylistTrack> tracks = assertDoesNotThrow(() -> sp.getPlaylistTracks(release));
			assertEquals(30, tracks.size());
		}
	}

	@Test
	public void test_getAlbumTracks() {
		{
			// Test no loop
			sp.setBatchSize(50);
			List<TrackSimplified> tracks = assertDoesNotThrow(() -> sp.getAlbumTracks(letitbe));
			assertEquals(12, tracks.size());
		}

		{
			// Tests multiple loops
			sp.setBatchSize(7);
			List<TrackSimplified> tracks = assertDoesNotThrow(() -> sp.getAlbumTracks(letitbe));
			assertEquals(12, tracks.size());
		}
	}

	@Test
	public void test_playTrack() {
		StartResumeUsersPlaybackRequest request = assertDoesNotThrow(() -> sp.playTrack(twoofus, false));
		assertNotNull(request);
	}

	@Test
	public void test_getTopTracks() {
		var tracks = assertDoesNotThrow(() -> sp.getTopTracks(beatles));
		assertEquals(10, tracks.size());
	}

	@Test
	public void test_createPlaylist() {
		var playlist = assertDoesNotThrow(() -> sp.createPlaylist("name", false));
		assertNull(playlist); // returns null on send = false
	}

	@Test
	public void test_add_remove_ItemsToPlaylist() {
		/**
		 * I couldn't find a way to verify the request from the library, so we run these
		 * tests on real Spotify manually.
		 */
		String testPlaylist = "0NSSbo2NksqguRHZndMqm6";
		List<String> source = Arrays.asList(twoofus, digapony);
		{
			// Test no loop
			sp.setBatchSize(10);
			assertDoesNotThrow(() -> sp.addItemsToPlaylist(testPlaylist, source));
			assertTrue(assertDoesNotThrow(() -> sp.checkPlaylistSize(testPlaylist, 2)));
			assertDoesNotThrow(() -> sp.removeItemsFromPlaylist(testPlaylist, source));
			assertTrue(assertDoesNotThrow(() -> sp.checkPlaylistSize(testPlaylist, 0)));
		}

		{
			// Test loop
			sp.setBatchSize(1);
			assertDoesNotThrow(() -> sp.addItemsToPlaylist(testPlaylist, source));
			assertTrue(assertDoesNotThrow(() -> sp.checkPlaylistSize(testPlaylist, 2)));
			assertDoesNotThrow(() -> sp.removeItemsFromPlaylist(testPlaylist, source));
			assertTrue(assertDoesNotThrow(() -> sp.checkPlaylistSize(testPlaylist, 0)));
		}
	}

	@Test
	public void test_makeUrisJsonArray() {
		{
			List<String> source = Arrays.asList(twoofus);
			String content = String.format("[\"spotify:track:%s\"]", twoofus);
			JsonArray expected = JsonParser.parseString(content).getAsJsonArray();
			assertEquals(expected, sp.makeUrisJsonArrayForInsert(source));
		}
		{
			List<String> source = Arrays.asList(twoofus, digapony);
			String content = String.format("[\"spotify:track:%s\", \"spotify:track:%s\"]", twoofus, digapony);
			JsonArray expected = JsonParser.parseString(content).getAsJsonArray();
			assertEquals(expected, sp.makeUrisJsonArrayForInsert(source));
		}
	}

	@Test
	public void test_getLikedTracks() {
		List<SavedTrack> tracks = assertDoesNotThrow(() -> sp.getLikedTracks());
		assertTrue(tracks.size() > 200);
	}

	@Test
	public void test_getFollowed() {
		List<Artist> artists = assertDoesNotThrow(() -> sp.getFollowed());
		assertTrue(artists.size() > 200);
	}

	@Test
	public void getUserPlaylists() {
		List<PlaylistSimplified> playlists = assertDoesNotThrow(() -> sp.getCurrentUserPlaylists());
		assertTrue(playlists.size() > 10);
	}

	@Test
	public void test_getRelatedTracks() {
		var tracks = assertDoesNotThrow(() -> sp.getRelatedTracks(new Track(twoofus, twoofus, twoofus)));
		assertTrue(tracks.size() > 10);
	}

}
