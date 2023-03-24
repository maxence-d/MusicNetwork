package com.mdelattre.music_network.legacy;

import com.mdelattre.music_network.controller.Completion;
import com.mdelattre.music_network.controller.Tags;

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class CompletionUtils {

	private static LegacyModel model = null;

	public static void setModel(LegacyModel model) {
		CompletionUtils.model = model;
	}

	public static Completion getPlaylistCompletion(Playlist playlist) {
		int listened = 0;
		int total = 0;
		if (model.playlistTracks.get(playlist) != null)
			for (PlaylistTrack playlistTrack : model.playlistTracks.get(playlist)) {
				if (playlistTrack.getTrack() != null) {
					TrackSimplified trackSimplified = model.tracks.getOrDefault(playlistTrack.getTrack().getId(), null);
					if ((trackSimplified != null) && (TagUtils.getTagForTrack(trackSimplified) != Tags.NEW)) {
						listened += 1;
					}
				}
				total += 1;
			}
		return new Completion(total, listened);
	}

	public static Completion getArtistCompletion(Artist artist) {
		int listened = 0;
		int total = 0;
		if (model.albumsByArtist.get(artist) != null)
			for (Album album : model.albumsByArtist.get(artist)) {
				for (TrackSimplified track : album.getTracks().getItems()) {
					if (TagUtils.getTagForTrack(track) != Tags.NEW) {
						listened += 1;
					}
					total += 1;
				}
			}
		return new Completion(total, listened);
	}

	public static Completion getAlbumCompletion(Album album) {
		int listened = 0;
		int total = 0;
		if (album.getTracks() != null)
			for (TrackSimplified track : album.getTracks().getItems()) {
				if (TagUtils.getTagForTrack(track) != Tags.NEW) {
					listened += 1;
				}
				total += 1;
			}
		return new Completion(total, listened);
	}

}
