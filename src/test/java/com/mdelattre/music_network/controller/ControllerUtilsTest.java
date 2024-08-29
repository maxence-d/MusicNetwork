package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Converters.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeException;
import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class ControllerUtilsTest {
	static MadeLogger logger = MadeUtils.getLogger();
	private static SpotifyService sp;
	private static Model model;
	private static ControllerUtils utils;

	@BeforeAll
	public static void onlyOnce() throws Exception {
		sp = mock(SpotifyService.class);
		model = new Model("jdbc:sqlite::memory:", true);
		utils = new ControllerUtils(sp, model);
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

	private se.michaelthelin.spotify.model_objects.specification.Album getSpAlbum() {
		var builder = new se.michaelthelin.spotify.model_objects.specification.Album.Builder();
		builder.setName("a_name").setId("a_id").setUri("a_uri");
		return builder.build();
	}

	private AlbumSimplified getSpAlbumSimplified() {
		var builder = new se.michaelthelin.spotify.model_objects.specification.AlbumSimplified.Builder();
		builder.setName("a_name").setId("a_id").setUri("a_uri");
		return builder.build();
	}

	private Album getModelAlbum() {
		return new Album("a_id", "a_name", "a_uri");
	}

	private se.michaelthelin.spotify.model_objects.specification.Track getSpTrack() {
		var builder = new se.michaelthelin.spotify.model_objects.specification.Track.Builder();
		builder.setName("a_name").setId("a_id").setUri("a_uri");
		return builder.build();
	}

	private TrackSimplified getSpTrackSimplified() {
		var builder = new se.michaelthelin.spotify.model_objects.specification.TrackSimplified.Builder();
		builder.setName("a_name").setId("a_id").setUri("a_uri");
		return builder.build();
	}

	private Track getModelTrack() {
		return new Track("a_id", "a_name", "a_uri");
	}

	private se.michaelthelin.spotify.model_objects.specification.Playlist getSpPlaylist() {
		var builder = new se.michaelthelin.spotify.model_objects.specification.Playlist.Builder();
		builder.setName("a_name").setId("a_id").setUri("a_uri");
		return builder.build();
	}

	private PlaylistSimplified getSpPlaylistSimplified() {
		var builder = new se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified.Builder();
		builder.setName("a_name").setId("a_id").setUri("a_uri");
		return builder.build();
	}

	private Playlist getModelPlaylist() {
		return new Playlist("a_id", "a_name", "a_uri");
	}

	@Test
	public void test_getOrMakeArtist() throws Exception {
		String a_id = "a_id";
		when(sp.getArtist(a_id)).thenReturn(toArtist(getSpArtist()));

		// ID
		{
			// Create if not exist

			assertEquals(0, model.getArtists().size());
			Artist artist = utils.getOrMakeArtist(a_id);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), model.getArtist(a_id));
			assertEquals(1, model.getArtists().size());

			// Get if exists
			Artist m_artist = model.getArtist(a_id);
			artist = utils.getOrMakeArtist(a_id);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), m_artist);
			assertEquals(1, model.getArtists().size());
		}
		// ArtistSimplified
		model.removeArtist(a_id);
		{
			assertEquals(0, model.getArtists().size());
			ArtistSimplified as = getSpArtistSimplified();
			// Create if not exist
			Artist artist = utils.getOrMakeArtist(as);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), model.getArtist(as.getId()));
			assertEquals(1, model.getArtists().size());

			// Get if exists
			Artist m_artist = model.getArtist(as.getId());
			artist = utils.getOrMakeArtist(as);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), m_artist);
			assertEquals(1, model.getArtists().size());
		}
		model.removeArtist(a_id);
		// Artist
		{
			assertEquals(0, model.getArtists().size());
			se.michaelthelin.spotify.model_objects.specification.Artist as = getSpArtist();
			// Create if not exist
			Artist artist = utils.getOrMakeArtist(as);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), model.getArtist(as.getId()));
			assertEquals(1, model.getArtists().size());

			// Get if exists
			Artist m_artist = model.getArtist(as.getId());
			artist = utils.getOrMakeArtist(as);
			assertEquals(getModelArtist(), artist);
			assertEquals(getModelArtist(), m_artist);
			assertEquals(1, model.getArtists().size());
		}
		model.removeArtist(a_id);
		// Unsupported Type
		{
			assertThrows(MadeException.class, () -> utils.getOrMakeArtist(null));
			assertEquals(0, model.getAlbums().size());
		}

	}

	@Test
	public void test_getOrMakeAlbum() throws Exception {
		String a_id = "a_id";
		when(sp.getAlbum(a_id)).thenReturn(toAlbum(getSpAlbum()));

		// ID
		{
			// Create if not exist
			assertEquals(0, model.getAlbums().size());
			Album album = utils.getOrMakeAlbum(a_id);
			assertEquals(getModelAlbum(), album);
			assertEquals(getModelAlbum(), model.getAlbum(a_id));
			assertEquals(1, model.getAlbums().size());

			// Get if exists
			Album m_album = model.getAlbum(a_id);
			album = utils.getOrMakeAlbum(a_id);
			assertEquals(getModelAlbum(), album);
			assertEquals(getModelAlbum(), m_album);
			assertEquals(1, model.getAlbums().size());
		}
		// AlbumSimplified
		model.removeAlbum(a_id);
		{
			assertEquals(0, model.getAlbums().size());
			AlbumSimplified as = getSpAlbumSimplified();
			// Create if not exist
			Album album = utils.getOrMakeAlbum(as);
			assertEquals(getModelAlbum(), album);
			assertEquals(getModelAlbum(), model.getAlbum(as.getId()));
			assertEquals(1, model.getAlbums().size());

			// Get if exists
			Album m_album = model.getAlbum(as.getId());
			album = utils.getOrMakeAlbum(as);
			assertEquals(getModelAlbum(), album);
			assertEquals(getModelAlbum(), m_album);
			assertEquals(1, model.getAlbums().size());
		}
		model.removeAlbum(a_id);
		// Album
		{
			assertEquals(0, model.getAlbums().size());
			se.michaelthelin.spotify.model_objects.specification.Album as = getSpAlbum();
			// Create if not exist
			Album album = utils.getOrMakeAlbum(as);
			assertEquals(getModelAlbum(), album);
			assertEquals(getModelAlbum(), model.getAlbum(as.getId()));
			assertEquals(1, model.getAlbums().size());

			// Get if exists
			Album m_album = model.getAlbum(as.getId());
			album = utils.getOrMakeAlbum(as);
			assertEquals(getModelAlbum(), album);
			assertEquals(getModelAlbum(), m_album);
			assertEquals(1, model.getAlbums().size());
		}
		model.removeAlbum(a_id);
		// Unsupported Type
		{
			assertThrows(MadeException.class, () -> utils.getOrMakeAlbum(null));
			assertEquals(0, model.getAlbums().size());
		}

	}

	@Test
	public void test_getOrMakeTrack() throws Exception {
		String a_id = "a_id";
		when(sp.getTrack(a_id)).thenReturn(toTrack(getSpTrack()));

		// ID
		{
			// Create if not exist
			assertEquals(0, model.getTracks().size());
			Track track = utils.getOrMakeTrack(a_id);
			assertEquals(getModelTrack(), track);
			assertEquals(getModelTrack(), model.getTrack(a_id));
			assertEquals(1, model.getTracks().size());

			// Get if exists
			Track m_track = model.getTrack(a_id);
			track = utils.getOrMakeTrack(a_id);
			assertEquals(getModelTrack(), track);
			assertEquals(getModelTrack(), m_track);
			assertEquals(1, model.getTracks().size());
		}
		// TrackSimplified
		model.removeTrack(a_id);
		{
			assertEquals(0, model.getTracks().size());
			TrackSimplified as = getSpTrackSimplified();
			// Create if not exist
			Track track = utils.getOrMakeTrack(as);
			assertEquals(getModelTrack(), track);
			assertEquals(getModelTrack(), model.getTrack(as.getId()));
			assertEquals(1, model.getTracks().size());

			// Get if exists
			Track m_track = model.getTrack(as.getId());
			track = utils.getOrMakeTrack(as);
			assertEquals(getModelTrack(), track);
			assertEquals(getModelTrack(), m_track);
			assertEquals(1, model.getTracks().size());
		}
		model.removeTrack(a_id);
		// Track
		{
			assertEquals(0, model.getTracks().size());
			se.michaelthelin.spotify.model_objects.specification.Track as = getSpTrack();
			// Create if not exist
			Track track = utils.getOrMakeTrack(as);
			assertEquals(getModelTrack(), track);
			assertEquals(getModelTrack(), model.getTrack(as.getId()));
			assertEquals(1, model.getTracks().size());

			// Get if exists
			Track m_track = model.getTrack(as.getId());
			track = utils.getOrMakeTrack(as);
			assertEquals(getModelTrack(), track);
			assertEquals(getModelTrack(), m_track);
			assertEquals(1, model.getTracks().size());
		}
		model.removeTrack(a_id);
		// Unsupported Type
		{
			assertThrows(MadeException.class, () -> utils.getOrMakeTrack(null));
			assertEquals(0, model.getTracks().size());
		}
	}

	@Test
	public void test_getOrMakePlaylist() throws Exception {
		String a_id = "a_id";
		when(sp.getPlaylist(a_id)).thenReturn(toPlaylist(getSpPlaylist()));

		// ID
		{
			// Create if not exist
			assertEquals(0, model.getPlaylists().size());
			Playlist playlist = utils.getOrMakePlaylist(a_id);
			assertEquals(getModelPlaylist(), playlist);
			assertEquals(getModelPlaylist(), model.getPlaylist(a_id));
			assertEquals(1, model.getPlaylists().size());

			// Get if exists
			Playlist m_playlist = model.getPlaylist(a_id);
			playlist = utils.getOrMakePlaylist(a_id);
			assertEquals(getModelPlaylist(), playlist);
			assertEquals(getModelPlaylist(), m_playlist);
			assertEquals(1, model.getPlaylists().size());
		}
		// PlaylistSimplified
		model.removePlaylist(a_id);
		{
			assertEquals(0, model.getPlaylists().size());
			PlaylistSimplified as = getSpPlaylistSimplified();
			// Create if not exist
			Playlist playlist = utils.getOrMakePlaylist(as);
			assertEquals(getModelPlaylist(), playlist);
			assertEquals(getModelPlaylist(), model.getPlaylist(as.getId()));
			assertEquals(1, model.getPlaylists().size());

			// Get if exists
			Playlist m_playlist = model.getPlaylist(as.getId());
			playlist = utils.getOrMakePlaylist(as);
			assertEquals(getModelPlaylist(), playlist);
			assertEquals(getModelPlaylist(), m_playlist);
			assertEquals(1, model.getPlaylists().size());
		}
		model.removePlaylist(a_id);
		// Playlist
		{
			assertEquals(0, model.getPlaylists().size());
			se.michaelthelin.spotify.model_objects.specification.Playlist as = getSpPlaylist();
			// Create if not exist
			Playlist playlist = utils.getOrMakePlaylist(as);
			assertEquals(getModelPlaylist(), playlist);
			assertEquals(getModelPlaylist(), model.getPlaylist(as.getId()));
			assertEquals(1, model.getPlaylists().size());

			// Get if exists
			Playlist m_playlist = model.getPlaylist(as.getId());
			playlist = utils.getOrMakePlaylist(as);
			assertEquals(getModelPlaylist(), playlist);
			assertEquals(getModelPlaylist(), m_playlist);
			assertEquals(1, model.getPlaylists().size());
		}
		model.removePlaylist(a_id);
		// Unsupported Type
		{
			assertThrows(MadeException.class, () -> utils.getOrMakePlaylist(null));
			assertEquals(0, model.getPlaylists().size());
		}
	}
}
