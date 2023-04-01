package com.mdelattre.music_network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.Test;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Security;
import com.mdelattre.music_network.controller.SpotifyService;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

/**
 * Unit test for simple App.
 */
public class ControllerTest {
	static MadeLogger logger = MadeUtils.getLogger();
	final String ID_AKUGI = "0fnsmXaEtgLxvE8j1Q5R5N";
	final String ID_SITUASION = "3DZHdWJBEltyQSd8krWwze";
	final String ID_FINGERRUNS = "6zRQFFhjTlS6lVM8pGT2uC";
	final String ID_YAMATO = "5MjfN3Alk04OeXBoIM2zk6";
	final String ID_KOTETSU = "3HTQwkzODrrWN29Ocy66e2";
	final String ID_COLLAB_ALBUM = "6I3nkypiRiWGhmkb6YWHW5";
	final String ID_TRACK_1 = "38Apl80ZQXAC6h7KEbiAfL"; // THIEW, 1 artist
	final String ID_TRACK_2 = "4CIso7kDVkOdYe9amDcjtZ"; // Tondo, 2 artists
	final String ID_ALBUM = "0dU7IVb7rWEtuAGk0vRFAw"; // amputasion
	final String NAME_ALBUM = "amputasion";
	final String ID_PLAYLIST = "37SfGS8tKEprnm06U5vIAb";
	final String NAME_PLAYLIST = "amputasion";

	SpotifyService sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
			Security.ACCESS_TOKEN);

	private se.michaelthelin.spotify.model_objects.specification.Artist mA(String s) {
		return new se.michaelthelin.spotify.model_objects.specification.Artist.Builder().setId(s).setName(s).build();
	}

	private ArtistSimplified mAS(String s) {
		return new ArtistSimplified.Builder().setId(s).setName(s).build();
	}

	private se.michaelthelin.spotify.model_objects.specification.Playlist mP(String s) {
		return new se.michaelthelin.spotify.model_objects.specification.Playlist.Builder().setId(s).setName(s).build();
	}

	private se.michaelthelin.spotify.model_objects.specification.Album mAl(String s) {
		return new se.michaelthelin.spotify.model_objects.specification.Album.Builder().setId(s).setName(s).build();
	}

	private AlbumSimplified mAls(String s) {
		return new AlbumSimplified.Builder().setId(s).setName(s).build();
	}

	private TrackSimplified mTS(String s) {
		return new TrackSimplified.Builder().setId(s).setName(s).build();
	}

	private TrackSimplified mTS(String s, ArtistSimplified... mAS) {
		return new TrackSimplified.Builder().setId(s).setName(s).setArtists(mAS).build();
	}

	@Test
	public void test_createArtist() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			assertNull(c.createArtist("banana"));
			// ID
			m.drop();
			assertEquals(new Artist(ID_AKUGI, "akugi"), c.createArtist(ID_AKUGI));
			assertTrue(m.getArtist(ID_AKUGI).isShallow());
			assertEquals(new Artist(ID_AKUGI, "akugi"), c.createArtist(ID_AKUGI));
			// mAS
			m.drop();
			assertEquals(new Artist(ID_AKUGI, "akugi"), c.createArtist(mAS(ID_AKUGI)));
			assertTrue(m.getArtist(ID_AKUGI).isShallow());
			assertEquals(new Artist(ID_AKUGI, "akugi"), c.createArtist(mAS(ID_AKUGI)));
			// mA
			m.drop();
			assertEquals(new Artist(ID_AKUGI, "akugi"), c.createArtist(mA(ID_AKUGI)));
			assertTrue(m.getArtist(ID_AKUGI).isShallow());
			assertEquals(new Artist(ID_AKUGI, "akugi"), c.createArtist(mA(ID_AKUGI)));

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_createAlbum() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			assertNull(c.createAlbum("banana"));
			// ID
			m.drop();
			assertEquals(new Album(ID_ALBUM, NAME_ALBUM), c.createAlbum(ID_ALBUM));
			assertTrue(m.getAlbum(ID_ALBUM).isShallow());
			assertEquals(new Album(ID_ALBUM, NAME_ALBUM), c.createAlbum(ID_ALBUM));
			// mAS
			m.drop();
			assertEquals(new Album("myAlbum", "myAlbum"), c.createAlbum(mAls("myAlbum")));
			assertTrue(m.getAlbum("myAlbum").isShallow());
			assertEquals(new Album("myAlbum", "myAlbum"), c.createAlbum(mAls("myAlbum")));
			// mA
			m.drop();
			assertEquals(new Album("myAlbum", "myAlbum"), c.createAlbum(mAl("myAlbum")));
			assertTrue(m.getAlbum("myAlbum").isShallow());
			assertEquals(new Album("myAlbum", "myAlbum"), c.createAlbum(mAl("myAlbum")));

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_CreateTrack() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			assertNull(c.createTrack(new TrackSimplified.Builder().build()));

			TrackSimplified trackSimplified = new TrackSimplified.Builder().setId(ID_TRACK_1).setName("Surges").build();
			assertEquals(new Track(ID_TRACK_1, "Surges"), c.createTrack(trackSimplified));
			assertTrue(m.getTrack(ID_TRACK_1).isShallow());
			assertEquals(new Track(ID_TRACK_1, "Surges"), c.createTrack(trackSimplified));

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_CreatePlaylist() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			assertNull(c.createPlaylist(
					new se.michaelthelin.spotify.model_objects.specification.Playlist.Builder().build()));

			assertEquals(new Playlist(ID_PLAYLIST, NAME_PLAYLIST), c.createPlaylist(ID_PLAYLIST));

			var playlist = new se.michaelthelin.spotify.model_objects.specification.Playlist.Builder()
					.setId(ID_PLAYLIST).setName(NAME_PLAYLIST).build();
			assertEquals(new Playlist(ID_PLAYLIST, NAME_PLAYLIST), c.createPlaylist(playlist));
			assertTrue(m.getPlaylist(ID_PLAYLIST).isShallow());
			assertEquals(new Playlist(ID_PLAYLIST, NAME_PLAYLIST), c.createPlaylist(playlist));

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_loadTrack() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			assertDoesNotThrow(() -> c.createTrack(mTS("")));
			m.drop();

			// Load from TrackSimplified
			TrackSimplified trackSimplified = sp.getAlbumTracks(ID_ALBUM).get(0);
			c.loadTrack(trackSimplified);
			assertEquals(1, m.getArtists().size());
			assertEquals(1, m.getArtistTrackss().size());
			assertEquals(0, m.getAlbums().size());
			assertTrue(m.getTrack(trackSimplified.getId()).isShallow());

			// Refresh via actual Track
			c.loadTrack(sp.getTrack(trackSimplified.getId()));
			assertEquals(1, m.getArtists().size());
			assertEquals(1, m.getArtistTrackss().size());
			assertEquals(1, m.getAlbums().size());
			assertEquals(1, m.getAlbums().get(0).getTracks().size()); // Album should have 1 track
			assertFalse(m.getTrack(trackSimplified.getId()).isShallow());

			// Direct load from Track
			m.drop();
			c.loadTrack(sp.getTrack(ID_TRACK_2));
			assertEquals(2, m.getArtists().size());
			assertEquals(2, m.getArtistTrackss().size());
			assertEquals(1, m.getAlbums().size());
			assertEquals(1, m.getAlbums().get(0).getTracks().size()); // Album should have 1 track
			assertFalse(m.getTrack(ID_TRACK_2).isShallow());

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_loadAlbum() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);
			assertDoesNotThrow(() -> c.loadAlbum(mAls("")));
			m.drop();

			AlbumSimplified als = sp.getSimplifiedAlbums(ID_SITUASION).stream()
					.filter(a -> a.getName().equals("amputasion")).toList().get(0);
			// Album with 1 artist and 6 tracks
			c.loadAlbum(als);
			assertEquals(1, m.getArtists().size());
			assertEquals(1, m.getAlbums().size());
			assertEquals(6, m.getTracks().size());
			assertEquals(m.getAlbum(ID_ALBUM), m.getTracks().get(0).getAlbum()); // check mapping to album
			assertEquals(6, m.getArtistTrackss().size());
			assertFalse(m.getAlbum(als.getId()).isShallow());

			// Album with 11 artists and 10 tracks
			m.drop();
			als = sp.getSimplifiedAlbums(ID_AKUGI).stream().filter(a -> a.getId().equals("2BTvsp97py2Vr8EgNV9CP6"))
					.toList().get(0);
			c.loadAlbum(als);
			assertEquals(10, m.getTracks().size());
			assertEquals(11, m.getArtists().size());
			assertEquals(11, m.getArtistAlbumss().size());
			assertEquals(21, m.getArtistTrackss().size());
			assertFalse(m.getAlbum(als.getId()).isShallow());

			// test uncredited artist in album
			m.drop();
			c.loadAlbum(sp.getSimplifiedAlbums("1LrLutXxJnTNYVekd2C5ag").get(7));
			assertEquals(1, m.getTracks().size());
			assertEquals(2, m.getArtists().size());
			assertEquals(2, m.getArtistAlbumss().size());
			assertEquals(2, m.getArtistTrackss().size());
			assertFalse(m.getAlbum("0cJu7i9DiEOCyyyaO74C3K").isShallow());

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_loadPlaylist() {
		try {

			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			se.michaelthelin.spotify.model_objects.specification.Playlist spPlaylist = sp.getPlaylist(ID_PLAYLIST);
			c.loadPlaylist(spPlaylist);
			assertEquals(1, m.getArtists().size());
			assertEquals(1, m.getPlaylists().size());
			assertEquals(6, m.getPlaylistTrackss().size());
			assertEquals(6, m.getArtistTrackss().size());

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_loadArtist() {
		try {

			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			Artist artist = c.createArtist(ID_FINGERRUNS);
			c.loadArtist(artist);
			assertEquals(1, m.getArtists().size());
			assertEquals(1, m.getAlbums().size());
			assertEquals(3, m.getTracks().size());
			assertEquals(1, m.getArtistAlbumss().size());
			assertEquals(3, m.getArtistTrackss().size());
			assertEquals(0, m.getPlaylists().size());
			assertEquals(0, m.getPlaylistTrackss().size());

			artist = c.createArtist(ID_AKUGI);
			c.loadArtist(artist);
			assertEquals(16, m.getArtists().size());
			assertEquals(6, m.getAlbums().size());
			assertEquals(24, m.getArtistAlbumss().size());
			assertEquals(41, m.getArtistTrackss().size());
			assertEquals(22, m.getTracks().size());
			assertEquals(0, m.getPlaylists().size());
			assertEquals(0, m.getPlaylistTrackss().size());
		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

}
