package com.mdelattre.music_network.model;

import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
			for (Dao<?, ?> dao : daos) {
				Class<?> clazz = dao.getDataClass();
				TableUtils.dropTable(dao, true);
				TableUtils.createTable(connectionSource, clazz);
			}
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

	public void close() throws Exception {
		connectionSource.close();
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

	public <D extends Dao<T, String>, T> D getDao(Class<T> clazz) {
		return DaoManager.lookupDao(connectionSource, clazz);
	}

	/**
	 * Returns TRUE if in model, FALSE otherwise.
	 *
	 * @param <T>
	 * @param clazz
	 * @param id
	 * @return
	 * @throws SQLException
	 */
	public <T> boolean has(Class<T> clazz, String id) throws SQLException {
		return getDao(clazz).queryForId(id) != null;
	}

	/**
	 * Returns TRUE if in model, FALSE otherwise.
	 *
	 * @param <T>
	 * @param clazz
	 * @param id
	 * @return
	 * @throws SQLException
	 */
	public <T> boolean has(Class<T> clazz, T item) throws SQLException {
		return getDao(clazz).queryForSameId(item) != null;
	}

	/**
	 * Returns the model object, NULL otherwise.
	 *
	 * @param <T>
	 * @param clazz
	 * @param id
	 * @return
	 * @throws SQLException
	 */
	public <T> T get(Class<T> clazz, String id) throws SQLException {
		return getDao(clazz).queryForId(id);
	}

	/**
	 * Returns the model object, NULL otherwise.
	 *
	 * @param <T>
	 * @param clazz
	 * @param id
	 * @return
	 * @throws SQLException
	 */
	public <T> T get(Class<T> clazz, T item) throws SQLException {
		return getDao(clazz).queryForSameId(item);
	}

	/**
	 * Refreshes the in-memory object with the database object
	 *
	 * @param <T>
	 * @param clazz
	 * @param id
	 * @return
	 * @throws SQLException
	 */
	public <T> void refresh(Class<T> clazz, T item) throws SQLException {
		getDao(clazz).refresh(item);
	}

	/**
	 * Returns all elements in the model.
	 *
	 * @param <T>
	 * @param clazz
	 * @param id
	 * @return
	 * @throws SQLException
	 */
	public <T> List<T> getAll(Class<T> clazz) throws SQLException {
		return getDao(clazz).queryForAll();
	}

	/**
	 * Create the item if not existing and returns it. Fires an event if an object
	 * was created.
	 *
	 * @param <T>
	 * @param clazz
	 * @param item
	 * @return
	 * @throws SQLException
	 */
	public <T> T getOrMake(Class<T> clazz, T item) throws SQLException {
		if (has(clazz, item) == false) {
			getDao(clazz).create(item);
			pcs.firePropertyChange(Event.ModelAdded, null, item);
		}
		return get(clazz, item);
	}

	/**
	 * Update the given model element
	 *
	 * @param <T>
	 * @param clazz
	 * @param item
	 * @return
	 * @throws SQLException
	 */
	public <T> void patch(Class<T> clazz, T item) {
		try {
			int res = getDao(clazz).update(item);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		pcs.firePropertyChange(Event.ModelUpdated, null, item);
	}

	public void remove(Object item) {
		if (item == null)
			return;

		try {
			@SuppressWarnings("unchecked")
			Dao<Object, String> dao = (Dao<Object, String>) getDao(item.getClass());
			int res = dao.delete(item);
			if (res > 0) {
				pcs.firePropertyChange(Event.ModelDeleted, null, item);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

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
