package com.MusicNetwork.reloaded;

import java.io.File;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import madeutils.MadeException;
import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.credentials.ClientCredentials;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.requests.authorization.client_credentials.ClientCredentialsRequest;
import se.michaelthelin.spotify.requests.data.artists.GetArtistRequest;

public class MNKernel {
	static MadeLogger logger = MadeUtils.getLogger();

	public MNKernel() {
		if (new File(MNOptions.pathFileEdges).exists() == false) {
			MadeUtils.writeFile(MNOptions.pathFileEdges, "source;destination(0..*)\n");
		}
		if (new File(MNOptions.pathFileArtists).exists() == false) {
			MadeUtils.writeFile(MNOptions.pathFileArtists, "id;name;source_name;listeners;tags;url;duplicates(0..*)\n");
		}
		if (new File(MNOptions.pathFileSources).exists() == false) {
			MadeUtils.writeFile(MNOptions.pathFileSources, "name;url\n");
		}
		if (new File(MNOptions.pathFileAlbums).exists() == false) {
			MadeUtils.writeFile(MNOptions.pathFileAlbums, "artist;albums(0..*)\n");
		}
	}

	Integer pending;

	public void loadNewArtistSpotify(String spId) {
		logger.info("%s:%s", "loadNewArtistSpotify", spId);

		String client_id = "b0aa71242271476fb9f5ed7800fc36b3";
		String client_secret = "5ee4aec690974ee4b53517802fb57423";

		SpotifyApi spotifyApi = new SpotifyApi.Builder().setClientId(client_id).setClientSecret(client_secret).build();
		final ClientCredentialsRequest clientCredentialsRequest = spotifyApi.clientCredentials().build();

		try {
			final ClientCredentials clientCredentials = clientCredentialsRequest.execute();
			spotifyApi.setAccessToken(clientCredentials.getAccessToken());
			logger.info("Expires in: " + clientCredentials.getExpiresIn());
			GetArtistRequest getArtistRequest = spotifyApi.getArtist("17MHlwdSz1PIXcfsqaLflw").build();
			final Artist artist = getArtistRequest.execute();
			logger.info("Name: %s", artist.getName());
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}

	}

	public void loadNewArtist(String url) {
		Set<String> urls = new TreeSet<>();
		urls.add(url);
		loadNewArtists(urls);
	}

	public void loadNewArtists(Set<String> urls) {

		// load full sources
		logger.info("Loading sources (%d)", urls.size());

		pending = urls.size();
		ExecutorService pool = Executors.newFixedThreadPool(10);
		for (String url : urls) {
			if (url.isBlank())
				continue;
			pool.execute(new Runnable() {
				@Override
				public void run() {
					synchronized (pending) {
						// logger.info("%d", pending);
						pending--;
					}
					MNArtist artist = MNArtistFactory.getArtist(url);
					if (artist.load(true) == false) {
						MNArtistFactory.removeArtist(artist);
					}
				}
			});
		}
		pool.shutdown();
		try {
			pool.awaitTermination(2, TimeUnit.MINUTES);
		} catch (InterruptedException e) {
			logger.exception(e);
		}

		// load partial
		pending = MNArtistFactory.getAllArtists().size();
		logger.info("Loading partial (%s)", pending);
		pool = Executors.newFixedThreadPool(10);
		for (MNArtist artist : MNArtistFactory.getAllArtists()) {
			if (artist.getState() == EnumArtistState.INITIAL) {
				pool.execute(new Runnable() {

					@Override
					public void run() {

						synchronized (pending) {
							// logger.info("%d", pending--);
						}
						artist.load(false);
					}
				});
			} else {
				synchronized (pending) {
					// logger.info("%d", pending--);
				}
			}
		}
		pool.shutdown();
		try {
			pool.awaitTermination(2, TimeUnit.MINUTES);
		} catch (

		InterruptedException e) {
			logger.exception(e);
		}
	}

	public void loadSources() {
		Set<String> lines = new TreeSet<>(MadeUtils.readFile(new File(MNOptions.pathFileSources)));
		for (Iterator<String> iterator = lines.iterator(); iterator.hasNext();) {
			String string = (String) iterator.next();
			if (string.isBlank()) {
				iterator.remove();
			}
		}
		Set<String> urls = new TreeSet<>();
		for (String line : lines) {
			urls.add(MNArtistFactory.getUrlForSource(line));
		}
		loadNewArtists(urls);
		// replace sources
		MadeUtils.writeFile(MNOptions.pathFileSources, lines);
	}

	public void loadCSV() {
		MNArtistFactory.loadArtists();
		MNArtistFactory.loadEdges();
	}

	public void writeOutput() {
		MNArtistFactory.writeArtists();
		MNArtistFactory.writeEdges();
	}

}
