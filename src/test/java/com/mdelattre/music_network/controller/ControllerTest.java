package com.mdelattre.music_network.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.sql.SQLException;

import org.apache.hc.core5.http.ParseException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;

import madeutils.MadeException;
import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;

public class ControllerTest {
	static MadeLogger logger = MadeUtils.getLogger();
	private static SpotifyService sp;
	private static Model model;
	private static Controller ctl;

	@BeforeAll
	public static void onlyOnce() throws Exception {
		sp = mock(SpotifyService.class);
		model = new Model("test_mn", true);
		ctl = new Controller(model).setSp(sp);
	}

	private se.michaelthelin.spotify.model_objects.specification.Artist getSpArtist() {
		var builder = new se.michaelthelin.spotify.model_objects.specification.Artist.Builder();
		builder.setName("a_name").setId("a_id").setUri("a_uri");
		return builder.build();
	}

	private ArtistSimplified getSpArtistSimplified() {
		var builder = new se.michaelthelin.spotify.model_objects.specification.ArtistSimplified.Builder();
		builder.setName("a_name").setId("a_id").setUri("a_uri");
		return builder.build();
	}

	private Artist getModelArtist() {
		return new Artist("a_id", "a_name", "a_uri");
	}

	@Test
	public void test_getOrMakeArtist() throws Exception {
		String a_id = "a_id";
		when(sp.getArtist(a_id)).thenReturn(getSpArtist());

		// ID
		{
			// Create if not exist
			Artist artist = ctl.getOrMakeArtist(a_id);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), model.getArtist(a_id));

			// Get if exists
			Artist m_artist = model.getArtist(a_id);
			artist = ctl.getOrMakeArtist(a_id);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), m_artist);
		}
		// ArtistSimplified
		model.removeArtist(a_id);
		{
			ArtistSimplified as = getSpArtistSimplified();
			// Create if not exist
			Artist artist = ctl.getOrMakeArtist(as);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), model.getArtist(as.getId()));

			// Get if exists
			Artist m_artist = model.getArtist(as.getId());
			artist = ctl.getOrMakeArtist(as);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), m_artist);
		}
		model.removeArtist(a_id);
		// Artist
		{
			se.michaelthelin.spotify.model_objects.specification.Artist as = getSpArtist();
			// Create if not exist
			Artist artist = ctl.getOrMakeArtist(as);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), model.getArtist(as.getId()));

			// Get if exists
			Artist m_artist = model.getArtist(as.getId());
			artist = ctl.getOrMakeArtist(as);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), m_artist);
		}
		model.removeArtist(a_id);
		// Unsupported Type
		{
			assertThrows(MadeException.class, ()->ctl.getOrMakeArtist(null));
		}

	}
}
