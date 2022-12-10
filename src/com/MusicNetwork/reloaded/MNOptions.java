package com.MusicNetwork.reloaded;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MNOptions {
	MadeLogger logger = MadeUtils.getLogger();

	public static String pathCss;

	public static String pathBasePath = "";
	public static String pathDirDb = pathBasePath + "./db/";
	public static String pathFileArtists = pathDirDb + "Artists.txt";
	public static String pathFileAlbums = pathDirDb + "Albums.txt";
	public static String pathFileEdges = pathDirDb + "Edges.txt";
	public static String pathFileSources = pathDirDb + "Sources.txt";
	public static String pathFileDuplicates = pathDirDb + "Duplicates.txt";

	public static void setBasePath(String path) {
		pathBasePath = path;
		pathDirDb = pathBasePath + "./db/";
		pathFileArtists = pathDirDb + "Artists.txt";
		pathFileAlbums = pathDirDb + "Albums.txt";
		pathFileEdges = pathDirDb + "Edges.txt";
		pathFileSources = pathDirDb + "Sources.txt";
		pathFileDuplicates = pathDirDb + "Duplicates.txt";
	}
}
