package com.MusicNetwork.reloaded.model;

import java.util.Set;
import java.util.TreeSet;

import com.MusicNetwork.reloaded.EnumArtistState;
import com.MusicNetwork.reloaded.EnumArtistTag;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public abstract class MnArtist {

	static MadeLogger logger = MadeUtils.getLogger();

	final private String uid;
	final private String monouid;

	private Set<EnumArtistTag> allTags = new TreeSet<>();
	private EnumArtistState state;

	protected String name;
	protected float listeners;
	protected String url;

	public MnArtist(String uid) {
		super();
		this.uid = uid;
		this.monouid = uid;
		state = EnumArtistState.INITIAL;
	}

	public final Set<EnumArtistTag> getAllTags() {
		return allTags;
	}

	public final String getName() {
		return name;
	}

	public final float getListeners() {
		return listeners;
	}

	public final String getUid() {
		return uid;
	}

	public final EnumArtistState getState() {
		return state;
	}

	public final String getMonouid() {
		return monouid;
	}

	public String getUrl() {
		return url;
	}

}
