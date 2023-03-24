package com.mdelattre.music_network.model;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.dao.DaoManager;
import com.j256.ormlite.jdbc.JdbcConnectionSource;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;

public class Model {

	private Set<Dao<?, ?>> daos = new HashSet<Dao<?, ?>>();
	private ConnectionSource connectionSource;

	public Model(String db, boolean reset) throws ClassNotFoundException, SQLException {
		Class.forName("com.mysql.cj.jdbc.Driver");
		String databaseUrl = "jdbc:mysql://localhost/" + db + "?user=admin&password=admin";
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

	public Dao<Artist, String> getArtistDao() {
		return DaoManager.lookupDao(connectionSource, Artist.class);
	}

	public Dao<Album, String> getAlbumDao() {
		return DaoManager.lookupDao(connectionSource, Album.class);
	}

	public Dao<Track, String> getTrackDao() {
		return DaoManager.lookupDao(connectionSource, Track.class);
	}

	public Dao<Playlist, String> getPlaylistDao() {
		return DaoManager.lookupDao(connectionSource, Playlist.class);
	}

	public Set<Dao<?, ?>> getDaos() {
		return daos;
	}

}
