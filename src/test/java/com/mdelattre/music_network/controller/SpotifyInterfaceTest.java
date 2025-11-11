package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.SpUtils.album;
import static com.mdelattre.music_network.controller.SpUtils.albumSimplified;
import static com.mdelattre.music_network.controller.SpUtils.artist;
import static com.mdelattre.music_network.controller.SpUtils.track;
import static com.mdelattre.music_network.controller.SpUtils.trackSimplified;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class SpotifyInterfaceTest {
	static MadeLogger logger = MadeUtils.getLogger();

	private static Model model;
	private static SpotifyService sp;
	private static SpotifyInterface si;

	@BeforeAll
	public static void onlyOnce() throws Exception {
	}

	@BeforeEach
	public void beforeEach() throws Exception {
		sp = Mockito.mock(SpotifyService.class);
		model = assertDoesNotThrow(() -> new Model("jdbc:sqlite::memory:", true));
		si = new SpotifyInterface(model, sp);
		prepareSp();
	}

	private void prepareSp() throws Exception {
		var t1 = trackSimplified("T1", "A1");
		var t2 = trackSimplified("T2", "A1");
		var t3 = trackSimplified("T3", "A2");
		var t4 = trackSimplified("T4", "A2");
		var t5 = trackSimplified("T5", "A1");
		var t6 = trackSimplified("T6", "A2");
		var t7 = trackSimplified("T7", "A1", "A2");
		var t8 = trackSimplified("T8", "A3");
		var t9 = trackSimplified("T9", "A3");
		var t10 = trackSimplified("T10", "A2");
		var t11 = trackSimplified("T11", "A3");
		var t12 = trackSimplified("T12", "A2", "A3");
		var al1 = album("AL1");
		var al2 = album("AL2");
		var al3 = album("AL3");
		var al4 = album("AL4");
		var al5 = album("AL5");
		var als1 = albumSimplified("AL1");
		var als2 = albumSimplified("AL2");
		var als3 = albumSimplified("AL3");
		var als4 = albumSimplified("AL4");
		var als5 = albumSimplified("AL5");
		var a1 = artist("A1");
		var a2 = artist("A2");
		var a3 = artist("A3");

		var p1 = SpUtils.playlist("P1");

		when(sp.getArtist("A1")).thenReturn(a1);
		when(sp.getArtist("A2")).thenReturn(a2);
		when(sp.getArtist("A3")).thenReturn(a3);
		when(sp.getAlbum("AL1")).thenReturn(al1);
		when(sp.getAlbum("AL2")).thenReturn(al2);
		when(sp.getAlbum("AL3")).thenReturn(al3);
		when(sp.getAlbum("AL4")).thenReturn(al4);
		when(sp.getAlbum("AL5")).thenReturn(al5);
		when(sp.getArtistAlbums("A1")).thenReturn(List.of(als1, als3));
		when(sp.getArtistAlbums("A2")).thenReturn(List.of(als2, als3, als5));
		when(sp.getArtistAlbums("A3")).thenReturn(List.of(als4, als5));
		when(sp.getAlbumTracks("AL1")).thenReturn(List.of(t1, t2));
		when(sp.getAlbumTracks("AL2")).thenReturn(List.of(t3, t4));
		when(sp.getAlbumTracks("AL3")).thenReturn(List.of(t5, t6, t7));
		when(sp.getAlbumTracks("AL4")).thenReturn(List.of(t8, t9));
		when(sp.getAlbumTracks("AL5")).thenReturn(List.of(t10, t11, t12));

		when(sp.getPlaylist("P1")).thenReturn(p1);
		when(sp.getPlaylistTracks("P1")).thenReturn(List.of(track("T7", "A1", "A2")))
				.thenReturn(List.of(track("T12", "A2", "A3")));
	}

	private <T> List<T> items(Class<T> clazz, String... ids) {
		return Arrays.stream(ids).map(id -> {
			try {
				return model.get(clazz, id);
			} catch (SQLException e) {
				return null;
			}
		}).toList();
	}

	@Test
	public void test_pullArtist() throws Exception {
		// Load A1
		si.pullArtist("A1");
		assertNotNull(model.get(Artist.class, "A1"));
		assertNotNull(model.get(Artist.class, "A2"));
		assertNull(model.get(Artist.class, "A3"));
		assertNotNull(model.get(Album.class, "AL1"));
		assertNull(model.get(Album.class, "AL2"));
		assertNotNull(model.get(Album.class, "AL3"));
		assertNull(model.get(Album.class, "AL4"));
		assertNull(model.get(Album.class, "AL5"));
		assertNotNull(model.get(Track.class, "T1"));
		assertNotNull(model.get(Track.class, "T2"));
		assertNull(model.get(Track.class, "T3"));
		assertNull(model.get(Track.class, "T4"));
		assertNotNull(model.get(Track.class, "T5"));
		assertNotNull(model.get(Track.class, "T6"));
		assertNotNull(model.get(Track.class, "T7"));
		assertNull(model.get(Track.class, "T8"));
		assertNull(model.get(Track.class, "T9"));
		assertNull(model.get(Track.class, "T10"));
		assertNull(model.get(Track.class, "T11"));
		assertNull(model.get(Track.class, "T12"));

		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A1")),
				items(Track.class, "T1", "T2", "T5", "T7"));
		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A2")), items(Track.class, "T6", "T7"));

		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A1")), items(Album.class, "AL1", "AL3"));
		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A2")), items(Album.class, "AL3"));

		// Load A3
		si.pullArtist("A3");

		assertNotNull(model.get(Artist.class, "A1"));
		assertNotNull(model.get(Artist.class, "A2"));
		assertNotNull(model.get(Artist.class, "A3"));
		assertNotNull(model.get(Album.class, "AL1"));
		assertNull(model.get(Album.class, "AL2"));
		assertNotNull(model.get(Album.class, "AL3"));
		assertNotNull(model.get(Album.class, "AL4"));
		assertNotNull(model.get(Album.class, "AL5"));
		assertNotNull(model.get(Track.class, "T1"));
		assertNotNull(model.get(Track.class, "T2"));
		assertNull(model.get(Track.class, "T3"));
		assertNull(model.get(Track.class, "T4"));
		assertNotNull(model.get(Track.class, "T5"));
		assertNotNull(model.get(Track.class, "T6"));
		assertNotNull(model.get(Track.class, "T7"));
		assertNotNull(model.get(Track.class, "T8"));
		assertNotNull(model.get(Track.class, "T9"));
		assertNotNull(model.get(Track.class, "T10"));
		assertNotNull(model.get(Track.class, "T11"));
		assertNotNull(model.get(Track.class, "T12"));

		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A1")),
				items(Track.class, "T1", "T2", "T5", "T7"));
		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A2")),
				items(Track.class, "T6", "T7", "T10", "T12"));

		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A3")),
				items(Track.class, "T8", "T9", "T11", "T12"));

		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A1")), items(Album.class, "AL1", "AL3"));
		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A2")), items(Album.class, "AL3", "AL5"));
		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A3")), items(Album.class, "AL4", "AL5"));

		// Load A2
		si.pullArtist("A2");

		assertNotNull(model.get(Artist.class, "A1"));
		assertNotNull(model.get(Artist.class, "A2"));
		assertNotNull(model.get(Artist.class, "A3"));
		assertNotNull(model.get(Album.class, "AL1"));
		assertNotNull(model.get(Album.class, "AL2"));
		assertNotNull(model.get(Album.class, "AL3"));
		assertNotNull(model.get(Album.class, "AL4"));
		assertNotNull(model.get(Album.class, "AL5"));
		assertNotNull(model.get(Track.class, "T1"));
		assertNotNull(model.get(Track.class, "T2"));
		assertNotNull(model.get(Track.class, "T3"));
		assertNotNull(model.get(Track.class, "T4"));
		assertNotNull(model.get(Track.class, "T5"));
		assertNotNull(model.get(Track.class, "T6"));
		assertNotNull(model.get(Track.class, "T7"));
		assertNotNull(model.get(Track.class, "T8"));
		assertNotNull(model.get(Track.class, "T9"));
		assertNotNull(model.get(Track.class, "T10"));
		assertNotNull(model.get(Track.class, "T11"));
		assertNotNull(model.get(Track.class, "T12"));

		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A1")),
				items(Track.class, "T1", "T2", "T5", "T7"));
		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A2")),
				items(Track.class, "T6", "T7", "T10", "T12", "T3", "T4"));
		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A3")),
				items(Track.class, "T8", "T9", "T11", "T12"));

		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A1")), items(Album.class, "AL1", "AL3"));
		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A2")), items(Album.class, "AL3", "AL5", "AL2"));
		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A3")), items(Album.class, "AL4", "AL5"));

	}

	@Test
	public void test_pullPlaylist() throws Exception {
		si.pullPlaylist("P1");

		assertNotNull(model.get(Artist.class, "A1"));
		assertNotNull(model.get(Artist.class, "A2"));
		assertNull(model.get(Artist.class, "A3"));
		assertNull(model.get(Album.class, "AL1"));
		assertNull(model.get(Album.class, "AL2"));
		assertNull(model.get(Album.class, "AL3"));
		assertNull(model.get(Album.class, "AL4"));
		assertNull(model.get(Album.class, "AL5"));
		assertNull(model.get(Track.class, "T1"));
		assertNull(model.get(Track.class, "T2"));
		assertNull(model.get(Track.class, "T3"));
		assertNull(model.get(Track.class, "T4"));
		assertNull(model.get(Track.class, "T5"));
		assertNull(model.get(Track.class, "T6"));
		assertNotNull(model.get(Track.class, "T7"));
		assertNull(model.get(Track.class, "T8"));
		assertNull(model.get(Track.class, "T9"));
		assertNull(model.get(Track.class, "T10"));
		assertNull(model.get(Track.class, "T11"));
		assertNull(model.get(Track.class, "T12"));

		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A1")), items(Track.class, "T7"));
		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A2")), items(Track.class, "T7"));
		assertEquals(model.get(Artist.class, "A3"), null);

		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A1")), List.of());
		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A2")), List.of());

		assertEquals(model.getTracksForPlaylist(model.get(Playlist.class, "P1")), items(Track.class, "T7"));

		// Updated Playlist
		si.pullPlaylist("P1");

		assertNotNull(model.get(Artist.class, "A1"));
		assertNotNull(model.get(Artist.class, "A2"));
		assertNotNull(model.get(Artist.class, "A3"));
		assertNull(model.get(Album.class, "AL1"));
		assertNull(model.get(Album.class, "AL2"));
		assertNull(model.get(Album.class, "AL3"));
		assertNull(model.get(Album.class, "AL4"));
		assertNull(model.get(Album.class, "AL5"));
		assertNull(model.get(Track.class, "T1"));
		assertNull(model.get(Track.class, "T2"));
		assertNull(model.get(Track.class, "T3"));
		assertNull(model.get(Track.class, "T4"));
		assertNull(model.get(Track.class, "T5"));
		assertNull(model.get(Track.class, "T6"));
		assertNotNull(model.get(Track.class, "T7"));
		assertNull(model.get(Track.class, "T8"));
		assertNull(model.get(Track.class, "T9"));
		assertNull(model.get(Track.class, "T10"));
		assertNull(model.get(Track.class, "T11"));
		assertNotNull(model.get(Track.class, "T12"));

		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A1")), items(Track.class, "T7"));
		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A2")), items(Track.class, "T7", "T12"));
		assertEquals(model.getTracksForArtist(model.get(Artist.class, "A3")), items(Track.class, "T12"));

		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A1")), List.of());
		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A2")), List.of());
		assertEquals(model.getAlbumsForArtist(model.get(Artist.class, "A3")), List.of());

		assertEquals(model.getTracksForPlaylist(model.get(Playlist.class, "P1")), items(Track.class, "T12"));

	}
}
