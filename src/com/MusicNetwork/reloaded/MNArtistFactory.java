package com.MusicNetwork.reloaded;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.MusicNetwork.reloaded.model.MnArtistLastFm;

import madeutils.HashBag;
import madeutils.MadeException;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MNArtistFactory {

	static MadeLogger logger = MadeUtils.getLogger();

	private static Object mutex = new Object();

	private static Map<String, MNMonoArtist> allMonoArtists = Collections.synchronizedMap(new HashMap<>());
	private static Map<String, MnArtistLastFm> allArtistByUrl = Collections
			.synchronizedMap(new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
	private static Map<String, MnArtistLastFm> allArtistByUid = Collections.synchronizedMap(new TreeMap<>());
	private static Set<String> loadingArtists = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

	private static HashBag<MnArtistLastFm, MnArtistLastFm> allEdges = new HashBag<MnArtistLastFm, MnArtistLastFm>();

	public static MnArtistLastFm getArtist(String url) {

		if (allArtistByUrl.containsKey(url)) {
			return allArtistByUrl.get(url);
		}

		if (requestLoad(url)) {
			synchronized (mutex) {
				MnArtistLastFm artist = new MnArtistLastFm("" + allArtistByUrl.size());
				allArtistByUrl.put(url, artist);
				allArtistByUid.put(artist.getUid(), artist);
				allMonoArtists.put(url, new MNMonoArtist(artist));
			}
		} else {
			while (allArtistByUrl.containsKey(url) == false) {
				try {
					Thread.sleep(10);
				} catch (InterruptedException e) {
					logger.exception(e);
				}
			}
		}
		return allArtistByUrl.get(url);
	}

	private static synchronized boolean requestLoad(String url) {
		if (loadingArtists.contains(url) == false) {
			loadingArtists.add(url);
			return true;
		}
		return false;
	}

	public static void addEdge(MnArtistLastFm artist, MnArtistLastFm otherArtist) {
		allEdges.add(artist, otherArtist);
	}

	public static String getUrlForSource(String name) {
		String url;
		try {
			name = name.replace(" ", "+");
			url = "https://www.last.fm/music/" + URLEncoder.encode(name, "UTF-8");
			return url.replaceAll("%2B", "+");
		} catch (UnsupportedEncodingException e1) {
			logger.exception(e1);
			throw new MadeException("Crash");
		}
	}

	public static Map<String, MNMonoArtist> getAllMonoArtists() {
		return allMonoArtists;
	}

	public static HashBag<MnArtistLastFm, MnArtistLastFm> getAllEdges() {
		return allEdges;
	}

	public static Collection<MnArtistLastFm> getAllArtists() {
		return allArtistByUrl.values();
	}

	public static void loadArtists() {
		logger.info("loadArtists");
		List<String> lines = MadeUtils.readFile(new File(MNOptions.pathFileArtists));
		lines.remove(0); // remove csv header

		for (String line : lines) {
			String[] splits = line.split(";");
			MnArtistLastFm artist = MNArtistFactory.getArtist(splits[6]);
			artist.loadCsv(splits);
		}

		for (MnArtistLastFm artist : allArtistByUrl.values()) {
			allArtistByUid.put(artist.getUid(), artist);
		}
		for (MnArtistLastFm artist : allArtistByUrl.values()) {
			if (artist.getUid() != artist.getMonouid()) {
				allMonoArtists.put(artist.getUrl(),
						allMonoArtists.get(allArtistByUid.get(artist.getMonouid()).getUrl()));
			}
		}
	}

	public static void loadEdges() {
		logger.info("loadEdges");
		List<String> lines = MadeUtils.readFile(new File(MNOptions.pathFileEdges));
		lines.remove(0); // remove csv header

		for (String line : lines) {
			String[] splits = line.split(";");

			MnArtistLastFm startArtist = allArtistByUid.get(Integer.parseInt(splits[0]));

			if (startArtist == null) {
				logger.warning("Artist does not exist! Id %s", line);
				continue;
			}

			String[] edges = splits[1].split(":");
			for (String edge : edges) {
				allEdges.add(startArtist, allArtistByUid.get(Integer.parseInt(edge)));
			}
		}
	}

	public static void writeEdges() {
		logger.info("writeEdges");
		StringBuilder sb = new StringBuilder();
		sb.append("source;destination(0..*)\n");
		for (MnArtistLastFm value : MNArtistFactory.getAllArtists()) {
			String s = "";

			if (MNArtistFactory.getAllEdges().get(value) != null) {
				for (MnArtistLastFm artist : MNArtistFactory.getAllEdges().get(value)) {
					s = s + artist.getUid() + ":";
				}
				s = MadeUtils.removeLastCharIf(s, ":");

				sb.append(String.format("%s;%s\n", value.getUid(), s));
			}
		}
		MadeUtils.writeFile(MNOptions.pathFileEdges, sb.toString());
	}

	public static void writeArtists() {
		logger.info("writeArtists");
		StringBuilder sb = new StringBuilder();
		sb.append("id;monoid;name;listeners;tags;state;url\n");
		for (MnArtistLastFm value : MNArtistFactory.getAllArtists()) {
			String tags = "";
			for (EnumArtistTag allTag : value.getAllTags()) {
				tags += allTag.toString() + ":";
			}
			tags = MadeUtils.removeLastCharIf(tags, ":");

			sb.append(String.format("%s;%s;%s;%s;%s;%s;%s\n", value.getUid(),
					allMonoArtists.get(value.getUrl()).getUidAsStr(), value.getName(), value.getListeners(), tags,
					value.getState().toString(), value.getUrl()));
		}
		MadeUtils.writeFile(MNOptions.pathFileArtists, sb.toString());
	}

	public static void removeArtist(MnArtistLastFm artist) {

		allMonoArtists.remove(artist.getUrl());
		allArtistByUrl.remove(artist.getUrl());
		allArtistByUid.remove(artist.getUid());
		allEdges.remove(artist);

	}

	public static MnArtistLastFm getArtistWithUid(String id) {
		return allArtistByUid.get(Integer.parseInt(id));
	}

	public static void mergeArtists(MnArtistLastFm mnArtist, List<MnArtistLastFm> newArtists) {
		MNMonoArtist monoArtist = allMonoArtists.get(mnArtist.getUrl());
		for (MnArtistLastFm artist : newArtists) {
			monoArtist.addArtist(artist);
			allMonoArtists.put(artist.getUrl(), monoArtist);
		}

	}
}
