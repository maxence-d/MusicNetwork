package com.mdelattre.music_network;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class TestParseDiscoveredOn {
	MadeLogger logger = MadeUtils.getLogger();

	public static void main(String[] args) {
		var test = new TestParseDiscoveredOn();
		test.run();
	}

	private void run() {
		Document doc = null;
		try {
			doc = Jsoup.parse(new File("d:\\out.html"), "utf-8");
		} catch (IOException e) {
			logger.exception(e);
		}
		Elements links = doc.select("a[href]");
		List<Element> links_filtered = links.stream().filter(link -> link.attr("href").contains("playlist")).toList();
		logger.dump(links_filtered);
	}

}
