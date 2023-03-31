package com.mdelattre.music_network;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Security;
import com.mdelattre.music_network.controller.SpotifyService;
import com.mdelattre.music_network.model.ArtistAlbum;
import com.mdelattre.music_network.model.Model;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

/**
 * Unit test for simple App.
 */
public class ControllerTest {
	static MadeLogger logger = MadeUtils.getLogger();
	final String ID_AKUGI = "0fnsmXaEtgLxvE8j1Q5R5N";
	final String ID_YAMATO = "5MjfN3Alk04OeXBoIM2zk6";
	final String ID_KOTETSU = "3HTQwkzODrrWN29Ocy66e2";
	final String ID_COLLAB_ALBUM = "6I3nkypiRiWGhmkb6YWHW5";
	final String ID_ALBUM_MANY_ARTISTS = "2BTvsp97py2Vr8EgNV9CP6";

	SpotifyService sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
			Security.ACCESS_TOKEN);

	/**
	 * to test - updating artist e.g. new album - adding artist with multiple pages
	 * album - ) - adding an artist after an artist sharing the album has been added
	 * prior
	 */

	@Test
	public void test_createAndLoadArtist() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);
			// Adding artist OK
			assertTrue(c.createArtist(ID_YAMATO));
			assertNotNull(m.getArtist(ID_YAMATO));
			// Adding duplicate artist NOK
			assertFalse(c.createArtist(ID_YAMATO));

		} catch (ClassNotFoundException | SQLException e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_createAndLoadAlbums() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			// Getting albums without collab OK
			c.createArtist(ID_YAMATO);
			c.loadAlbums(m.getArtist(ID_YAMATO));
			assertEquals(7, m.getAlbums().size());
			assertEquals(1, m.getArtists().size());

			// Reload album OK
			c.loadAlbums(m.getArtist(ID_YAMATO));
			assertEquals(7, m.getAlbums().size());
			assertEquals(1, m.getArtists().size());

			// Getting albums with collab OK
			m.drop();
			c.createArtist(ID_AKUGI);
			c.loadAlbums(m.getArtist(ID_AKUGI));
			assertEquals(5, m.getAlbums().size());
			assertEquals(2, m.getArtists().size());
			assertEquals(6, m.getArtistAlbumss().size());
			List<ArtistAlbum> mappings = m.getDao(ArtistAlbum.class).queryForEq("album_id", ID_COLLAB_ALBUM);
			assertEquals(2, mappings.size());
			assertTrue(mappings.contains(new ArtistAlbum(m.getArtist(ID_AKUGI), m.getAlbum(ID_COLLAB_ALBUM))));
			assertTrue(mappings.contains(new ArtistAlbum(m.getArtist(ID_KOTETSU), m.getAlbum(ID_COLLAB_ALBUM))));

			// Delete album to simulate new album
			m.getAlbumDao().deleteById(ID_COLLAB_ALBUM);
			c.refreshArtist(m.getArtist(ID_AKUGI));
			assertEquals(5, m.getAlbums().size());
			assertEquals(2, m.getArtists().size());
			assertEquals(6, m.getArtistAlbumss().size());

		} catch (ClassNotFoundException | SQLException e) {
			logger.exception(e);
			assert (false);
		}
	}

	@Test
	public void test_loadTracks() {
		try {
			Model m = new Model("test_mn", true);
			Controller c = new Controller(m).setSp(sp);

			c.createArtist(ID_AKUGI);
			c.loadAlbums(m.getArtist(ID_AKUGI));

			// load OK
			c.loadTracks(m.getAlbum(ID_ALBUM_MANY_ARTISTS));
			assertEquals(10, m.getTracks().size());
			assertEquals(11, m.getArtists().size());
			assertEquals(16, m.getArtistAlbumss().size());

			// reload OK
			c.loadTracks(m.getAlbum(ID_ALBUM_MANY_ARTISTS));
			assertEquals(10, m.getTracks().size());
			assertEquals(11, m.getArtists().size());
			assertEquals(16, m.getArtistAlbumss().size());
		} catch (ClassNotFoundException | SQLException e) {
			logger.exception(e);
			assert (false);
		}
	}
}
