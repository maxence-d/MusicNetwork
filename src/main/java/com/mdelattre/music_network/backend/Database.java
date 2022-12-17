package com.mdelattre.music_network.backend;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;

import com.mdelattre.music_network.model.Artist;

public class Database implements Serializable {
	final Map<String, Artist> artists = new TreeMap<>();
}