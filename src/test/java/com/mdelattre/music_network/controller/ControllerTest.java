package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Utils.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.mdelattre.music_network.model.Model;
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
		model = assertDoesNotThrow(() -> new Model("jdbc:sqlite::memory:", true));
		sp = Mockito.mock(SpotifyService.class);
		ctl = assertDoesNotThrow(() -> new Controller(model).setSp(sp));
		// assertEquals(sp.getAlbumTracks(ALBUM_0_TRACKS), new
		// ArrayList<TrackSimplified>());
	}

	@BeforeEach
	public void beforeEach() throws Exception {
		when(sp.getAlbumTracks(anyString())).thenAnswer( this.new GetAlbumTracksAnswer());
	}

	@Test
	public void test_loadArtist() throws Exception {

		var a1 = artist(1);
		var a2 = artist(1);
		a2.setTrackCount(5);
		assertEquals(a1, a2);
	}

	public class GetAlbumTracksAnswer implements Answer<List<Track>> {

		@Override
		public List<Track> answer(InvocationOnMock invocation) throws Throwable {
			switch ((String) invocation.getArgument(0)) {
			case "id1":
				List<Track> tracks1 = Arrays.asList(
						track(1), 
						track(2),
						track(3));
				return tracks1;
			case "id2":
				List<Track> tracks2 = Arrays.asList(track(4));
				return tracks2;
			}
			return null;
		}
	}

}
