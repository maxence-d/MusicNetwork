package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.CompletionUtils.getCompletion;
import static com.mdelattre.music_network.controller.Converters.toAlbum;
import static com.mdelattre.music_network.controller.Converters.toArtist;
import static com.mdelattre.music_network.controller.Converters.toPlaylist;
import static com.mdelattre.music_network.controller.Converters.toTrack;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.controller.Sanitizers;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;

public class ConvertersTest {
	static MadeLogger logger = MadeUtils.getLogger();

	@Test
	public void test_toArtist_SpArtist() {
		var b = new se.michaelthelin.spotify.model_objects.specification.Artist.Builder().setName("name").setId("id").setUri("uri");
		se.michaelthelin.spotify.model_objects.specification.Artist src = b.build();

		Artist dst = toArtist(src);
		assertEquals(src.getName(), dst.getName());
		assertEquals(src.getId(), dst.getId());
		assertEquals(src.getUri(), dst.getUri());
	}

	@Test
	public void test_toArtist_SpArtistSimplified() {
		var b = new se.michaelthelin.spotify.model_objects.specification.ArtistSimplified.Builder().setName("name").setId("id").setUri("uri");
		se.michaelthelin.spotify.model_objects.specification.ArtistSimplified src = b.build();

		Artist dst = toArtist(src);
		assertEquals(src.getName(), dst.getName());
		assertEquals(src.getId(), dst.getId());
		assertEquals(src.getUri(), dst.getUri());
	}

	@Test
	public void test_toAlbum_SpAlbum() {
		var b = new se.michaelthelin.spotify.model_objects.specification.Album.Builder().setName("name").setId("id").setUri("uri");
		se.michaelthelin.spotify.model_objects.specification.Album src = b.build();

		Album dst = toAlbum(src);
		assertEquals(src.getName(), dst.getName());
		assertEquals(src.getId(), dst.getId());
		assertEquals(src.getUri(), dst.getUri());
	}

	@Test
	public void test_toAlbum_SpAlbumSimplified() {
		var b = new se.michaelthelin.spotify.model_objects.specification.AlbumSimplified.Builder().setName("name").setId("id").setUri("uri");
		se.michaelthelin.spotify.model_objects.specification.AlbumSimplified src = b.build();

		Album dst = toAlbum(src);
		assertEquals(src.getName(), dst.getName());
		assertEquals(src.getId(), dst.getId());
		assertEquals(src.getUri(), dst.getUri());
	}



	@Test
	public void test_toTrack_SpTrack() {
		var b = new se.michaelthelin.spotify.model_objects.specification.Track.Builder().setName("name").setId("id").setUri("uri");
		se.michaelthelin.spotify.model_objects.specification.Track src = b.build();

		Track dst = toTrack(src);
		assertEquals(src.getName(), dst.getName());
		assertEquals(src.getId(), dst.getId());
		assertEquals(src.getUri(), dst.getUri());
	}

	@Test
	public void test_toTrack_SpTrackSimplified() {
		var b = new se.michaelthelin.spotify.model_objects.specification.TrackSimplified.Builder().setName("name").setId("id").setUri("uri");
		se.michaelthelin.spotify.model_objects.specification.TrackSimplified src = b.build();

		Track dst = toTrack(src);
		assertEquals(src.getName(), dst.getName());
		assertEquals(src.getId(), dst.getId());
		assertEquals(src.getUri(), dst.getUri());
	}
	@Test
	public void test_toPlaylist() {
		var b = new se.michaelthelin.spotify.model_objects.specification.Playlist.Builder().setName("name").setId("id").setUri("uri");
		se.michaelthelin.spotify.model_objects.specification.Playlist src = b.build();

		Playlist dst = toPlaylist(src);
		assertEquals(src.getName(), dst.getName());
		assertEquals(src.getId(), dst.getId());
		assertEquals(src.getUri(), dst.getUri());
	}

}
