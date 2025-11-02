package com.mdelattre.music_network.view.artist;

import static com.mdelattre.music_network.controller.ControllerEvents.ALBUMS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ALBUMS_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.PLAYLISTS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.PLAYLISTS_LOAD_START;

import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.ProgressMonitor;
import javax.swing.SwingWorker;

import org.apache.hc.core5.http.ParseException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.mdelattre.music_network.Main;
import com.mdelattre.music_network.controller.Pcs;

import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;

public class ArtistPopupMenu extends JPopupMenu implements PropertyChangeListener {
	private PropertyChangeSupport pcs = Pcs.pcs();
	private ArtistTable artistTable;

	// Progress monitor
	private ArtistPopupMenu this_;
	private int progressArtist = 0;
	private int progressAlbum = 0;
	private int progressPlaylist = 0;
	private ProgressMonitor artistMonitor = new ProgressMonitor(null, "Loading artists...", "", 0, 100);
	private ProgressMonitor albumMonitor = new ProgressMonitor(null, "Loading albums...", "", 0, 100);
	private ProgressMonitor playlistMonitor = new ProgressMonitor(null, "Loading playlists...", "", 0, 100);

	public ArtistPopupMenu(ArtistTable table) {
		final JPopupMenu popupMenu = this;
		this.this_ = this;
		this.artistTable = table;

		JMenuItem completeMenu = new JMenuItem("Load artist");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				loadArtist(false);
			}
		});
		popupMenu.add(completeMenu);

		JMenuItem loadForce = new JMenuItem("Load artist (force)");
		loadForce.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				loadArtist(true);
			}
		});
		popupMenu.add(loadForce);

		JMenuItem createPlaylist = new JMenuItem("Create playlist & mark as completed");
		createPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var artist : table.getSelected()) {
					try {
						Main.controller().createPlaylistForArtist(artist, false, false);
					} catch (ParseException | SpotifyWebApiException | SQLException | IOException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(createPlaylist);

		JMenuItem createPlaylistFiltered = new JMenuItem("Create playlist & mark as completed (only new)");
		createPlaylistFiltered.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var artist : table.getSelected()) {
					try {
						Main.controller().createPlaylistForArtist(artist, true, false);
					} catch (ParseException | SpotifyWebApiException | SQLException | IOException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(createPlaylistFiltered);

		JMenuItem createPlaylistFilteredAuthoring = new JMenuItem(
				"Create playlist & mark as completed (only new & authoring)");
		createPlaylistFilteredAuthoring.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var artist : table.getSelected()) {
					try {
						Main.controller().createPlaylistForArtist(artist, true, true);
					} catch (ParseException | SpotifyWebApiException | SQLException | IOException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(createPlaylistFilteredAuthoring);

		JMenuItem createTopTracksPlaylist = new JMenuItem("Create top tracks playlist & mark completed");
		createTopTracksPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var artist : table.getSelected()) {
					try {
						Main.controller().createTopTracksPlaylist(artist);
					} catch (Exception e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(createTopTracksPlaylist);

		JMenuItem markCompleted = new JMenuItem("Mark completed");
		markCompleted.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var artist : table.getSelected()) {
					try {
						Main.controller().markArtistKnown(artist);
					} catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(markCompleted);

		JMenuItem openArtistUrl = new JMenuItem("Open artist URL");
		openArtistUrl.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var artist : table.getSelected()) {
					Desktop desktop = java.awt.Desktop.getDesktop();
					try {
						desktop.browse(new URI(String.format("https://open.spotify.com/artist/%s", artist.getId())));
					} catch (IOException | URISyntaxException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(openArtistUrl);

		JMenuItem extractPlaylists = new JMenuItem("Extract playlists");
		extractPlaylists.addActionListener(new ActionListener() {

			@SuppressWarnings("deprecation")
			@Override
			public void actionPerformed(ActionEvent e) {
				var artist = table.getSelected().iterator().next();
				ChromeOptions options = new ChromeOptions();
				options.addArguments("--remote-allow-origins=*");
				System.setProperty("webdriver.chrome.driver", "c:\\chromedriver.exe");
				WebDriver driver = new ChromeDriver(options);
				driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
				driver.manage().window().maximize();
				driver.get("https://open.spotify.com/artist/" + artist.getId() + "/discovered-on");
				try {
					Thread.sleep(2000);
				} catch (InterruptedException ex) {
					// TODO Auto-generated catch block
					ex.printStackTrace();
				}

				var doc = Jsoup.parse(driver.getPageSource());
				Elements links = doc.select("a[href]");
				List<Element> links_filtered = links.stream().filter(link -> link.attr("href").contains("playlist"))
						.toList();
				driver.close();

				var playlists = links_filtered.stream().map(link -> {
					return link.attr("href").replaceAll("/playlist/", "");
				}).collect(Collectors.toSet());

				class Task extends SwingWorker<Void, Void> {
					@Override
					public Void doInBackground() {
						int i = 0;
						for (var playlist : playlists) {
							try {
								Main.controller().loadPlaylist(playlist);
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
							setProgress(++i);
						}
						return null;
					}

					@Override
					public void done() {
						Main.controller().setPlaylistExtracted(artist, true);
					}
				}

				artistMonitor.setProgress(0);
				artistMonitor.setMaximum(playlists.size());

				Task task = new Task();
				task.addPropertyChangeListener(this_);
				task.execute();
			}

		});
		popupMenu.add(extractPlaylists);

		pcs.addPropertyChangeListener(this);
	}

	private void loadArtist(boolean force) {

		final List<String> ids = artistTable.getSelected().stream().map(a -> a.getId()).toList();
		class Task extends SwingWorker<Void, Void> {
			@Override
			public Void doInBackground() {
				try {
					Main.controller().loadArtists(ids, force);
				} catch (Exception e) {
					e.printStackTrace();
				}
				return null;
			}

			@Override
			public void done() {

			}
		}

		Task task = new Task();
		task.addPropertyChangeListener(this);
		task.execute();
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		final String name = evt.getPropertyName();
		switch (name) {
		case ARTIST_LOAD_START:
			progressArtist = 0;
			artistMonitor.setMaximum((int) evt.getNewValue());
			break;
		case ARTIST_LOAD_END:
			artistMonitor.setProgress(++progressArtist);
			var artistNote = String.format("Loading artist...(%d/%d)", progressArtist, artistMonitor.getMaximum());
			artistMonitor.setNote(artistNote);
			break;
		case ALBUMS_LOAD_START:
			progressAlbum = 0;
			albumMonitor.setMaximum((int) evt.getNewValue());
			break;
		case ALBUMS_LOAD_END:
			albumMonitor.setProgress(++progressAlbum);
			var albumNote = String.format("Loading album...(%d/%d)", progressAlbum, albumMonitor.getMaximum());
			albumMonitor.setNote(albumNote);
			break;
		case PLAYLISTS_LOAD_START:
			progressPlaylist = 0;
			playlistMonitor.setMaximum((int) evt.getNewValue());
			break;
		case PLAYLISTS_LOAD_END:
			playlistMonitor.setProgress(++progressPlaylist);
			var playlistNote = String.format("Loading album...(%d/%d)", progressPlaylist, albumMonitor.getMaximum());
			playlistMonitor.setNote(playlistNote);
			break;

		}
	}

}
