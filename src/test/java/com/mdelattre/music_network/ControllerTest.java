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
	final String ID_YAMATO = "5MjfN3Alk04OeXBoIM2zk6";
	final String ID_KOTETSU = "3HTQwkzODrrWN29Ocy66e2";
	final String ID_COLLAB_ALBUM = "6I3nkypiRiWGhmkb6YWHW5";
	final String ID_TRACK = "5XhxMq0dQNenKr6eDU79Ka";
	final String ID_ALBUM = "72RDPs84Uf87a92q7GzhmT"; // Surges
	final String NAME_ALBUM = "Surges"; // Surges

	SpotifyService sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
			Security.ACCESS_TOKEN);

	private se.michaelthelin.spotify.model_objects.specification.Artist mA(String s) {
		return new se.michaelthelin.spotify.model_objects.specification.Artist.Builder().setId(s).setName(s).build();
	}

	private ArtistSimplified mAS(String s) {
		return new ArtistSimplified.Builder().setId(s).setName(s).build();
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
	public void test_createTrack_FromTrackSimplified() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			assertNull(c.createTrack(new TrackSimplified.Builder().build()));

			TrackSimplified trackSimplified = new TrackSimplified.Builder().setId(ID_TRACK).setName("Surges").build();
			assertEquals(new Track(ID_TRACK, "Surges"), c.createTrack(trackSimplified));
			assertTrue(m.getTrack(ID_TRACK).isShallow());
			assertEquals(new Track(ID_TRACK, "Surges"), c.createTrack(trackSimplified));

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

			TrackSimplified trackSimplified = mTS("myTrack", mAS("myArtist"));
			c.loadTrack(trackSimplified);
			assertEquals(1, m.getArtists().size());
			assertEquals(1, m.getArtistTrackss().size());
			assertFalse(m.getTrack("myTrack").isShallow());
			// Verify loading duplicate has no effect
			c.loadTrack(trackSimplified);
			assertEquals(1, m.getArtists().size());
			assertEquals(1, m.getArtistTrackss().size());
			assertFalse(m.getTrack("myTrack").isShallow());

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

}
