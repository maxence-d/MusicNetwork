package com.mdelattre.music_network.legacy;

import java.util.Arrays;

import com.mdelattre.music_network.controller.Tags;

import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class TagUtils {

	private static LegacyModel model = null;

	public static void setModel(LegacyModel model) {
		TagUtils.model = model;
	}

	public static Tags getTagForTrack(TrackSimplified track) {
		if (track == null) {
			return Tags.NA;
		} else if (model.tags.get(track) == null) {
			model.tags.put(track, Tags.NEW);
		} else if (model.tags.get(track) == Tags.NEW) {
			boolean hasIgnored = Arrays.stream(track.getArtists())
					.filter(artist -> model.ignoredArtists.contains(model.artists.get(artist.getId())) == false)
					.toList().isEmpty() == true;
			if (hasIgnored) {
				model.tags.put(track, Tags.IGNORED);
			}
		}
		return model.tags.get(track);
	}

	public static void rotateTag(TrackSimplified track, boolean direction) {
		Tags tag = getTagForTrack(track);
		switch (tag) {
		case NEW:
			if (direction)
				model.tags.put(track, Tags.KNOW);
			else
				model.tags.put(track, Tags.DISLIKE);
			break;
		case KNOW:
			if (direction)
				model.tags.put(track, Tags.LIKE);
			else
				model.tags.put(track, Tags.NEW);
			break;
		case LIKE:
			if (direction)
				model.tags.put(track, Tags.DISLIKE);
			else
				model.tags.put(track, Tags.KNOW);
			break;
		case DISLIKE:
			if (direction)
				model.tags.put(track, Tags.NEW);
			else
				model.tags.put(track, Tags.LIKE);
			break;
		}
	}

}
