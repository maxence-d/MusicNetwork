package com.mdelattre.music_network.controller;

import java.io.IOException;
import java.sql.SQLException;

import org.apache.hc.core5.http.ParseException;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeException;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;
import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

/**
 * Utilities to retrieve or create a MN model object from a raw ID or Spotify object.
 * Could use some refactoring and generics to lower LOCs.
 * @author 
 *
 */
public class ControllerUtils {

	private SpotifyService sp;
	private Model model;

	public ControllerUtils(SpotifyService sp, Model model) {
		super();
		this.sp = sp;
		this.model = model;
	}
	
	/**
	 * Create an empty Artist from its ID, or return it if existing. The user can
	 * pass a spotify object to avoid multiple API accesses
	 * 
	 * @param spId
	 * @return
	 * @throws IOException
	 * @throws SpotifyWebApiException
	 * @throws ParseException
	 * @throws SQLException
	 */
	public <T> Artist getOrMakeArtist(T spId) throws ParseException, SpotifyWebApiException, IOException, SQLException {
		// Get or make from raw ID
		if (spId instanceof String id) {
			Artist artist = model.getArtist(id);
			return (artist != null) ? artist : model.addArtist(sp.getArtist(id));
		}
		// Get or make from Model
		else if (spId instanceof Artist as) {
			Artist artist = model.getArtist(as.getId());
			return (artist != null) ? artist : model.addArtist(as);
		}
		// Get or make from ArtistSimplified
		else if (spId instanceof ArtistSimplified as) {
			Artist artist = model.getArtist(as.getId());
			return (artist != null) ? artist : model.addArtist(Converters.toArtist(as));
		}
		// Get or make from Artist
		else if (spId instanceof se.michaelthelin.spotify.model_objects.specification.Artist as) {
			Artist artist = model.getArtist(as.getId());
			return (artist != null) ? artist : model.addArtist(Converters.toArtist(as));
		} else
			throw new MadeException("Unsuported input type");
	}

	/**
	 * Create an empty Track from its ID, or return it if existing. The user can
	 * pass a spotify object to avoid multiple API accesses
	 * 
	 * @param spId
	 * @return
	 * @throws IOException
	 * @throws SpotifyWebApiException
	 * @throws ParseException
	 * @throws SQLException
	 */
	public <T> Track getOrMakeTrack(T spId) throws ParseException, SpotifyWebApiException, IOException, SQLException {
		// Get or make from raw ID
		if (spId instanceof String id) {
			Track track = model.getTrack(id);
			return (track != null) ? track : model.addTrack(sp.getTrack(id));
		}
		// Get or make from Model
		else if (spId instanceof Track as) {
			Track track = model.getTrack(as.getId());
			return (track != null) ? track : model.addTrack(as);
		}
		// Get or make from TrackSimplified
		else if (spId instanceof TrackSimplified as) {
			Track track = model.getTrack(as.getId());
			return (track != null) ? track : model.addTrack(Converters.toTrack(as));
		}
		// Get or make from Track
		else if (spId instanceof se.michaelthelin.spotify.model_objects.specification.Track as) {
			Track track = model.getTrack(as.getId());
			return (track != null) ? track : model.addTrack(Converters.toTrack(as));
		} else
			throw new MadeException("Unsuported input type");
	}

	/**
	 * Create an empty Album from its ID, or return it if existing. The user can
	 * pass a spotify object to avoid multiple API accesses
	 * 
	 * @param spId
	 * @return
	 * @throws IOException
	 * @throws SpotifyWebApiException
	 * @throws ParseException
	 * @throws SQLException
	 */
	public <T> Album getOrMakeAlbum(T spId) throws ParseException, SpotifyWebApiException, IOException, SQLException {
		// Get or make from raw ID
		if (spId instanceof String id) {
			Album artist = model.getAlbum(id);
			return (artist != null) ? artist : model.addAlbum(sp.getAlbum(id));
		}
		// Get or make from AlbumSimplified
		else if (spId instanceof AlbumSimplified as) {
			Album artist = model.getAlbum(as.getId());
			return (artist != null) ? artist : model.addAlbum(Converters.toAlbum(as));
		}
		// Get or make from Album
		else if (spId instanceof se.michaelthelin.spotify.model_objects.specification.Album as) {
			Album artist = model.getAlbum(as.getId());
			return (artist != null) ? artist : model.addAlbum(Converters.toAlbum(as));
		} else
			throw new MadeException("Unsuported input type");
	}

	/**
	 * Create an empty Playlist from its ID, or return it if existing. The user can
	 * pass a spotify object to avoid multiple API accesses
	 * 
	 * @param spId
	 * @return
	 * @throws IOException
	 * @throws SpotifyWebApiException
	 * @throws ParseException
	 * @throws SQLException
	 */
	public <T> Playlist getOrMakePlaylist(T spId) throws ParseException, SpotifyWebApiException, IOException, SQLException {
		// Get or make from raw ID
		if (spId instanceof String id) {
			Playlist artist = model.getPlaylist(id);
			return (artist != null) ? artist : model.addPlaylist(sp.getPlaylist(id));
		}
		// Get or make from PlaylistSimplified
		else if (spId instanceof PlaylistSimplified as) {
			Playlist artist = model.getPlaylist(as.getId());
			return (artist != null) ? artist : model.addPlaylist(Converters.toPlaylist(as));
		}
		// Get or make from Playlist
		else if (spId instanceof se.michaelthelin.spotify.model_objects.specification.Playlist as) {
			Playlist artist = model.getPlaylist(as.getId());
			return (artist != null) ? artist : model.addPlaylist(Converters.toPlaylist(as));
		} else
			throw new MadeException("Unsuported input type");
	}

}
