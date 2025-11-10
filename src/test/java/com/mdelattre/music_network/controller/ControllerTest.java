package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Utils.artist;
import static com.mdelattre.music_network.controller.Utils.spalbum;
import static com.mdelattre.music_network.controller.Utils.spartist;
import static com.mdelattre.music_network.controller.Utils.spplaylist;
import static com.mdelattre.music_network.controller.Utils.spplaylisttrack;
import static com.mdelattre.music_network.controller.Utils.spsimpalbum;
import static com.mdelattre.music_network.controller.Utils.spsimpartist;
import static com.mdelattre.music_network.controller.Utils.spsimptrack;
import static com.mdelattre.music_network.controller.Utils.sptrack;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.ArtistTrack;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class ControllerTest {
	static MadeLogger logger = MadeUtils.getLogger();

	private static Model model;
	@SuppressWarnings("unused")
	private static Controller ctl;
	private static SpotifyService sp;

	@BeforeAll
	public static void onlyOnce() throws Exception {
		sp = Mockito.mock(SpotifyService.class);
		// assertEquals(sp.getAlbumTracks(ALBUM_0_TRACKS), new
		// ArrayList<TrackSimplified>());
	}

	@BeforeEach
	public void beforeEach() throws Exception {
		model = assertDoesNotThrow(() -> new Model("jdbc:sqlite::memory:", true));
		ctl = assertDoesNotThrow(() -> new Controller(model, sp));
	}

	@Test
	public void test_loadNewTrackOneArtist() throws Exception {
		var spa1 = spsimpartist(1);
		var spt1 = sptrack(1, spa1);

		ctl.loadTrack(spt1);

		var t1 = model.get(Track.class, spt1.getId());
		var a1 = model.get(Artist.class, spa1.getId());
		var at1 = model.getTracksForArtist(a1).get(0);

		// track data is correct
		assertEquals(spt1.getId(), t1.getId());
		assertEquals(spt1.getName(), t1.getName());
		assertEquals(spt1.getUri(), t1.getUri());
		assertEquals(List.of(spa1.getName()), t1.getArtistNames());

		// artist was created
		assertEquals(spa1.getId(), a1.getId());
		assertEquals(spa1.getName(), a1.getName());
		assertEquals(spa1.getUri(), a1.getUri());
		assertEquals(1, a1.getNewTracks());

		// artist was linked to the track
		assertEquals(at1, t1);
	}

	@Test
	public void test_loadNewTrackTwoArtists() throws Exception {
		var spa1 = spsimpartist(1);
		var spa2 = spsimpartist(2);
		var spt1 = sptrack(1, spa1, spa2);

		ctl.loadTrack(spt1);

		var t1 = model.get(Track.class, spt1.getId());
		var a1 = model.get(Artist.class, spa1.getId());
		var a2 = model.get(Artist.class, spa2.getId());
		var at1 = model.getTracksForArtist(a1).get(0);
		var at2 = model.getTracksForArtist(a1).get(0);

		// track data is correct
		assertEquals(spt1.getId(), t1.getId());
		assertEquals(spt1.getName(), t1.getName());
		assertEquals(spt1.getUri(), t1.getUri());
		assertEquals(List.of(spa1.getName(), spa2.getName()), t1.getArtistNames());

		// artist was created
		assertEquals(spa1.getId(), a1.getId());
		assertEquals(spa1.getName(), a1.getName());
		assertEquals(spa1.getUri(), a1.getUri());
		assertEquals(spa2.getId(), a2.getId());
		assertEquals(spa2.getName(), a2.getName());
		assertEquals(spa2.getUri(), a2.getUri());
		assertEquals(1, a1.getNewTracks());
		assertEquals(1, a2.getNewTracks());

		// artist was linked to the track
		assertEquals(at1, t1);
		assertEquals(at2, t1);
	}

	@Test
	public void test_loadExistingTrack() throws Exception {
		test_loadNewTrackTwoArtists();
		test_loadNewTrackTwoArtists();

		// Verify no duplicate model objects
		assertEquals(1, model.getDao(Track.class).countOf());
		assertEquals(2, model.getDao(Artist.class).countOf());
		assertEquals(2, model.getDao(ArtistTrack.class).countOf());
	}

	@Test
	public void test_loadSimpleAlbum() throws Exception {
		var spa1 = spsimpartist(1);
		var spal1 = spsimpalbum(1);
		var spt1 = spsimptrack(1, spa1);

		when(sp.getAlbum(spal1.getId())).thenReturn(spalbum(1, spt1));
		when(sp.getAlbumTracks(spal1.getId())).thenReturn(List.of(spt1));
		ctl.loadAlbum(spal1);

		var al1 = model.get(Album.class, spal1.getId());

		// album data is correct
		assertEquals(spal1.getId(), al1.getId());
		assertEquals(spal1.getName(), al1.getName());
		assertEquals(spal1.getUri(), al1.getUri());

		// album link to track
		var t1 = al1.getTracks().iterator().next();
		assertEquals(spsimptrack(1).getId(), t1.getId());

		// track link to album
		t1 = model.get(Track.class, spt1.getId());
		assertEquals(spal1.getId(), t1.getAlbum().getId());

		// artist link to album
		var albums = model.getAlbumsForArtist(artist(1));
		assertTrue(albums.contains(al1));

		// other data
		assertEquals(1, al1.getTracksCount());
		assertEquals(1, al1.getNewTracks());
		assertEquals(false, al1.isShallow());
	}

	@Test
	public void test_loadComplexAlbum() throws Exception {
		var spa1 = spsimpartist(1);
		var spa2 = spsimpartist(2);
		var spa3 = spsimpartist(3);
		var spa4 = spsimpartist(4);
		var spal1 = spsimpalbum(1);
		var spt1 = spsimptrack(1, spa1);
		var spt2 = spsimptrack(2, spa2);
		var spt3 = spsimptrack(3, spa3, spa4);

		when(sp.getAlbum(spal1.getId())).thenReturn(spalbum(1, spt1, spt2, spt3));
		when(sp.getAlbumTracks(spal1.getId())).thenReturn(List.of(spt1, spt2, spt3));
		ctl.loadAlbum(spal1);

		var al1 = model.get(Album.class, spal1.getId());

		// album data is correct
		assertEquals(spal1.getId(), al1.getId());
		assertEquals(spal1.getName(), al1.getName());
		assertEquals(spal1.getUri(), al1.getUri());

		// album link to track
		var list1 = al1.getTracks().toArray(new Track[] {});
		assertEquals(spsimptrack(1).getId(), list1[0].getId());
		assertEquals(spsimptrack(2).getId(), list1[1].getId());
		assertEquals(spsimptrack(3).getId(), list1[2].getId());

		// track link to album
		var t1 = model.get(Track.class, spt1.getId());
		var t2 = model.get(Track.class, spt1.getId());
		var t3 = model.get(Track.class, spt1.getId());
		assertEquals(spal1.getId(), t1.getAlbum().getId());
		assertEquals(spal1.getId(), t2.getAlbum().getId());
		assertEquals(spal1.getId(), t3.getAlbum().getId());

		// artist link to album
		assertTrue(model.getAlbumsForArtist(artist(1)).contains(al1));
		assertTrue(model.getAlbumsForArtist(artist(2)).contains(al1));
		assertTrue(model.getAlbumsForArtist(artist(3)).contains(al1));
		assertTrue(model.getAlbumsForArtist(artist(4)).contains(al1));

		// other data
		assertEquals(3, al1.getTracksCount());
		assertEquals(false, al1.isShallow());
		assertEquals(3, al1.getNewTracks());
	}

	@Test
	public void test_loadOneArtist() throws Exception {
		var spa1 = spsimpartist(1);
		var spal1 = spsimpalbum(1);
		var spt1 = spsimptrack(1, spa1);
		when(sp.getArtist(spa1.getId())).thenReturn(spartist(1));
		when(sp.getAlbum(spal1.getId())).thenReturn(spalbum(1, spt1));
		when(sp.getAlbumTracks(spal1.getId())).thenReturn(List.of(spt1));
		when(sp.getArtistAlbums(spa1.getId())).thenReturn(List.of(spal1));

		ctl.loadArtist(spa1.getId(), false);

		var a1 = model.get(Artist.class, spa1.getId());

		// artist data is correct
		assertEquals(spa1.getId(), a1.getId());
		assertEquals(spa1.getName(), a1.getName());
		assertEquals(spa1.getUri(), a1.getUri());

		// album was loaded
		var al1 = model.get(Album.class, spal1.getId());
		assertEquals(spal1.getId(), al1.getId());

		// other data
		assertEquals(1, a1.getTracksCount());
		assertEquals(false, al1.isShallow());
		assertEquals(1, a1.getNewTracks());

	}

	@Test
	public void test_updateOneArtist() throws Exception {
		var spa1 = spsimpartist(1);
		var spal1 = spsimpalbum(1);
		var spt1 = spsimptrack(1, spa1);
		when(sp.getArtist(spa1.getId())).thenReturn(spartist(1));
		when(sp.getAlbum(spal1.getId())).thenReturn(spalbum(1, spt1));
		when(sp.getAlbumTracks(spal1.getId())).thenReturn(List.of(spt1));
		when(sp.getArtistAlbums(spa1.getId())).thenReturn(List.of(spal1));

		ctl.loadArtist(spa1.getId(), false);

		// Add one album
		var spal2 = spsimpalbum(2);
		var spt2 = spsimptrack(2, spa1);
		when(sp.getAlbum(spal2.getId())).thenReturn(spalbum(2, spt2));
		when(sp.getAlbumTracks(spal2.getId())).thenReturn(List.of(spt2));
		when(sp.getArtistAlbums(spa1.getId())).thenReturn(List.of(spal1, spal2));

		ctl.loadArtist(spa1.getId(), false);
		var a1 = model.get(Artist.class, spa1.getId());

		// album was loaded
		var al2 = model.get(Album.class, spal2.getId());
		assertEquals(spal2.getId(), al2.getId());

		// other data
		assertEquals(2, a1.getTracksCount());
		assertEquals(false, al2.isShallow());
		assertEquals(2, a1.getNewTracks());
	}

	@Test
	public void test_loadSimplePlaylist() throws Exception {
		var spa1 = spsimpartist(1);
		var spal1 = spsimpalbum(1);
		var spt1 = sptrack(1, spa1);
		var spl1 = spplaylist(1, spt1);
		when(sp.getArtist(spa1.getId())).thenReturn(spartist(1));
		when(sp.getPlaylist(spl1.getId())).thenReturn(spplaylist(1));
		when(sp.getPlaylistTracks(spl1.getId())).thenReturn(List.of(spplaylisttrack(1, spa1)));

		ctl.loadPlaylist(spl1.getId());

		var pl1 = model.get(Playlist.class, spl1.getId());
		// Check playlist
		assertEquals(spl1.getId(), pl1.getId());
		assertEquals(spl1.getName(), pl1.getName());
		assertEquals(spl1.getTracks().getTotal(), pl1.getNewTracks());
		// assertEquals(spl1.getOwner().getDisplayName(), pl1.getOwner());
		assertEquals(spl1.getTracks().getTotal(), pl1.getTracksCount());

		// Playlist link to tracks
		assertEquals(List.of(model.get(Track.class, spt1.getId())), model.getTracksForPlaylist(pl1));
	}

	@Test
	public void test_loadPlaylistThenArtist() throws Exception {
		var spa1 = spsimpartist(1);
		var spal1 = spsimpalbum(1);
		var spt1 = sptrack(1, spa1);
		var spt2 = sptrack(2, spa1);
		var spl1 = spplaylist(1, spt1);
		when(sp.getArtist(spa1.getId())).thenReturn(spartist(1));
		when(sp.getPlaylist(spl1.getId())).thenReturn(spplaylist(1));
		when(sp.getPlaylistTracks(spl1.getId())).thenReturn(List.of(spplaylisttrack(1, spa1)));

		ctl.loadPlaylist(spl1.getId());

		var pl1 = model.get(Playlist.class, spl1.getId());
		// Check playlist
		assertEquals(spl1.getId(), pl1.getId());
		assertEquals(spl1.getName(), pl1.getName());
		assertEquals(spl1.getTracks().getTotal(), pl1.getNewTracks());
		// assertEquals(spl1.getOwner().getDisplayName(), pl1.getOwner());
		assertEquals(spl1.getTracks().getTotal(), pl1.getTracksCount());

		// Playlist link to tracks
		assertEquals(List.of(model.get(Track.class, spt1.getId())), model.getTracksForPlaylist(pl1));
	}

	@Test
	public void test_cleanPlaylist() throws Exception {

	}
}
