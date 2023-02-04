package com.mdelattre.music_network.controller;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import org.apache.commons.io.FileUtils;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class ImageService {
	static MadeLogger logger = MadeUtils.getLogger();
	Map<URL, ImageIcon> cache = Collections.synchronizedMap(new HashMap<>());
	private ExecutorService executor = Executors.newSingleThreadExecutor();

	private static ImageService INSTANCE;
	File pathHome = new File(FileUtils.getUserDirectory(), "MusicNetwork/.cache/");
	private final String spBaseUrl = "https://i.scdn.co/image/";

	public ImageService() {
		if (pathHome.exists() == false) {
			pathHome.mkdirs();
			logger.info("Created %s", pathHome.toString());
		}
		List<Path> imgs = MadeUtils.getAllFilesInDir(pathHome.getPath());
		imgs.forEach(img -> {

			ImageIcon imgIcom = readImage(img.toString());
			try {
				cache.put(new URL(spBaseUrl + img.getFileName()), imgIcom);
			} catch (MalformedURLException e) {
				logger.exception(e);
			}
		});
		createGray();
		logger.info("Loadded %d images from cache", cache.size());
	}

	private void createGray() {
		BufferedImage image = new BufferedImage(160, 160, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = image.createGraphics();

		graphics.setPaint(new Color(0, 0, 0));
		graphics.fillRect(0, 0, image.getWidth(), image.getHeight());

		ImageIcon imageIcon = new ImageIcon(image);
		cache.put(null, imageIcon);
	}

	/**
	 * Singleton class
	 * 
	 * @return
	 */
	public static ImageService getInstance() {

		if (INSTANCE == null) {
			INSTANCE = new ImageService();
		}
		return INSTANCE;
	}

	public ImageIcon getImage(URL url) {
		return cache.getOrDefault(url, null);
	}

	public Future<ImageIcon> loadImage(URL url) {
		logger.info("Loading %s from the web...", url.toString());
		return executor.submit(() -> {
			if (cache.containsKey(url) == false) {
				cache.put(url, null);
				try {
					cache.put(url,
							new ImageIcon(ImageIO.read(url).getScaledInstance(160, 160, java.awt.Image.SCALE_SMOOTH)));
					writeImage(cache.get(url),
							pathHome.toString() + url.toString().substring(url.toString().lastIndexOf("/")));
				} catch (IOException e) {
					logger.exception(e);
				}
			}
			return getImage(url);
		});

	}

	private void writeImage(ImageIcon imageIcon, String path) {
		Image image = imageIcon.getImage();
		RenderedImage rendered = null;
		if (image instanceof RenderedImage) {
			rendered = (RenderedImage) image;
		} else {
			BufferedImage buffered = new BufferedImage(imageIcon.getIconWidth(), imageIcon.getIconHeight(),
					BufferedImage.TYPE_INT_RGB);
			Graphics2D g = buffered.createGraphics();
			g.drawImage(image, 0, 0, null);
			g.dispose();
			rendered = buffered;
		}
		try {
			if ((new File(path)).exists()) {
				logger.severe("File exists: %s", path);
			} else {
				ImageIO.write(rendered, "JPEG", new File(path));
			}
		} catch (IOException e) {
			logger.exception(e);
		}
	}

	private ImageIcon readImage(String path) {
		Image image = null;
		try {
			// Read from a file
			File file = new File(path);
			image = ImageIO.read(file);

			// Read from an input stream
			InputStream is = new BufferedInputStream(new FileInputStream("image.jpg"));
			image = ImageIO.read(is);

		} catch (IOException e) {
		}
		return new ImageIcon(image);
	}
}
