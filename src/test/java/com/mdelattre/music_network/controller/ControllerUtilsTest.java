package com.mdelattre.music_network.controller;

import static org.mockito.Mockito.mock;
import org.junit.jupiter.api.BeforeAll;
import com.mdelattre.music_network.model.Model;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class ControllerUtilsTest {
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

}
