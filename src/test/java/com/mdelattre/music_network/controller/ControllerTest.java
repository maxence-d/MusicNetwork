package com.mdelattre.music_network.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.mdelattre.music_network.model.ArtistAlbum;
import com.mdelattre.music_network.model.ArtistArtist;
import com.mdelattre.music_network.model.ArtistTrack;
import com.mdelattre.music_network.model.Model;
import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class ControllerTest {
	static MadeLogger logger = MadeUtils.getLogger();

	private static Model model;
	private static Controller ctl;
	private static SpotifyService sp;

	private static String cyber = "0Pn9eKty96tdakwQBYPWu7";
	private static String nonamera = "7rNZaXvNg2hfUGxQqd0nPe";
	private static String kyunchi = "6OSypK1O2H0k33zP5HtPtI";

	private static final String ALBUM_0_TRACKS = "ALBUM_0_TRACKS";
	private static final String ALBUM_1_TRACKS = "ALBUM_1_TRACKS";
	private static final String ALBUM_2_TRACKS = "ALBUM_2_TRACKS";
	

	@BeforeAll
	public static void onlyOnce() throws Exception {
		model = assertDoesNotThrow(() -> new Model("jdbc:sqlite::memory:", true));
		sp = Mockito.mock(SpotifyService.class);
		ctl = assertDoesNotThrow(() -> new Controller(model).setSp(sp));
		when(sp.getAlbumTracks(anyString())).thenAnswer(new GetAlbumTracksAnswer());
		//assertEquals(sp.getAlbumTracks(ALBUM_0_TRACKS), new ArrayList<TrackSimplified>());
	}

	@Test
	public void test_loadTrack() throws Exception {
		// Call on new track
		// 1 Artist 
		// 2 Artists 
		// Call on existing track
		// 1 Artist 
		// 2 Artists
	}
	
	public static class GetAlbumTracksAnswer implements Answer<List<TrackSimplified>>{

		@Override
		public List<TrackSimplified> answer(InvocationOnMock invocation) throws Throwable {
			switch((String)invocation.getArgument(0)) {
			case ALBUM_0_TRACKS:
				return new ArrayList<TrackSimplified>();
			}
			return null;
		}

	}
	
}
