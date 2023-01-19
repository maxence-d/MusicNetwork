package com.mdelattre.music_network.controller;

public class Events {

	// Search
	public static final String USER_SEARCH_ID = "USER_SEARCH_ID";
	public static final String USER_SEARCH_ID_SUCCESS = "USER_SEARCH_ID_SUCCESS";
	public static final String NEW_ARTIST = "NEW_ARTIST";
	// Paths
	public static final String LOAD_CSS = "LOAD_CSS";
	public static final String SAVE_DB = "SAVE_DB";
	public static final String LOAD_DB = "LOAD_DB";
	// Close
	public static final String APP_CLOSING = "APP_CLOSING";
	// Savel/Load events
	public static final String WRITE_PATH_DB = "WRITE_PATH_DB";
	public static final String WRITE_PATH_CSS = "WRITE_PATH_CSS";
	public static final String LOAD_PATH_DB = "LOAD_PATH_DB";
	public static final String LOAD_PATH_CSS = "LOAD_PATH_CSS";
	public static final String CONTROLLER_INITIALIZED = "MODEL_LOADED";
	// Gui
	public static final String ARTIST_SELECTED = "ARTIST_SELECTED";
	public static final String ALBUM_SELECTED = "ALBUM_SELECTED";
	public static final String ALBUM_COMPLETED = "ALBUM_COMPLETED";
	public static final String TRACK_CHANGED = "TRACK_CHANGED";
	public static final String PLAY_ALBUM = "PLAY_ALBUM";
	public static final String PLAY_ALBUMS = "PLAY_ALBUMS";
	public static final String PLAY_TRACK = "PLAY_TRACK";
	public static final String PLAY_TRACKS = "PLAY_TRACKS";
	public static final String ALBUMS_SELECTED = "ALBUMS_SELECTED";
}
