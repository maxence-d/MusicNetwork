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

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class Model {
	static MadeLogger logger = MadeUtils.getLogger();
	private Set<Dao<?, ?>> daos = new HashSet<Dao<?, ?>>();
	private ConnectionSource connectionSource;
	private PropertyChangeSupport pcs = Pcs.pcs();

	public Model(String databaseUrl, boolean reset) throws ClassNotFoundException, SQLException {

		connectionSource = new JdbcConnectionSource(databaseUrl);
		registerDaos(connectionSource);
		if (reset) {
			drop();
		}
	}

	public void drop() throws SQLException {
		for (Dao<?, ?> dao : daos) {
			Class<?> clazz = dao.getDataClass();
			// TableUtils.dropTable(dao, true);
			TableUtils.createTable(connectionSource, clazz);
		}
	}

	public void clear() throws SQLException {
		for (Dao<?, ?> dao : daos) {
			Class<?> clazz = dao.getDataClass();
			TableUtils.clearTable(connectionSource, clazz);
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
	private void registerDaos(ConnectionSource connectionSource) throws SQLException {
		daos.add(DaoManager.createDao(connectionSource, Artist.class));
		daos.add(DaoManager.createDao(connectionSource, Album.class));
		daos.add(DaoManager.createDao(connectionSource, Track.class));
		daos.add(DaoManager.createDao(connectionSource, Playlist.class));
		daos.add(DaoManager.createDao(connectionSource, ArtistArtist.class));
		daos.add(DaoManager.createDao(connectionSource, ArtistAlbum.class));
		daos.add(DaoManager.createDao(connectionSource, ArtistTrack.class));
		daos.add(DaoManager.createDao(connectionSource, PlaylistTrack.class));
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

	public List<Artist> getArtists() throws SQLException {
		return getDao(Artist.class).queryForAll();
	}

	public Artist addArtist(Artist artist) throws SQLException {
		if (!getDao(Artist.class).idExists(artist.getId())) {
			getDao(Artist.class).create(artist);
			artist = getArtist(artist.getId());
			pcs.firePropertyChange(Event.ArtistsAdded, null, List.of(artist));
		}
		return getDao(Artist.class).queryForId(artist.getId());
	}

	public void removeArtist(String artist) throws SQLException {
		getDao(Artist.class).delete(getArtist(artist));
		pcs.firePropertyChange(Event.ArtistsDeleted, null, List.of(artist));
	}

	public void removeAlbum(String album) throws SQLException {
		getDao(Album.class).delete(getAlbum(album));
		pcs.firePropertyChange(Event.AlbumsDeleted, null, List.of(album));
	}

	public void removeTrack(String track) throws SQLException {
		getDao(Track.class).delete(getTrack(track));
		pcs.firePropertyChange(Event.TracksDeleted, null, List.of(track));
	}

	public void removePlaylist(String playlist) throws SQLException {
		getDao(Playlist.class).delete(getPlaylist(playlist));
		pcs.firePropertyChange(Event.PlaylistsDeleted, null, List.of(playlist));
	}

	public Artist patchArtist(Artist artist) throws SQLException {
		getDao(Artist.class).update(artist);
		pcs.firePropertyChange(Event.ArtistsPatched, null, List.of(artist));
		return getDao(Artist.class).queryForId(artist.getId());
	}

	// Album --------------------
	public Album getAlbum(String id) throws SQLException {
		return getDao(Album.class).queryForId(id);
	}

	public List<Album> getAlbums() throws SQLException {
		return getDao(Album.class).queryForAll();
	}

	public Album addAlbum(Album album) throws SQLException {
		if (!getDao(Album.class).idExists(album.getId())) {
			getDao(Album.class).create(album);
			album = getAlbum(album.getId());
			pcs.firePropertyChange(Event.AlbumsAdded, null, List.of(album));
		}
		return getDao(Album.class).queryForId(album.getId());
	}

	public Album patchAlbum(Album album) throws SQLException {
		getDao(Album.class).update(album);
		pcs.firePropertyChange(Event.AlbumsPatched, null, List.of(album));
		return getDao(Album.class).queryForId(album.getId());
	}

	// Track --------------------
	public Track getTrack(String id) throws SQLException {
		return getDao(Track.class).queryForId(id);
	}

	public List<Track> getTracks() throws SQLException {
		return getDao(Track.class).queryForAll();
	}

	public Track addTrack(Track track) throws SQLException {
		if (!getDao(Track.class).idExists(track.getId())) {
			getDao(Track.class).create(track);
			track = getTrack(track.getId());
			pcs.firePropertyChange(Event.TracksAdded, null, List.of(track));
		}
		return getDao(Track.class).queryForId(track.getId());
	}

	public Track patchTrack(Track Track) throws SQLException {
		getDao(Track.class).update(Track);
		pcs.firePropertyChange(Event.TracksPatched, null, List.of(Track));
		return getDao(Track.class).queryForId(Track.getId());
	}

	// Playlist --------------------
	public Playlist getPlaylist(String id) throws SQLException {
		return getDao(Playlist.class).queryForId(id);
	}

	public List<Playlist> getPlaylists() throws SQLException {
		return getDao(Playlist.class).queryForAll();
	}

	public Playlist addPlaylist(Playlist playlist) throws SQLException {
		if (!getDao(Playlist.class).idExists(playlist.getId())) {
			getDao(Playlist.class).create(playlist);
			playlist = getPlaylist(playlist.getId());
			pcs.firePropertyChange(Event.PlaylistsAdded, null, List.of(playlist));
		}
		return getDao(Playlist.class).queryForId(playlist.getId());
	}

	public Playlist patchPlaylist(Playlist playlist) throws SQLException {
		getDao(Playlist.class).update(playlist);
		pcs.firePropertyChange(Event.PlaylistsPatched, null, List.of(playlist));
		return getDao(Playlist.class).queryForId(playlist.getId());
	}

	public ArtistTrack linkArtistTrack(Artist artist, Track track) throws SQLException, ModelException {
		if (!getDao(Artist.class).idExists(artist.getId()))
			throw new ModelException("Artist does not exists: %s", artist);
		if (!getDao(Track.class).idExists(track.getId()))
			throw new ModelException("Track does not exists: %s", track);
		var artistTrack = new ArtistTrack(artist, track);
		if (getDao(ArtistTrack.class).queryForMatching(artistTrack).isEmpty()) {
			artistTrack = getDao(ArtistTrack.class).createIfNotExists(new ArtistTrack(artist, track));
			artist.tracks += 1;
			artist = patchArtist(artist);
		}
		return artistTrack;
	}

	// ArtistAlbum
	public ArtistAlbum linkArtistAlbum(Artist artist, Album album) throws SQLException, ModelException {
		if (!getDao(Artist.class).idExists(artist.getId()))
			throw new ModelException("Artist does not exists: %s", artist);
		if (!getDao(Album.class).idExists(album.getId()))
			throw new ModelException("Album does not exists: %s", album);
		var artistAlbum = getDao(ArtistAlbum.class).createIfNotExists(new ArtistAlbum(artist, album));
		return artistAlbum;
	}

	// PlaylistTrack
	public PlaylistTrack linkPlaylistTrack(Playlist playlist, Track track) throws SQLException, ModelException {
		if (!getDao(Playlist.class).idExists(playlist.getId()))
			throw new ModelException("Playlist does not exists: %s", playlist);
		if (!getDao(Track.class).idExists(track.getId()))
			throw new ModelException("Track does not exists: %s", track);

		var playlistTrack = new PlaylistTrack(playlist, track);
		if (getDao(PlaylistTrack.class).queryForMatching(playlistTrack).isEmpty()) {
			playlistTrack = getDao(PlaylistTrack.class).createIfNotExists(new PlaylistTrack(playlist, track));
			playlist.tracks += 1;
			playlist = patchPlaylist(playlist);
		}
		return playlistTrack;
	}

	// Utilities

	public List<Album> getAlbumsForArtist(Artist artist) throws SQLException {
		return getDao(ArtistAlbum.class).queryForEq("artist_id", artist.getId()).stream().map(aa -> aa.album).toList();
	}

	public List<Artist> getArtistsForAlbum(Album album) throws SQLException {

		return getDao(ArtistAlbum.class).queryForEq("album_id", album.getId()).stream().map(aa -> aa.artist).toList();
	}

	public List<Artist> getArtistsForTrack(Track track) throws SQLException {

		return getDao(ArtistTrack.class).queryForEq("track_id", track.getId()).stream().map(aa -> aa.artist).toList();

	}

	public List<Track> getTracksForPlaylist(Playlist playlist) throws SQLException {

		return getDao(PlaylistTrack.class).queryForEq("playlist_id", playlist.getId()).stream().map(aa -> aa.track)
				.toList();

	}

	public List<Track> getTracksForArtist(Artist artist) throws SQLException {

		return getDao(ArtistTrack.class).queryForEq("artist_id", artist.getId()).stream().map(aa -> aa.track).toList();

	}

	public ArtistArtist linkArtistArtist(Artist from, Artist to) throws SQLException, ModelException {

		if (!getDao(Artist.class).idExists(from.getId()))
			throw new ModelException("Artist does not exists: %s", from);
		if (!getDao(Artist.class).idExists(to.getId()))
			throw new ModelException("Artist does not exists: %s", to);
		Map<String, Object> map = Map.of("from_id", from, "to_id", to);
		return getDao(ArtistArtist.class).createIfNotExists(new ArtistArtist(from, to));
	}

	public List<Artist> getSimilarOut(Artist artist) throws SQLException {

		Dao<ArtistArtist, String> daoAA = getDao(ArtistArtist.class);
		Dao<Artist, String> daoA = getDao(Artist.class);
		List<ArtistArtist> aas = daoAA.queryForEq("from_id", artist);
		List<String> ids = aas.stream().map(aa -> aa.getTo().getId()).toList();
		if (ids.isEmpty())
			return new ArrayList<>();
		PreparedQuery<Artist> qb = daoA.queryBuilder().where().in("Id", ids).prepare();
		return daoA.query(qb);
	}

	public List<Artist> getSimilarIn(Artist artist) throws SQLException {

		Dao<ArtistArtist, String> daoAA = getDao(ArtistArtist.class);
		Dao<Artist, String> daoA = getDao(Artist.class);
		List<ArtistArtist> aas = daoAA.queryForEq("to_id", artist);
		List<String> ids = aas.stream().map(aa -> aa.getFrom().getId()).toList();
		if (ids.isEmpty())
			return new ArrayList<>();
		PreparedQuery<Artist> qb = daoA.queryBuilder().where().in("Id", ids).prepare();
		return daoA.query(qb);
	}

}
