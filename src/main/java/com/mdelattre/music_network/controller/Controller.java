package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_UPDATE_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_UPDATE_START;
import static com.mdelattre.music_network.controller.ControllerEvents.PLAYLISTS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.PLAYLISTS_LOAD_START;
import static com.mdelattre.music_network.controller.Pcs.pcs;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import javax.swing.SwingWorker;

import org.apache.hc.core5.http.ParseException;

import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.ArtistAlbum;
import com.mdelattre.music_network.model.ArtistTrack;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;

public class Controller {

	static MadeLogger logger = MadeUtils.getLogger();
	private SpotifyService sp;
	private SpotifyInterface si;
	private Model model;

	public Controller(Model model, SpotifyService sp) {
		this.model = model;
		this.sp = sp;
		this.si = new SpotifyInterface(model, sp);
	}

	public void loadArtists(List<String> spIds, boolean force) throws Exception {
		Pcs.pcs().firePropertyChange(ARTIST_LOAD_START, null, spIds.size());
		for (var spId : spIds) {
			si.pullArtist(spId);
			var artist = model.get(Artist.class, spId);
			artist.setShallow(false);
			artist.setTrackCount(model.getTracksForArtist(artist).size());
			processFreshTracks();
			model.getAlbumsForArtist(artist).forEach(album -> {
				album.setCount(album.getTracks().size());
				album.setNewTracks((int) album.getTracks().stream().filter(t -> t.getTag() == Tags.NEW).count());
				model.patch(Album.class, album);
			});
			Pcs.pcs().firePropertyChange(ARTIST_LOAD_END, null, true);
		}
	}

	public void loadPlaylists(List<String> spIds) throws Exception {
		Pcs.pcs().firePropertyChange(PLAYLISTS_LOAD_START, null, spIds.size());
		for (var spId : spIds) {
			si.pullPlaylist(spId);
			var playlist = model.get(Playlist.class, spId);
			playlist.setTrackCount(model.getTracksForPlaylist(playlist).size());
			model.patch(Playlist.class, playlist);
		}
		processFreshTracks();
		Pcs.pcs().firePropertyChange(PLAYLISTS_LOAD_END, null, spIds.size());
	}

	private void processFreshTracks() throws SQLException {
		var tracks = model.getDao(Track.class).queryForEq("tag", Tags.FRESH);

		StringBuilder sb = new StringBuilder();
		tracks.stream().forEach(track -> {
			// process authors
			track.getArtistLinks().forEach(at -> {
				// Set authors shorthand
				if (!sb.isEmpty())
					sb.append(":");
				sb.append(at.getArtist().getName());
				// increase new tracjs
				at.getArtist().setNewTracks(at.getArtist().getNewTracks() + 1);
				model.patch(Artist.class, at.getArtist());
			});
			// process playlists
			track.getPlaylistLinks().forEach(pt -> {
				pt.getPlaylist().setNewTracks(pt.getPlaylist().getNewTracks() + 1);
				model.patch(Playlist.class, pt.getPlaylist());
			});
			// update track
			track.setTag(Tags.NEW);
			model.patch(Track.class, track);
		});

	}

	public void refreshFollowed() throws SQLException, Exception {
		Set<String> followed = new HashSet<>(sp.getFollowed().stream().map(artist -> artist.getId()).toList());

		int i = 1;
		// Load followed
		for (String spId : followed) {
			if (model.has(Artist.class, spId) == false) {
				logger.info("Loading %d of %d", i++, followed.size());
				loadArtists(List.of(spId), false);
			}
		}
		// Update followed/unfollowed
		for (Artist artist : model.getDao(Artist.class).queryForAll()) {
			if (followed.contains(artist.getId()) && !artist.isFollowed()) {
				model.refresh(Artist.class, artist);
				artist.setFollowed(true);
				model.patch(Artist.class, artist);
			} else if (!followed.contains(artist.getId()) && artist.isFollowed()) {
				model.refresh(Artist.class, artist);
				artist.setFollowed(false);
				model.patch(Artist.class, artist);
			}
		}
	}

	public void createPlaylistForArtist(Artist artist, boolean onlyNew, boolean authoring)
			throws SQLException, ParseException, SpotifyWebApiException, IOException {
		List<Track> tracks = new ArrayList<>();
		if (authoring) {
			tracks = model.getDao(ArtistTrack.class).queryForEq("artist_id", artist.getId()).stream()
					.map(aa -> aa.getTrack()).toList();
		} else {
			List<Album> albums = model.getAlbumsForArtist(artist);
			for (var album : albums) {
				tracks.addAll(album.getTracks());
			}
		}
		if (onlyNew) {
			tracks = tracks.stream().filter(track -> track.getTag() == Tags.NEW).toList();
		}
		sp.createPlaylistWithTracks("mn_" + artist.getName(), tracks, true);
		markKnownAndUpdateStats(tracks);
	}

	public void createPlaylistForAlbum(Album album, boolean onlyKnown)
			throws SQLException, ParseException, SpotifyWebApiException, IOException {
		Collection<Track> tracks = album.getTracks();
		if (onlyKnown) {
			tracks = tracks.stream().filter(track -> track.getTag() == Tags.NEW).toList();
		}
		sp.createPlaylistWithTracks("mn_" + album.getName(), tracks, true);
		markKnownAndUpdateStats(tracks);
	}

	public void createTopTracksPlaylist(Artist artist) throws Exception {
		logger.info("Loading %s top tracks...", artist.getName());
		var spTracks = sp.getTopTracks(artist.getId());
		var trackDao = model.getDao(Track.class);
		List<Track> tracks = new ArrayList<>();
		for (var spTrack : spTracks) {
			// tracks.add(loadTrack(spTrack));
		}
		sp.createPlaylistWithTracks("mn_top_" + artist.getName(), tracks, true);
		markKnownAndUpdateStats(tracks);
	}

	public void markKnownAndUpdateStats(Collection<Track> tracks) {
		tracks.stream().filter(t -> t.getTag() == Tags.NEW).forEach(t -> {
			t.getArtistLinks().forEach(at -> {
				at.getArtist().setNewTracks(at.getArtist().getNewTracks() - 1);
				model.patch(Artist.class, at.getArtist());
			});
			t.getPlaylistLinks().forEach(pt -> {
				pt.getPlaylist().setNewTracks(pt.getPlaylist().getNewTracks() - 1);
				model.patch(Playlist.class, pt.getPlaylist());
			});
			if (t.getAlbum() != null) {
				t.getAlbum().setNewTracks(t.getAlbum().getNewTracks() - 1);
				model.patch(Album.class, t.getAlbum());
			}
			t.setTag(Tags.KNOW);
			model.patch(Track.class, t);
		});
	}

	public void updateArtistStats(Artist artist) throws SQLException {
		pcs().firePropertyChange(ARTIST_UPDATE_START, false, true);
		List<Track> tracks = model.getDao(ArtistTrack.class).queryForEq("artist_id", artist.getId()).stream()
				.map(aa -> aa.getTrack()).toList();
		artist.setCompletion(CompletionUtils.getCompletion(tracks));
		artist.setTrackCount((int) tracks.size());
		model.patch(Artist.class, artist);

		Stream<Album> albums = model.getDao(ArtistAlbum.class).queryForEq("artist_id", artist.getId()).stream()
				.map(aa -> aa.getAlbum());
		for (var album : albums.toList()) {
			album.setCompletion(CompletionUtils.getCompletion(album.getTracks()));
			model.patch(Album.class, album);
		}

		pcs().firePropertyChange(ARTIST_UPDATE_END, false, true);
	}

	public void updatePlaylistStats(Playlist playlist) {

	}

	public void setPlaylistExtracted(Artist artist, boolean b) {
		// TODO Auto-generated method stub

	}

	public void sortPlaylist(Playlist at) {
		// TODO Auto-generated method stub

	}

	public void refreshLikedTracks() {
		// TODO Auto-generated method stub

	}

	public void playTrack(Track at) {
		// TODO Auto-generated method stub

	}

	public void moveToPreviouslyLiked(List<Track> tracks) {
		// TODO Auto-generated method stub

	}

	public void merge(List<Playlist> playlists, boolean b) {
		// TODO Auto-generated method stub

	}

	public void markTracksCompleted(List<Track> tracksForPlaylist) {
		markKnownAndUpdateStats(tracksForPlaylist);
	}

	public void inputPlaylist(String line) throws Exception {
		logger.fine("inputPlaylist: %s", line);
		loadPlaylists(List.of(Sanitizers.cleanUserInput(line)));
	}

	public void inputArtist(String text) throws Exception {
		loadArtists(List.of(Sanitizers.cleanUserInput(text)), true);

	}

	public void getRadio(List<Track> tracks) {
		// TODO Auto-generated method stub

	}

	public void extractTracks(Playlist playlist, List<Track> tracks) {
		// TODO Auto-generated method stub

	}

	public void explode(Playlist at, boolean b) {
		// TODO Auto-generated method stub

	}

	public Object deletePlaylist(String id, boolean b) {
		// TODO Auto-generated method stub
		return null;
	}

	public void createPlaylistForPlaylist(Playlist playlist) {
		var tracks = playlist.getTracks().stream().filter(t -> t.getTag() == Tags.NEW).distinct().toList();
		var trackIds = tracks.stream().map(t -> t.getId()).toList();
		String spId;
		try {
			spId = sp.createPlaylist("mn_" + playlist.getName(), true).getId();
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return;
		}
		try {
			sp.addItemsToPlaylist(spId, trackIds);
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return;
		}
		markTracksCompleted(tracks);
	}

	public void cleanPlaylists() throws Exception {
		SwingWorker<Void, Integer> worker = new SwingWorker<>() {

			@Override
			protected Void doInBackground() throws Exception {

				var playlists = sp.getCurrentUserPlaylists();
				Pcs.pcs().firePropertyChange(PLAYLISTS_LOAD_START, null, playlists.size());
				for (var playlist : playlists) {
					loadPlaylists(List.of(playlist.getId()));
					Pcs.pcs().firePropertyChange(PLAYLISTS_LOAD_END, null, true);
				}
				return null;
			}
		};

		worker.execute();
		if (true)
			return;

	}

	public void markArtistKnown(Artist artist) throws SQLException {
		markKnownAndUpdateStats(model.getTracksForArtist(artist));
	}

	public void cleanPlaylist(Playlist playlist) {
		var tracks = playlist.getTracks().stream().filter(t -> t.getTag() != Tags.NEW).toList();
		var tracksIds = tracks.stream().map(t -> t.getId()).toList();
		try {
			sp.removeItemsFromPlaylist(playlist.getId(), tracksIds);
		} catch (ParseException | SpotifyWebApiException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return;
		}
		try {
			loadPlaylists(List.of(playlist.getId()));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
