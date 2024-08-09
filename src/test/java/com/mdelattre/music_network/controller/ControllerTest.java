package com.mdelattre.music_network.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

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
	}
}
