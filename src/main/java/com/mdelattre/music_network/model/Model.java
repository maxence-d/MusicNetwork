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
import com.j256.ormlite.stmt.PreparedQuery;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;
import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;

import madeutils.MadeException;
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

	public void drop() {
		try {
			for (Dao<?, ?> dao : daos) {
				Class<?> clazz = dao.getDataClass();
				TableUtils.dropTable(dao, true);
				TableUtils.createTable(connectionSource, clazz);
			}
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public Set<Dao<?, ?>> getDaos() {
		return daos;
	}

	/**
	 * Add all the DAOs here and register to the dao list
	 * 
	 * @param connectionSource
	 * @throws SQLException
	 */
	private void registerDaos(ConnectionSource connectionSource) {
		try {
			daos.add(DaoManager.createDao(connectionSource, Artist.class));
			daos.add(DaoManager.createDao(connectionSource, Album.class));
			daos.add(DaoManager.createDao(connectionSource, Track.class));
			daos.add(DaoManager.createDao(connectionSource, Playlist.class));
			daos.add(DaoManager.createDao(connectionSource, ArtistArtist.class));
			daos.add(DaoManager.createDao(connectionSource, ArtistAlbum.class));
			daos.add(DaoManager.createDao(connectionSource, ArtistTrack.class));
			daos.add(DaoManager.createDao(connectionSource, PlaylistTrack.class));
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public void close() throws Exception {
		connectionSource.close();
	}

	public <D extends Dao<T, String>, T> D getDao(Class<T> clazz) {
		return DaoManager.lookupDao(connectionSource, clazz);
	}

	// Artist --------------------
	public Artist getArtist(String id) throws SQLException {
		return getDao(Artist.class).queryForId(id);
	}

	public List<Artist> getArtists() {
		try {
			return getDao(Artist.class).queryForAll();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public Artist addArtist(Artist artist) {
		try {
			getDao(Artist.class).create(artist);
			artist = getArtist(artist.getId());
			pcs.firePropertyChange(Event.ArtistsAdded, null, List.of(artist));
			return artist;
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public void removeArtist(String artist) throws SQLException
	{
		getDao(Artist.class).delete(getArtist(artist));
	}

	public void removeAlbum(String album) throws SQLException
	{
		getDao(Album.class).delete(getAlbum(album));
	}

	public void removeTrack(String track) throws SQLException
	{
		getDao(Track.class).delete(getTrack(track));
	}

	public void removePlaylist(String playlist) throws SQLException
	{
		getDao(Playlist.class).delete(getPlaylist(playlist));
	}

	public Artist patchArtist(Artist artist) {
		try {
			getDao(Artist.class).update(artist);
			pcs.firePropertyChange(Event.ArtistsPatched, null, List.of(artist));
			return getDao(Artist.class).queryForId(artist.getId());
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	// Album --------------------
	public Album getAlbum(String id) {
		try {
			return getDao(Album.class).queryForId(id);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<Album> getAlbums() {
		try {
			return getDao(Album.class).queryForAll();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public Album addAlbum(Album Album) {
		try {
			getDao(Album.class).create(Album);
			Album = getAlbum(Album.getId());
			pcs.firePropertyChange(Event.AlbumsAdded, null, List.of(Album));
			return Album;
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public Album patchAlbum(Album album) {
		try {
			getDao(Album.class).update(album);
			pcs.firePropertyChange(Event.AlbumsPatched, null, List.of(album));
			return getDao(Album.class).queryForId(album.getId());
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	// Track --------------------
	public Track getTrack(String id) {
		try {
			return getDao(Track.class).queryForId(id);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<Track> getTracks() {
		try {
			return getDao(Track.class).queryForAll();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public Track addTrack(Track Track) {
		try {
			getDao(Track.class).create(Track);
			Track = getTrack(Track.getId());
			pcs.firePropertyChange(Event.TracksAdded, null, List.of(Track));
			return Track;
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public Track patchTrack(Track Track) {
		try {
			getDao(Track.class).update(Track);
			pcs.firePropertyChange(Event.TracksPatched, null, List.of(Track));
			return getDao(Track.class).queryForId(Track.getId());
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	// Playlist --------------------
	public Playlist getPlaylist(String id) {
		try {
			return getDao(Playlist.class).queryForId(id);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<Playlist> getPlaylists() {
		try {
			return getDao(Playlist.class).queryForAll();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public Playlist addPlaylist(Playlist Playlist) {
		try {
			getDao(Playlist.class).create(Playlist);
			Playlist = getPlaylist(Playlist.getId());
			pcs.firePropertyChange(Event.PlaylistsAdded, null, List.of(Playlist));
			return Playlist;
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public Playlist patchPlaylist(Playlist playlist) {
		try {
			getDao(Playlist.class).update(playlist);
			pcs.firePropertyChange(Event.PlaylistsPatched, null, List.of(playlist));
			return getDao(Playlist.class).queryForId(playlist.getId());
		} catch (Exception e) {
			logger.exception(e);
			throw new MadeException(e.getMessage());
		}
	}

	// ArtistTrack
	public List<ArtistTrack> getArtistTracks() {
		try {
			return getDao(ArtistTrack.class).queryForAll();
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}
	}

	public ArtistTrack linkArtistTrack(Artist artist, Track track) {
		try {
			Map<String, Object> map = Map.of("artist_id", artist, "track_id", track);
			List<ArtistTrack> result = getDao(ArtistTrack.class).queryForFieldValues(map);
			if (result.size() == 0) {
				getDao(ArtistTrack.class).create(new ArtistTrack(artist, track));
				artist.tracks += 1;
				artist = patchArtist(artist);
			}
			return getDao(ArtistTrack.class).queryForFieldValues(map).get(0);
		} catch (Exception e) {
			logger.exception(e);
			return null;
		}
	}

	// ArtistAlbum
	public List<ArtistAlbum> getArtistAlbums() {
		try {
			return getDao(ArtistAlbum.class).queryForAll();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public ArtistAlbum linkArtistAlbum(Artist artist, Album album) {
		try {
			Map<String, Object> map = Map.of("artist_id", artist, "album_id", album);
			List<ArtistAlbum> result = getDao(ArtistAlbum.class).queryForFieldValues(map);
			if (result.size() == 0)
				getDao(ArtistAlbum.class).create(new ArtistAlbum(artist, album));
			return getDao(ArtistAlbum.class).queryForFieldValues(map).get(0);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	// PlaylistTrack
	public List<PlaylistTrack> getPlaylistTracks() {
		try {
			return getDao(PlaylistTrack.class).queryForAll();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public PlaylistTrack linkPlaylistTrack(Playlist playlist, Track track) {
		try {
			Map<String, Object> map = Map.of("playlist_id", playlist, "track_id", track);
			List<PlaylistTrack> result = getDao(PlaylistTrack.class).queryForFieldValues(map);
			if (result.size() == 0)
				getDao(PlaylistTrack.class).create(new PlaylistTrack(playlist, track));
			return getDao(PlaylistTrack.class).queryForFieldValues(map).get(0);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	// Utilities

	public List<ArtistAlbum> getAlbumsForArtist(Artist artist) {
		try {
			return getDao(ArtistAlbum.class).queryForEq("artist_id", artist.getId());
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<Artist> getArtistsForAlbum(Album album) {
		try {
			return getDao(ArtistAlbum.class).queryForEq("album_id", album.getId()).stream().map(aa -> aa.artist)
					.toList();
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<ArtistTrack> getArtistsForTrack(Track track) {
		try {
			return getDao(ArtistTrack.class).queryForEq("track_id", track.getId());
		} catch (SQLException e) {
			logger.exception(e);
			return new ArrayList<ArtistTrack>();
		}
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

	public List<Track> getTracksForArtist(Artist artist) {
		try {
			return getDao(ArtistTrack.class).queryForEq("artist_id", artist.getId()).stream().map(aa -> aa.track)
					.toList();
		} catch (SQLException e) {
			logger.exception(e);
			return new ArrayList<Track>();
		}
	}

	public List<PlaylistTrack> getPlaylistsForTrack(Track track) {
		try {
			return getDao(PlaylistTrack.class).queryForEq("track_id", track.getId()).stream().toList();
		} catch (SQLException e) {
			logger.exception(e);
			return new ArrayList<PlaylistTrack>();
		}
	}

	public ArtistArtist linkArtistArtist(Artist from, Artist to) {
		try {
			Map<String, Object> map = Map.of("from_id", from, "to_id", to);
			List<ArtistArtist> result = getDao(ArtistArtist.class).queryForFieldValues(map);
			if (result.size() == 0)
				getDao(ArtistArtist.class).create(new ArtistArtist(from, to));
			return getDao(ArtistArtist.class).queryForFieldValues(map).get(0);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<Artist> getSimilarTo(Artist artist) {
		try {
			Dao<ArtistArtist, String> daoAA = getDao(ArtistArtist.class);
			Dao<Artist, String> daoA = getDao(Artist.class);
			List<ArtistArtist> aas = daoAA.queryForEq("from_id", artist);
			List<String> ids = aas.stream().map(aa -> aa.getTo().getId()).toList();
			if (ids.isEmpty())
				return new ArrayList<>();
			PreparedQuery<Artist> qb = daoA.queryBuilder().where().in("Id", ids).prepare();
			return daoA.query(qb);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

	public List<Artist> getSimilarFrom(Artist artist) {
		try {
			Dao<ArtistArtist, String> daoAA = getDao(ArtistArtist.class);
			Dao<Artist, String> daoA = getDao(Artist.class);
			List<ArtistArtist> aas = daoAA.queryForEq("to_id", artist);
			List<String> ids = aas.stream().map(aa -> aa.getFrom().getId()).toList();
			if (ids.isEmpty())
				return new ArrayList<>();
			PreparedQuery<Artist> qb = daoA.queryBuilder().where().in("Id", ids).prepare();
			return daoA.query(qb);
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

}
