package com.mdelattre.music_network.controller;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.ModelException;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class ModelTest implements PropertyChangeListener {

	static MadeLogger logger = MadeUtils.getLogger();
	private static Model model;
	private PropertyChangeEvent evt = null;

	@BeforeAll
	public static void onlyOnce() throws Exception {
		model = new Model("jdbc:sqlite::memory:", true);
		assertEquals(8, model.getDaos().size());
	}

	@BeforeEach
	public void each() throws SQLException {
		Pcs.pcs().addPropertyChangeListener(this);
		model.clear();
	}

	private Artist artist(int idx) {
		return new Artist("id" + idx, "name" + idx, "uri" + idx);
	}

	@Test
	public void test_artist() throws Exception {
		var a1 = artist(1);
		var a2 = artist(2);

		// Can add & fire event
		Artist m1 = model.addArtist(a1);
		assertEquals(a1, m1);
		assertEquals(evt.getPropertyName(), Event.ArtistsAdded);
		assertEquals(evt.getNewValue(), Arrays.asList(m1));

		// Can add another & fire event
		Artist m2 = model.addArtist(a2);
		assertEquals(a2, m2);
		assertEquals(evt.getPropertyName(), Event.ArtistsAdded);
		assertEquals(evt.getNewValue(), Arrays.asList(m2));

		// Can retrieve
		Artist m = model.getArtist("id1");
		assertEquals(a1, m);

		// Can retrieve all
		List<Artist> ms = model.getArtists();
		assertEquals(Arrays.asList(a1, a2), ms);

		// Get nonexisting
		m = model.getArtist("na");
		assertNull(m);
		
		// Can remove & fire event
		model.removeArtist(a1.getId());
		assertNull(model.getArtist(a1.getId()));
		assertEquals(evt.getPropertyName(), Event.ArtistsDeleted);
		assertEquals(evt.getNewValue(), Arrays.asList(a1.getId()));
		
		// Can patch & fire event
		a2.setName("test");
		model.patchArtist(a2);
		assertEquals(evt.getPropertyName(), Event.ArtistsPatched);
		assertEquals(evt.getNewValue(), Arrays.asList(m2));
		assertEquals("test", model.getArtist(a2.getId()).getName());
		
		// Can add existing
		assertEquals(a2, model.addArtist(a2));

	}

	private Album album(int idx) {
		return new Album("id" + idx, "name" + idx, "uri" + idx);
	}

	@Test
	public void test_album() throws Exception {
		var a1 = album(1);
		var a2 = album(2);

		// Can add & fire event
		Album m1 = model.addAlbum(a1);
		assertEquals(a1, m1);
		assertEquals(evt.getPropertyName(), Event.AlbumsAdded);
		assertEquals(evt.getNewValue(), Arrays.asList(m1));

		// Can add another & fire event
		Album m2 = model.addAlbum(a2);
		assertEquals(a2, m2);
		assertEquals(evt.getPropertyName(), Event.AlbumsAdded);
		assertEquals(evt.getNewValue(), Arrays.asList(m2));

		// Can retrieve
		Album m = model.getAlbum("id1");
		assertEquals(a1, m);

		// Can retrieve all
		List<Album> ms = model.getAlbums();
		assertEquals(Arrays.asList(a1, a2), ms);

		// Get nonexisting
		m = model.getAlbum("na");
		assertNull(m);
		
		// Can remove & fire event
		model.removeAlbum(a1.getId());
		assertNull(model.getAlbum(a1.getId()));
		assertEquals(evt.getPropertyName(), Event.AlbumsDeleted);
		assertEquals(evt.getNewValue(), Arrays.asList(a1.getId()));
		
		// Can patch & fire event
		a2.setName("test");
		model.patchAlbum(a2);
		assertEquals(evt.getPropertyName(), Event.AlbumsPatched);
		assertEquals(evt.getNewValue(), Arrays.asList(m2));
		assertEquals("test", model.getAlbum(a2.getId()).getName());
		
		// Can add existing
		assertEquals(a2, model.addAlbum(a2));

	}

	private Track track(int idx) {
		return new Track("id" + idx, "name" + idx, "uri" + idx);
	}

	@Test
	public void test_track() throws Exception {
		var a1 = track(1);
		var a2 = track(2);

		// Can add & fire event
		Track m1 = model.addTrack(a1);
		assertEquals(a1, m1);
		assertEquals(evt.getPropertyName(), Event.TracksAdded);
		assertEquals(evt.getNewValue(), Arrays.asList(m1));

		// Can add another & fire event
		Track m2 = model.addTrack(a2);
		assertEquals(a2, m2);
		assertEquals(evt.getPropertyName(), Event.TracksAdded);
		assertEquals(evt.getNewValue(), Arrays.asList(m2));

		// Can retrieve
		Track m = model.getTrack("id1");
		assertEquals(a1, m);

		// Can retrieve all
		List<Track> ms = model.getTracks();
		assertEquals(Arrays.asList(a1, a2), ms);

		// Get nonexisting
		m = model.getTrack("na");
		assertNull(m);
		
		// Can remove & fire event
		model.removeTrack(a1.getId());
		assertNull(model.getTrack(a1.getId()));
		assertEquals(evt.getPropertyName(), Event.TracksDeleted);
		assertEquals(evt.getNewValue(), Arrays.asList(a1.getId()));
		
		// Can patch & fire event
		a2.setName("test");
		model.patchTrack(a2);
		assertEquals(evt.getPropertyName(), Event.TracksPatched);
		assertEquals(evt.getNewValue(), Arrays.asList(m2));
		assertEquals("test", model.getTrack(a2.getId()).getName());

		// Can add existing
		assertEquals(a2, model.addTrack(a2));


	}

	private Playlist playlist(int idx) {
		return new Playlist("id" + idx, "name" + idx, "uri" + idx);
	}

	@Test
	public void test_playlist() throws Exception {
		var a1 = playlist(1);
		var a2 = playlist(2);

		// Can add & fire event
		Playlist m1 = model.addPlaylist(a1);
		assertEquals(a1, m1);
		assertEquals(evt.getPropertyName(), Event.PlaylistsAdded);
		assertEquals(evt.getNewValue(), Arrays.asList(m1));

		// Can add another & fire event
		Playlist m2 = model.addPlaylist(a2);
		assertEquals(a2, m2);
		assertEquals(evt.getPropertyName(), Event.PlaylistsAdded);
		assertEquals(evt.getNewValue(), Arrays.asList(m2));

		// Can retrieve
		Playlist m = model.getPlaylist("id1");
		assertEquals(a1, m);

		// Can retrieve all
		List<Playlist> ms = model.getPlaylists();
		assertEquals(Arrays.asList(a1, a2), ms);

		// Get nonexisting
		m = model.getPlaylist("na");
		assertNull(m);
		
		// Can remove & fire event
		model.removePlaylist(a1.getId());
		assertNull(model.getPlaylist(a1.getId()));
		assertEquals(evt.getPropertyName(), Event.PlaylistsDeleted);
		assertEquals(evt.getNewValue(), Arrays.asList(a1.getId()));
		
		// Can patch & fire event
		a2.setName("test");
		model.patchPlaylist(a2);
		assertEquals(evt.getPropertyName(), Event.PlaylistsPatched);
		assertEquals(evt.getNewValue(), Arrays.asList(m2));
		assertEquals("test", model.getPlaylist(a2.getId()).getName());

		// Can add existing
		assertEquals(a2, model.addPlaylist(a2));

	}


	@Test
	public void test_artist_tracks() throws Exception {
		var a1 = artist(1);
		var a2 = artist(2);
		var t1 = track(1);
		var t2 = track(2);
		var t3 = track(3);
		var t4 = track(4);
		var t5 = track(5);
		model.addArtist(a1);
		model.addArtist(a2);
		model.addTrack(t1);
		model.addTrack(t2);
		model.addTrack(t3);
		model.addTrack(t4);
		model.addTrack(t5);
		
		// Can list tracks to an artist
		model.linkArtistTrack(a1, t1);
		model.linkArtistTrack(a1, t2);
		model.linkArtistTrack(a2, t3);
		model.linkArtistTrack(a2, t4);
		assertEquals(Arrays.asList(t1,t2), model.getTracksForArtist(a1));
		assertEquals(Arrays.asList(t3,t4), model.getTracksForArtist(a2));

		// Can list tracks to multiple artist
		model.linkArtistTrack(a1, t5);
		model.linkArtistTrack(a2, t5);
		assertEquals(model.getTracksForArtist(a1), Arrays.asList(t1,t2,t5));
		assertEquals(model.getTracksForArtist(a2), Arrays.asList(t3,t4,t5));
		assertEquals(model.getArtistsForTrack(t5), Arrays.asList(a1,a2));
		
		// Cannot link to non existing
		model.clear();
		model.addArtist(a1);
		model.addTrack(t1);
		assertThrows(ModelException.class, ()->{model.linkArtistTrack(a1,t2);});
		assertThrows(ModelException.class, ()->{model.linkArtistTrack(a2,t1);});
		
		// Can duplicate existing link
		a1.setTrackCount(0);
		var link = model.linkArtistTrack(a1, t1);
		assertEquals(1, model.getArtist(a1.getId()).getTracksCount());
		assertEquals(link, model.linkArtistTrack(a1, t1));
		assertEquals(1, model.getArtist(a1.getId()).getTracksCount());
	}


	@Test
	public void test_artist_albums() throws Exception {
		var a1 = artist(1);
		var a2 = artist(2);
		var t1 = album(1);
		var t2 = album(2);
		var t3 = album(3);
		var t4 = album(4);
		var t5 = album(5);
		
		model.addArtist(a1);
		model.addArtist(a2);
		model.addAlbum(t1);
		model.addAlbum(t2);
		model.addAlbum(t3);
		model.addAlbum(t4);
		model.addAlbum(t5);
		
		// Can list albums to an artist
		model.linkArtistAlbum(a1, t1);
		model.linkArtistAlbum(a1, t2);
		model.linkArtistAlbum(a2, t3);
		model.linkArtistAlbum(a2, t4);
		assertEquals(model.getAlbumsForArtist(a1), Arrays.asList(t1,t2));
		assertEquals(model.getAlbumsForArtist(a2), Arrays.asList(t3,t4));

		// Can list albums to multiple artist
		model.linkArtistAlbum(a1, t5);
		model.linkArtistAlbum(a2, t5);
		assertEquals(model.getAlbumsForArtist(a1), Arrays.asList(t1,t2,t5));
		assertEquals(model.getAlbumsForArtist(a2), Arrays.asList(t3,t4,t5));
		assertEquals(model.getArtistsForAlbum(t5), Arrays.asList(a1,a2));
		
		// Cannot link to non existing
		model.clear();
		model.addArtist(a1);
		model.addAlbum(t1);
		assertThrows(ModelException.class, ()->{model.linkArtistAlbum(a1,t2);});
		assertThrows(ModelException.class, ()->{model.linkArtistAlbum(a2,t1);});
		
		// Can duplicate existing link
		var link = model.linkArtistAlbum(a1, t1);
		assertEquals(link, model.linkArtistAlbum(a1, t1));
		
	}

	@Test
	public void test_playlist_tracks() throws Exception {
		var a1 = playlist(1);
		var a2 = playlist(2);
		var t1 = track(1);
		var t2 = track(2);
		var t3 = track(3);
		var t4 = track(4);
		var t5 = track(5);
		model.addPlaylist(a1);
		model.addPlaylist(a2);
		model.addTrack(t1);
		model.addTrack(t2);
		model.addTrack(t3);
		model.addTrack(t4);
		model.addTrack(t5);
		
		// Can list tracks to a playlist
		model.linkPlaylistTrack(a1, t1);
		model.linkPlaylistTrack(a1, t2);
		model.linkPlaylistTrack(a2, t3);
		model.linkPlaylistTrack(a2, t4);
		assertEquals(model.getTracksForPlaylist(a1), Arrays.asList(t1,t2));
		assertEquals(model.getTracksForPlaylist(a2), Arrays.asList(t3,t4));

		// Can list tracks to multiple playlist
		model.linkPlaylistTrack(a1, t5);
		model.linkPlaylistTrack(a2, t5);
		assertEquals(model.getTracksForPlaylist(a1), Arrays.asList(t1,t2,t5));
		assertEquals(model.getTracksForPlaylist(a2), Arrays.asList(t3,t4,t5));
		
		// Cannot link to non existing
		model.clear();
		model.addPlaylist(a1);
		model.addTrack(t1);
		assertThrows(ModelException.class, ()->{model.linkPlaylistTrack(a1,t2);});
		assertThrows(ModelException.class, ()->{model.linkPlaylistTrack(a2,t1);});

		// Can duplicate existing link
		a1.setTrackCount(0);
		var link = model.linkPlaylistTrack(a1, t1);
		assertEquals(1, model.getPlaylist(a1.getId()).getTracksCount());
		assertEquals(link, model.linkPlaylistTrack(a1, t1));
		assertEquals(1, model.getPlaylist(a1.getId()).getTracksCount());
		
	}
	

	@Test
	public void test_artist_artists() throws Exception {
		var a1 = artist(1);
		var a2 = artist(2);
		var t1 = artist(3);
		var t2 = artist(4);
		var t3 = artist(5);
		var t4 = artist(6);
		var t5 = artist(7);
		model.addArtist(a1);
		model.addArtist(a2);
		model.addArtist(t1);
		model.addArtist(t2);
		model.addArtist(t3);
		model.addArtist(t4);
		model.addArtist(t5);
		
		// Can list artists to an artist
		model.linkArtistArtist(a1, t1);
		model.linkArtistArtist(a1, t2);
		model.linkArtistArtist(a2, t3);
		model.linkArtistArtist(a2, t4);
		assertEquals(model.getSimilarOut(a1), Arrays.asList(t1,t2));
		assertEquals(model.getSimilarOut(a2), Arrays.asList(t3,t4));
		assertEquals(model.getSimilarIn(t1), Arrays.asList(a1));
		assertEquals(model.getSimilarIn(t2), Arrays.asList(a1));
		assertEquals(model.getSimilarIn(t3), Arrays.asList(a2));
		assertEquals(model.getSimilarIn(t4), Arrays.asList(a2));

		// Can list artists in both ways
		model.clear();
		model.addArtist(a1);
		model.addArtist(a2);
		model.linkArtistArtist(a1, a2);
		model.linkArtistArtist(a2, a1);
		assertEquals(model.getSimilarOut(a1), Arrays.asList(a2));
		assertEquals(model.getSimilarOut(a2), Arrays.asList(a1));
		assertEquals(model.getSimilarIn(a1), Arrays.asList(a2));
		assertEquals(model.getSimilarIn(a2), Arrays.asList(a1));
		
		// Cannot list non-existing
		model.clear();
		model.addArtist(a1);
		assertThrows(ModelException.class, ()->{model.linkArtistArtist(a1, a2);});
		assertThrows(ModelException.class, ()->{model.linkArtistArtist(a2, a1);});

		// Can duplicate existing link
		model.clear();
		model.addArtist(a1);
		model.addArtist(a2);
		var link = model.linkArtistArtist(a1, a2);
		assertEquals(link, model.linkArtistArtist(a1, a2));

		// Can get empty results
		model.clear();
		model.addArtist(a1);
		assertEquals(model.getSimilarOut(a1), Arrays.asList());
		assertEquals(model.getSimilarIn(a1), Arrays.asList());
	}



	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		this.evt = evt;
	}
}
