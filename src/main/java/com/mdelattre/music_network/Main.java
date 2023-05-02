package com.mdelattre.music_network;

import java.awt.Color;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.JFrame;

import org.apache.hc.core5.http.ParseException;

import com.formdev.flatlaf.FlatDarkLaf;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.stmt.SelectArg;
import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.Security;
import com.mdelattre.music_network.controller.SpotifyService;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.ArtistTrack;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Track;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;

public class Main {
	static MadeLogger logger = MadeUtils.getLogger();

	static Model model = null;
	static Controller controller = null;

	static long start;

	public static long time() {
		return System.currentTimeMillis();
	}

	public static void main(String[] args) {

		FlatDarkLaf.setSystemColorGetter(name -> {
			return name.equals("accent") ? Color.decode("#1e6b06") : null;
		});
		FlatDarkLaf.setup();
		FlatDarkLaf.updateUI();

		try {
			model = new Model("MN_JPN", false);
			MainWindow view = new MainWindow(null);
			controller = new Controller(model);
			SpotifyService sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
					Security.ACCESS_TOKEN);
			controller.setSp(sp);
			controller.refreshFollowed();

			PropertyChangeSupport pcs = Pcs.pcs();
			pcs.firePropertyChange(Event.BackendReady, false, true);
			if (true) {
				view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
				view.setSize(800, 600);
				view.pack();
				view.setVisible(true);
			}

			if (true) {
				Dao<Track, String> daoTrack = model.getDao(Track.class);
				Dao<ArtistTrack, String> daoArtistTrack = model.getDao(ArtistTrack.class);

				model.getPlaylists().stream().filter(p -> p.getName().startsWith("mn_")).forEach(p -> {
					Set<String> duplicates = new TreeSet<String>();
					logger.info(p.getName());
					model.getTracksForPlaylist(p).forEach(t -> {
						try {
							// Get Artists
							List<Artist> artists = daoArtistTrack.queryForEq("track_id", t.getId()).stream()
									.map(aa -> aa.getArtist()).toList();
							// Find tracks with same name
							List<Track> candidates_t = daoTrack.queryForEq("name", new SelectArg(t.getName()));
							// Get artists for candidate
							Map<Track, List<Artist>> candidates = new HashMap<>();
							for (Track candidate_t : candidates_t) {
								try {
									candidates.put(candidate_t,
											daoArtistTrack.queryForEq("track_id", candidate_t.getId()).stream()
													.map(aa -> aa.getArtist()).toList());
								} catch (SQLException e) {
									e.printStackTrace();
								}
							}
							candidates.remove(t);

							// Get duplicates
							for (Entry<Track, List<Artist>> candidate : candidates.entrySet()) {
								// logger.info("Check %s", candidate.getKey().getName());
								if (candidate.getValue().equals(artists)) {
									logger.info("track %s %s has duplicate %s %s (artists %s %s)", t.getName(),
											t.getId(), candidate.getKey().getName(), candidate.getKey().getId(),
											artists, candidate.getValue());
									duplicates.add("spotify:track:" + t.getId());
									continue;
								}
							}
						} catch (SQLException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					});

					try {
						sp.addItemsToPlaylist("2CivwYUnkAh0asrD6bUUvL", new ArrayList<>(duplicates));
						sp.removeItemsFromPlaylist(p.getId(), new ArrayList<>(duplicates));
					} catch (ParseException | SpotifyWebApiException | IOException e) {
						e.printStackTrace();
					}
				});
			}

		} catch (Exception e) {
			logger.exception(e);
		}
		try {
			if (model != null)
				model.close();
		} catch (Exception e) {
			logger.exception(e);
		}
		logger.info("Terminated.");

	}

	public static Model model() {
		return model;
	}

	public static Controller controller() {
		return controller;
	}

	public static void setModel(Model model) {
		Main.model = model;
	}

}
