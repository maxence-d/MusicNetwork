package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.CompletionUtils.getCompletion;
import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.BeforeClass;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.controller.Sanitizers;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;

/**
 * Requires a Spotify device to be available (i.e. Spotify must be running)
 * 
 * @author
 *
 */
public class SpotifyServiceTest {
	static MadeLogger logger = MadeUtils.getLogger();
	private static SpotifyService sp;
	private final String beatles = "3WrFJ7ztbogyGnTHbHJFl2";
	private final String stones = "22bE4uQ6baNwSHPVcDxLCe";
	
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

}
