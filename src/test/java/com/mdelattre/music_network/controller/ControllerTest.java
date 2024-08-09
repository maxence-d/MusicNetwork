package com.mdelattre.music_network.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.model.ArtistAlbum;
import com.mdelattre.music_network.model.ArtistArtist;
import com.mdelattre.music_network.model.ArtistTrack;
import com.mdelattre.music_network.model.Model;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class ControllerTest {
	static MadeLogger logger = MadeUtils.getLogger();
	private static SpotifyService sp;
	private static Model model;
	private static Controller ctl;

	private static String cyber = "0Pn9eKty96tdakwQBYPWu7";
	private static String nonamera = "7rNZaXvNg2hfUGxQqd0nPe";
	private static String kyunchi = "6OSypK1O2H0k33zP5HtPtI";


	@BeforeAll
	public static void onlyOnce() throws Exception {
		sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
				Security.ACCESS_TOKEN);
		model = assertDoesNotThrow(() -> new Model("test_mn", true));
		ctl = assertDoesNotThrow(() -> new Controller(model).setSp(sp));
	}

	@Test
	public void test_loadArtist() throws Exception {

		// Load small artist
		ctl.loadArtist(nonamera, false);
		assertEquals(5, model.getAlbums().size()); // 3 albums + 2 appears on
		assertEquals(19, model.getTracks().size()); // 19 tracks total
		assertEquals(26, model.getArtists().size()); // 26 artists from albums + similar to
		assertEquals(32, model.getDao(ArtistTrack.class).countOf()); // 32 artist to track links
		assertEquals(14, model.getDao(ArtistArtist.class).countOf()); // 14 similar artists
		assertEquals(17, model.getDao(ArtistAlbum.class).countOf()); // 17 artists authoring 5 albums
		

		// Load again -> no changes
		ctl.loadArtist(nonamera, false);
		assertEquals(5, model.getAlbums().size()); // 3 albums + 2 appears on
		assertEquals(19, model.getTracks().size()); // 19 tracks total
		assertEquals(26, model.getArtists().size()); // 26 artists from albums + similar to
		assertEquals(32, model.getDao(ArtistTrack.class).countOf()); // 32 artist to track links
		assertEquals(14, model.getDao(ArtistArtist.class).countOf()); // 14 similar artists
		assertEquals(17, model.getDao(ArtistAlbum.class).countOf()); // 17 artists authoring 5 albums
		
		// Simulate a new album by removing one and fetching again
		model.removeArtist(kyunchi);
		model.removeAlbum("4Jjv97NhY1uM0TLKL6X0lH");
		model.getDao(ArtistAlbum.class).deleteById(nonamera + "4Jjv97NhY1uM0TLKL6X0lH");
		model.getDao(ArtistAlbum.class).deleteById(kyunchi + "4Jjv97NhY1uM0TLKL6X0lH");
		model.getDao(ArtistTrack.class).deleteById(nonamera + "6VIMp5ixCYoQmoIBOKrlyg");
		model.getDao(ArtistTrack.class).deleteById(kyunchi + "6VIMp5ixCYoQmoIBOKrlyg");
		assertEquals(4, model.getAlbums().size());
		assertEquals(25, model.getArtists().size());
		assertEquals(30, model.getDao(ArtistTrack.class).countOf());
		assertEquals(15, model.getDao(ArtistAlbum.class).countOf());

		ctl.loadArtist(nonamera, false);
		assertEquals(5, model.getAlbums().size()); // 3 albums + 2 appears on
		assertEquals(19, model.getTracks().size()); // 19 tracks total
		assertEquals(26, model.getArtists().size()); // 26 artists from albums + similar to
		assertEquals(32, model.getDao(ArtistTrack.class).countOf()); // 32 artist to track links
		assertEquals(14, model.getDao(ArtistArtist.class).countOf()); // 14 similar artists
		assertEquals(17, model.getDao(ArtistAlbum.class).countOf()); // 17 artists authoring 5 albums
		
	}
}
