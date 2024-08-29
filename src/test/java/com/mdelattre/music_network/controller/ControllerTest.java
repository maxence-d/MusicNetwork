package com.mdelattre.music_network.controller;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.ArtistAlbum;
import com.mdelattre.music_network.model.ArtistArtist;
import com.mdelattre.music_network.model.ArtistTrack;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class ControllerTest {
	static MadeLogger logger = MadeUtils.getLogger();

	private static Model model;
	private static Controller ctl;
	private static SpotifyService sp;

	private static String cyber = "0Pn9eKty96tdakwQBYPWu7";
	private static String nonamera = "7rNZaXvNg2hfUGxQqd0nPe";
	private static String kyunchi = "6OSypK1O2H0k33zP5HtPtI";

	private static final String ALBUM_0_TRACKS = "ALBUM_0_TRACKS";
	private static final String ALBUM_1_TRACKS = "ALBUM_1_TRACKS";
	private static final String ALBUM_2_TRACKS = "ALBUM_2_TRACKS";
	private static final String DEFAULT_ALBUM = "DEFAULT_ALBUM";

	private Artist artist(int idx) {
		return new Artist("id" + idx, "name" + idx, "uri" + idx);
	}

	private List<Artist> artists(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> artist(id)).toList();
	}

	private Album album(int idx) {
		return new Album("id" + idx, "name" + idx, "uri" + idx);
	}

	private List<Album> albums(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> album(id)).toList();
	}

	private Track track(int idx) {
		return new Track("id" + idx, "name" + idx, "uri" + idx);
	}
	
	private List<Track> tracks(int... idx) {
		return Arrays.stream(idx).boxed().map(id -> track(id)).toList();
	}


	@BeforeAll
	public static void onlyOnce() throws Exception {
		model = assertDoesNotThrow(() -> new Model("jdbc:sqlite::memory:", true));
		sp = Mockito.mock(SpotifyService.class);
		ctl = assertDoesNotThrow(() -> new Controller(model).setSp(sp));
		// assertEquals(sp.getAlbumTracks(ALBUM_0_TRACKS), new
		// ArrayList<TrackSimplified>());
	}

	@BeforeEach
	public void beforeEach() throws Exception {
		when(sp.getAlbumTracks(anyString())).thenAnswer( this.new GetAlbumTracksAnswer());
	}

	@Test
	public void test_loadTrack() throws Exception {
		// Call on new track
		// 1 Artist
		{
			Track src = track(1).setArtists(Arrays.asList(artist(1)));
			Track res = assertDoesNotThrow(() -> ctl.loadTrack(src));
			// Track is in model
			assertNotNull(model.getTrack(src.getId()));
			// Track links to artist
			assertEquals(res.getArtistIds(), Arrays.asList(artist(1).getName()));
			List<Artist> at = model.getArtistsForTrack(res);
			assertTrue(at.size() == 1);
			assertTrue(at.contains(artist(1)));
		}
		// 2 Artists
		{
			Track src = track(2).setArtists(artists(1, 2));
			Track res = assertDoesNotThrow(() -> ctl.loadTrack(src));
			// Track is in model
			assertNotNull(model.getTrack(src.getId()));
			// Artists are in model
			assertTrue(model.getArtist(artist(1).getId()) != null);
			assertTrue(model.getArtist(artist(2).getId()) != null);
			// Track links to artist
			assertEquals(res.getArtistIds(), Arrays.asList(artist(1).getName(), artist(2).getName()));
			List<Artist> at = model.getArtistsForTrack(res);
			assertTrue(at.size() == 2);
			assertTrue(at.contains(artist(1)));
			assertTrue(at.contains(artist(2)));
		}
		// Call on existing track
		{
			Track src = track(1).setArtists(Arrays.asList(artist(1)));
			Track res = assertDoesNotThrow(() -> ctl.loadTrack(src));
			assertNotNull(model.getTrack(src.getId()));
		}
	}

	@Test
	public void test_loadAlbum() throws Exception {
		/*
		 * An album with: 1 track with artist 1 1 track with artist 1, 2 1 track with
		 * artist 2, 3
		 */
		Album album = album(1).setArtists(artists(1, 2, 3));
		album = ctl.loadAlbum(album);
		// Album is in model
		assertTrue(model.getAlbum(album.getId()) != null);
		// Artists are in model
		assertTrue(model.getArtist(artist(1).getId()) != null);
		assertTrue(model.getArtist(artist(2).getId()) != null);
		assertTrue(model.getArtist(artist(3).getId()) != null);
		// Album links to artists
		List<Artist> at = model.getArtistsForAlbum(album);
		assertTrue(at.size() == 3);
		assertTrue(at.contains(artist(1)));
		assertTrue(at.contains(artist(2)));
		assertTrue(at.contains(artist(3)));
		// Tracks link to album
		assertEquals(model.getTrack(track(1).getId()).getAlbum(), album);
		assertEquals(model.getTrack(track(2).getId()).getAlbum(), album);
		assertEquals(model.getTrack(track(3).getId()).getAlbum(), album);
		// Album data is correct
		assertTrue(album.getCompletion() == 0);
		assertTrue(album.getTracksCount() == 3);
		assertTrue(album.isShallow() == false);
	}

	@Test
	public void test_loadArtist() throws Exception {
		when(sp.getArtist(artist(1).getId())).thenReturn(artist(1));
		var albums = albums(1,2);
		albums.get(0).setArtists(artists(1,2,3));
		albums.get(1).setArtists(artists(1));
		when(sp.getSimplifiedAlbums(artist(1).getId())).thenReturn(albums);
		when(sp.getRelatedArtists(artist(1).getId())).thenReturn(artists(11,12,13));
		// Load Artist 1
		var id = artist(1).getId();
		ctl.loadArtist(id, false);
		// Artists are in model
		assertTrue(model.getArtist(artist(1).getId()) != null);   
		assertTrue(model.getArtist(artist(2).getId()) != null);   
		assertTrue(model.getArtist(artist(3).getId()) != null);   
		// Albums are in model
		assertTrue(model.getAlbum(album(1).getId()) != null);   
		assertTrue(model.getAlbum(album(2).getId()) != null);   
		// Tracks are in model
		assertTrue(model.getTrack(track(1).getId()) != null);   
		assertTrue(model.getTrack(track(2).getId()) != null);   
		assertTrue(model.getTrack(track(3).getId()) != null);   
		assertTrue(model.getTrack(track(4).getId()) != null);   
		// Tracks link to album
		assertEquals(album(1), model.getTrack(track(1).getId()).getAlbum() );
		assertEquals(album(1), model.getTrack(track(2).getId()).getAlbum() );
		assertEquals(album(1), model.getTrack(track(3).getId()).getAlbum() );
		assertEquals(album(2), model.getTrack(track(4).getId()).getAlbum() );
		// Tracks link to artist
		var a1 = model.getTracksForArtist(artist(1));
		assertEquals(tracks(1,2,4), a1);
		var a2 = model.getTracksForArtist(artist(2));
		assertEquals(tracks(2,3),a2);
		var a3 = model.getTracksForArtist(artist(3));
		assertEquals(tracks(3),a3);
		
		// Artists link to albums (there can be uncredited album artists)
		assertEquals(albums(1,2), model.getAlbumsForArtist(artist(1)));
		assertEquals(albums(1), model.getAlbumsForArtist(artist(2)));
		assertEquals(albums(1), model.getAlbumsForArtist(artist(3)));
		// Artist data is correct
		assertEquals(false, model.getArtist(artist(1).getId()).isShallow() );   
		assertEquals(true,  model.getArtist(artist(2).getId()).isShallow() );   
		assertEquals(true,  model.getArtist(artist(3).getId()).isShallow() );   
		assertEquals(3,  model.getArtist(artist(1).getId()).getTracksCount() );   
		assertEquals(2,  model.getArtist(artist(2).getId()).getTracksCount() );   
		assertEquals(1,  model.getArtist(artist(3).getId()).getTracksCount() );   
		
		
	}

	public class GetAlbumTracksAnswer implements Answer<List<Track>> {

		@Override
		public List<Track> answer(InvocationOnMock invocation) throws Throwable {
			switch ((String) invocation.getArgument(0)) {
			case "id1":
				List<Track> tracks1 = Arrays.asList(
						track(1).setArtists(artists(1)), 
						track(2).setArtists(artists(1, 2)),
						track(3).setArtists(artists(2, 3)));
				return tracks1;
			case "id2":
				List<Track> tracks2 = Arrays.asList(track(4).setArtists(artists(1)));
				return tracks2;
			}
			return null;
		}

	}

}
