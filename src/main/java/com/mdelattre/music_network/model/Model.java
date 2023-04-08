package com.mdelattre.music_network.model;

import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.events.AlbumAddedEvent;
import com.mdelattre.music_network.controller.events.AlbumPatchedEvent;
import com.mdelattre.music_network.controller.events.ArtistAddedEvent;
import com.mdelattre.music_network.controller.events.ArtistPatchedEvent;
import com.mdelattre.music_network.controller.events.PlaylistAddedEvent;
import com.mdelattre.music_network.controller.events.PlaylistPatchedEvent;
import com.mdelattre.music_network.controller.events.TrackAddedEvent;
import com.mdelattre.music_network.controller.events.TrackPatchedEvent;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class Model {
	static MadeLogger logger = MadeUtils.getLogger();

	private Set<Dao<?, ?>> daos = new HashSet<Dao<?, ?>>();
	private ConnectionSource connectionSource;
	private PropertyChangeSupport pcs = Pcs.pcs();

	public Model(String db, boolean reset) throws ClassNotFoundException, SQLException {
		Class.forName("com.mysql.cj.jdbc.Driver");
		String databaseUrl = "jdbc:mysql://localhost/" + db + "?user=admin&password=admin";
		connectionSource = new JdbcConnectionSource(databaseUrl);
		registerDaos(connectionSource);
		if (reset) {
			drop();
		}
	}

	public void drop() throws SQLException {
		for (Dao<?, ?> dao : daos) {
			Class<?> clazz = dao.getDataClass();
			TableUtils.dropTable(dao, true);
			TableUtils.createTable(connectionSource, clazz);
		}
	}

	/**
	 * Add all the DAOs here and register to the dao list
	 * 
	 * @param connectionSource
	 * @throws SQLException
	 */
	private void registerDaos(ConnectionSource connectionSource) throws SQLException {
		daos.add(DaoManager.createDao(connectionSource, Artist.class));
		daos.add(DaoManager.createDao(connectionSource, Album.class));
		daos.add(DaoManager.createDao(connectionSource, Track.class));
		daos.add(DaoManager.createDao(connectionSource, Playlist.class));
		daos.add(DaoManager.createDao(connectionSource, ArtistAlbum.class));
		daos.add(DaoManager.createDao(connectionSource, ArtistTrack.class));
		daos.add(DaoManager.createDao(connectionSource, PlaylistTrack.class));
	}

	public void close() throws Exception {
		connectionSource.close();
	}

	private Dao<Artist, String> getArtistDao() {
		return DaoManager.lookupDao(connectionSource, Artist.class);
	}

	public Dao<Album, String> getAlbumDao() {
		return DaoManager.lookupDao(connectionSource, Album.class);
	}

	public Set<Dao<?, ?>> getDaos() {
		return daos;
	}

	public <D extends Dao<T, ?>, T> D getDao(Class<T> clazz) {
		return DaoManager.lookupDao(connectionSource, clazz);
	}

	public Artist addArtist(Artist artist) throws SQLException {
		getArtistDao().create(artist);
		artist = getArtist(artist.getId());
		pcs.firePropertyChange("", null, new ArtistAddedEvent(artist));
		return artist;
	}

	public Album addAlbum(Album album) throws SQLException {
		getAlbumDao().create(album);
		album = getAlbum(album.getId());
		pcs.firePropertyChange("", null, new AlbumAddedEvent(album));
		return album;
	}

	public Artist getArtist(String id) throws SQLException {
		return getArtistDao().queryForId(id);
	}

	public List<Artist> getArtists() throws SQLException {
		return getArtistDao().queryForAll();
	}

	public List<Album> getAlbums() throws SQLException {
		return getAlbumDao().queryForAll();
	}

	public Album getAlbum(String id) throws SQLException {
		return getAlbumDao().queryForId(id);
	}

	public void linkArtistAlbum(Artist artist, Album album) throws SQLException {
		getDao(ArtistAlbum.class).create(new ArtistAlbum(artist, album));
	}

	public List<ArtistAlbum> getArtistAlbumss() throws SQLException {
		return getDao(ArtistAlbum.class).queryForAll();
	}

	public ArtistAlbum getArtistAlbums(Artist artist, Album album) throws SQLException {
		Map<String, Object> map = Map.of("artist_id", artist, "album_id", album);
		List<ArtistAlbum> result = getDao(ArtistAlbum.class).queryForFieldValues(map);
		assert (result.size() <= 1);
		return result.size() == 0 ? null : result.get(0);
	}

	public void linkArtistTrack(Artist artist, Track track) throws SQLException {
		getDao(ArtistTrack.class).create(new ArtistTrack(artist, track));
	}

	public List<ArtistTrack> getArtistTrackss() throws SQLException {
		return getDao(ArtistTrack.class).queryForAll();
	}

	public ArtistTrack getArtistTracks(Artist artist, Track track) throws SQLException {
		Map<String, Object> map = Map.of("artist_id", artist, "track_id", track);
		List<ArtistTrack> result = getDao(ArtistTrack.class).queryForFieldValues(map);
		assert (result.size() <= 1);
		return result.size() == 0 ? null : result.get(0);
	}

	public void linkPlaylistTrack(Playlist playlist, Track track) throws SQLException {
		getDao(PlaylistTrack.class).create(new PlaylistTrack(playlist, track));
	}

	public List<PlaylistTrack> getPlaylistTrackss() throws SQLException {
		return getDao(PlaylistTrack.class).queryForAll();
	}

	public PlaylistTrack getPlaylistTracks(Playlist playlist, Track track) throws SQLException {
		Map<String, Object> map = Map.of("playlist_id", playlist, "track_id", track);
		List<PlaylistTrack> result = getDao(PlaylistTrack.class).queryForFieldValues(map);
		assert (result.size() <= 1);
		return result.size() == 0 ? null : result.get(0);
	}

	public Album patchAlbum(Album album) throws SQLException {
		getAlbumDao().update(album);
		pcs.firePropertyChange("", null, new AlbumPatchedEvent(album));
		return getAlbumDao().queryForId(album.getId());
	}

	public Dao<Track, String> getTrackDao() {
		return DaoManager.lookupDao(connectionSource, Track.class);
	}

	public Track getTrack(String id) throws SQLException {
		return getTrackDao().queryForId(id);
	}

	public List<Track> getTracks() throws SQLException {
		return getTrackDao().queryForAll();
	}

	public Track addTrack(Track track) throws SQLException {
		getTrackDao().create(track);
		track = getTrack(track.getId());
		pcs.firePropertyChange("", null, new TrackAddedEvent(track));
		return track;
	}

	public Track patchTrack(Track track) throws SQLException {
		getTrackDao().update(track);
		pcs.firePropertyChange("", null, new TrackPatchedEvent(track));
		return getTrackDao().queryForId(track.getId());
	}

	public Dao<Playlist, String> getPlaylistDao() {
		return DaoManager.lookupDao(connectionSource, Playlist.class);
	}

	public Playlist getPlaylist(String id) throws SQLException {
		return getPlaylistDao().queryForId(id);
	}

	public List<Playlist> getPlaylists() throws SQLException {
		return getPlaylistDao().queryForAll();
	}

	public Playlist addPlaylist(Playlist playlist) throws SQLException {
		getPlaylistDao().create(playlist);
		playlist = getPlaylist(playlist.getId());
		pcs.firePropertyChange("", null, new PlaylistAddedEvent(playlist));
		return playlist;
	}

	public Playlist patchPlaylist(Playlist playlist) throws SQLException {
		getPlaylistDao().update(playlist);
		pcs.firePropertyChange("", null, new PlaylistPatchedEvent(playlist));
		return getPlaylistDao().queryForId(playlist.getId());
	}

	public Artist patchArtist(Artist artist) throws SQLException {
		getArtistDao().update(artist);
		pcs.firePropertyChange("", null, new ArtistPatchedEvent(artist));
		return getArtistDao().queryForId(artist.getId());
	}

	public List<ArtistAlbum> getAlbumsForArtist(Artist artist) throws SQLException {
		return getDao(ArtistAlbum.class).queryForEq("artist_id", artist.getId());
	}

	public List<ArtistTrack> getArtistsForTrack(Track track) {
		try {
			return getDao(ArtistTrack.class).queryForEq("track_id", track.getId());
		} catch (SQLException e) {
			logger.exception(e);
			return new ArrayList<ArtistTrack>();
		}
	}

	public List<Artist> getArtistsForAlbum(Album album) throws SQLException {
		return getDao(ArtistAlbum.class).queryForEq("album_id", album.getId()).stream().map(aa -> aa.artist).toList();
	}

	public List<Track> getTracksForPlaylist(Playlist playlist) {
		try {
			return getDao(PlaylistTrack.class).queryForEq("playlist_id", playlist.getId()).stream().map(aa -> aa.track)
					.toList();
		} catch (SQLException e) {
			logger.exception(e);
			return new ArrayList<Track>();
		}
	}

}
