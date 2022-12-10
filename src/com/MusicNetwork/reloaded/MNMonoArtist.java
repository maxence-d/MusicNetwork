package com.MusicNetwork.reloaded;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MNMonoArtist {
	static MadeLogger logger = MadeUtils.getLogger();
	List<ArtistLastFm> artists = new ArrayList<>();

	public MNMonoArtist(ArtistLastFm artist) {
		this.artists.add(artist);
	}

	public void addArtist(ArtistLastFm artist) {
		this.artists.add(artist);
	}

	public String getName() {
		return artists.get(0).getName();
	}

	public String getUidAsStr() {
		return artists.get(0).getUidAsStr();
	}

	public Set<EnumArtistTag> getAllTags() {
		return artists.get(0).getAllTags();
	}

	public void dump() {
		logger.info("Dumping mono-artist %s ...", getName());
		for (ArtistLastFm artist : artists) {
			logger.info("%s %s (%s)", artist.getUidAsStr(), artist.getName(), artist.getUrl());
		}
		logger.info("Dump finished");
	}

	public EnumArtistState getState() {
		return artists.get(0).getState();
	}

}
