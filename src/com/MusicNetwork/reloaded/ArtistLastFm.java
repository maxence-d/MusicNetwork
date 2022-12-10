package com.MusicNetwork.reloaded;

import java.net.URL;
import java.util.Set;
import java.util.TreeSet;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class ArtistLastFm {
	static MadeLogger logger = MadeUtils.getLogger();

	private Set<EnumArtistTag> allTags = new TreeSet<>();
	private EnumArtistState state;
	private String url;
	private String name;
	private float listeners;

	private int uid;
	private int monouid;

	public ArtistLastFm(String url, int uid) {
		super();
		this.url = url;
		this.uid = uid;
		this.monouid = uid;
		state = EnumArtistState.INITIAL;
	}

	public synchronized boolean load(boolean getEdges) {
		if (state == EnumArtistState.FULL) {
			return true;
		}
		if ((state == EnumArtistState.PARTIAL) && (getEdges == false)) {
			return true;
		}

		Document document = null;
		try {
			document = Jsoup.parse(new URL(url), (int) 30e3);
		} catch (Exception e) {
			allTags.add(EnumArtistTag.INVALID_URL);
			logger.warning("Could not Jsoup.parse %s", url);
			// logger.exception(e);
			return false;
		}

		if (document.text().contains("404 - Page Not Found")) {
			allTags.add(EnumArtistTag.INVALID_URL);
			return false;
		}

		this.name = document.select(".header-new-title").first().text().replaceAll(";", " ");

		String rawListeners = document.select("abbr.intabbr.js-abbreviated-counter").first().text();
		rawListeners = rawListeners.replace(",", "");
		rawListeners = rawListeners.replace("K", "e3");
		rawListeners = rawListeners.replace("M", "e6");
		this.listeners = Float.parseFloat(rawListeners);

		state = EnumArtistState.PARTIAL;
		if (getEdges) {
			Elements allSimilarArtists = document.select("h3.catalogue-overview-similar-artists-full-width-item-name");

			for (Element allSimilarArtist : allSimilarArtists) {
				String urlEdge = "https://www.last.fm" + allSimilarArtist.select("a[href]").attr("href");
				if (urlEdge.equals(this.url)) {
					continue;
				}
				ArtistLastFm otherArtist = MNArtistFactory.getArtist(urlEdge);
				MNArtistFactory.addEdge(this, otherArtist);
			}
			state = EnumArtistState.FULL;
		}

		return true;

	}

	public String getUrl() {
		return url;
	}

	public Set<EnumArtistTag> getAllTags() {
		return allTags;
	}

	public String getName() {
		return name;
	}

	public float getListeners() {
		return listeners;
	}

	public int getUid() {
		return uid;
	}

	public String getUidAsStr() {
		return "" + uid;
	}

	public void setUid(int uid) {
		this.uid = uid;
	}

	public EnumArtistState getState() {
		return state;
	}

	public void loadCsv(String[] splits) {
		this.uid = Integer.parseInt(splits[0]);
		this.monouid = Integer.parseInt(splits[1]);
		this.name = splits[2];
		this.listeners = Float.parseFloat(splits[3]);
		for (String s : splits[4].split(":")) {
			if (s.isBlank() == false) {
				allTags.add(EnumArtistTag.valueOf(s));
			}
		}
		this.state = EnumArtistState.valueOf(splits[5]);
	}

	public int getMonouid() {
		return monouid;
	}

}
