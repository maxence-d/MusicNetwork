package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.Main.model;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.stmt.SelectArg;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.ArtistTrack;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
/*
public class DuplicateUtils {
	static MadeLogger logger = MadeUtils.getLogger();

	public enum Duplicate {
		NO_DUP, // No duplicates
		UNKNOWN_DUP, // There are duplicates, all of which are unknown
		KNOWN_DUP // There are duplicates, at least one of which is known
	}

	public static Set<Track> getDuplicateState(Track track) {
		Model model = model();
		Dao<Track, String> daoTrack = model.getDao(Track.class);
		Dao<ArtistTrack, String> daoArtistTrack = model.getDao(ArtistTrack.class);
		Set<Track> duplicates = new HashSet<Track>();

		try {
			// Get Artists
			List<Artist> artists = daoArtistTrack.queryForEq("track_id", track.getId()).stream()
					.map(aa -> aa.getArtist()).toList();

			// Find tracks with same name
			List<Track> candidates_t = daoTrack.queryForEq("name", new SelectArg(track.getName()));

			// Get artists for candidate
			Map<Track, List<Artist>> candidates = new HashMap<>();
			for (Track candidate_t : candidates_t) {
				try {
					candidates.put(candidate_t, daoArtistTrack.queryForEq("track_id", candidate_t.getId()).stream()
							.map(aa -> aa.getArtist()).toList());
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}

			// Get duplicates
			for (Entry<Track, List<Artist>> candidate : candidates.entrySet()) {
				if (candidate.getValue().equals(artists)) {
					duplicates.add(candidate.getKey());
					continue;
				}
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return duplicates;
	}
}
*/
