package com.mdelattre.music_network.view.artist;

import static com.mdelattre.music_network.controller.ControllerEvents.*;

import java.awt.Desktop;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ProgressMonitor;
import javax.swing.RowFilter;
import javax.swing.SwingWorker;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;

import org.apache.hc.core5.http.ParseException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.mdelattre.music_network.Main;
import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.view.GuiEvents;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;

public class ArtistTable extends JTable implements PropertyChangeListener {

	MadeLogger logger = MadeUtils.getLogger();
	private ArtistsViewModel artistTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private boolean hideUnknown;
	private boolean hideComplete;
	private boolean followedOnly;
	ProgressMonitor artistMonitor = new ProgressMonitor(null, "Loading artists...", "", 0, 100);
	ProgressMonitor albumMonitor = new ProgressMonitor(null, "Loading albums...", "", 0, 100);

	int progressArtist = 0;
	int progressAlbum = 0;

	public ArtistTable() {
		var this_ = this;
		artistTableModel = new ArtistsViewModel();

		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					if (getSelectedRowCount() <= 0) {
						pcs.firePropertyChange(GuiEvents.ARTIST_SELECTED, null, null);
					} else if (getSelectedRowCount() == 1) {
						Artist artist = artistTableModel.getAt(convertRowIndexToModel(getSelectedRow()));
						pcs.firePropertyChange(GuiEvents.ARTIST_SELECTED, null, artist);
					} else if (getSelectedRowCount() > 1) {
						List<Artist> artists = Arrays.stream(getSelectedRows()).boxed()
								.map(row -> artistTableModel.getAt(convertRowIndexToModel(row))).toList();
						pcs.firePropertyChange(GuiEvents.ARTISTS_SELECTED, null, artists);
					}
				}
				return;
			}
		});
		setModel(artistTableModel);
		setAutoCreateRowSorter(true);
		setFillsViewportHeight(true);
		getTableHeader().setReorderingAllowed(false);

		final JPopupMenu popupMenu = new JPopupMenu();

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

		/*
		 * JMenuItem getTopTracksMenu = new JMenuItem("Get top tracks");
		 * getTopTracksMenu.addActionListener(new ActionListener() {
		 * 
		 * @Override public void actionPerformed(ActionEvent e) {
		 * pcs.firePropertyChange(LegacyEvents.ARTIST_GET_TOP_TRACKS, null,
		 * artistTableModel.getAt(convertRowIndexToModel(getSelectedRow()))); } });
		 * popupMenu.add(getTopTracksMenu);
		 */
		JMenuItem createPlaylist = new JMenuItem("Create playlist & mark as completed");
		createPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (int row : getSelectedRows()) {
					try {
						Main.controller().createPlaylistForArtist(artistTableModel.getAt(convertRowIndexToModel(row)),
								false);
					} catch (ParseException | SpotifyWebApiException | SQLException | IOException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}

			}
		});
		popupMenu.add(createPlaylist);

		JMenuItem createPlaylistFiltered = new JMenuItem("Create playlist & mark as completed (only not known)");
		createPlaylistFiltered.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (int row : getSelectedRows()) {
					try {
						Main.controller().createPlaylistForArtist(artistTableModel.getAt(convertRowIndexToModel(row)),
								true);
					} catch (ParseException | SpotifyWebApiException | SQLException | IOException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(createPlaylistFiltered);

		JMenuItem openArtistUrl = new JMenuItem("Open artist URL");
		openArtistUrl.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Artist artist = artistTableModel.getAt(convertRowIndexToModel(getSelectedRow()));
				Desktop desktop = java.awt.Desktop.getDesktop();
				try {
					desktop.browse(new URI(String.format("https://open.spotify.com/artist/%s", artist.getId())));
				} catch (IOException | URISyntaxException e1) {
					logger.exception(e1);
				}
			}
		});
		popupMenu.add(openArtistUrl);

		JMenuItem extractPlaylists = new JMenuItem("Extract playlists");
		extractPlaylists.addActionListener(new ActionListener() {
			@SuppressWarnings("deprecation")
			@Override
			public void actionPerformed(ActionEvent e) {

				Artist artist = artistTableModel.getAt(convertRowIndexToModel(getSelectedRow()));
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
							Main.controller().loadPlaylist(playlist);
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

		setComponentPopupMenu(popupMenu);

		setFilters();
		pcs.addPropertyChangeListener(this);
	}

	@SuppressWarnings("unchecked")
	private void setFilters() {

		RowFilter<ArtistsViewModel, Integer> completeFilter = new RowFilter<ArtistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends ArtistsViewModel, ? extends Integer> entry) {
				if (hideComplete == false)
					return true;
				if (artistTableModel.getValueAt(entry.getIdentifier(), 1).equals("100%"))
					return false;
				else
					return true;
			}
		};

		RowFilter<ArtistsViewModel, Integer> unknownFilter = new RowFilter<ArtistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends ArtistsViewModel, ? extends Integer> entry) {
				if (hideUnknown == false)
					return true;

				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				return !artist.isShallow();
			}
		};

		RowFilter<ArtistsViewModel, Integer> followedFilter = new RowFilter<ArtistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends ArtistsViewModel, ? extends Integer> entry) {
				if (followedOnly == false)
					return true;

				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				return artist.isFollowed();
			}
		};
		List<RowFilter<ArtistsViewModel, Integer>> filters = new ArrayList<>();
		filters.add(unknownFilter);
		filters.add(completeFilter);
		filters.add(followedFilter);

		((TableRowSorter<ArtistsViewModel>) getRowSorter()).setRowFilter(RowFilter.andFilter(filters));
	}

	private void loadArtist(boolean force) {

		final List<String> ids = Arrays.stream(getSelectedRows()).boxed()
				.map(row -> artistTableModel.getAt(convertRowIndexToModel(row)).getId()).toList();
		class Task extends SwingWorker<Void, Void> {
			@Override
			public Void doInBackground() {
				try {
					Main.controller().loadArtists(ids, force);
				} catch (Exception e) {
					// TODO Auto-generated catch block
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

	public ArtistsViewModel getModel() {
		return artistTableModel;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if ("progress" == evt.getPropertyName()) {
			int progress = (Integer) evt.getNewValue();
			artistMonitor.setProgress(progress);
		}
		if (evt.getPropertyName() == GuiEvents.CB_ARTIST_HIDE_UNKNOWN) {
			hideUnknown = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == GuiEvents.CB_ARTIST_HIDE_COMPLETE) {
			Artist artist = null;
			if (getSelectedRow() != -1) {
				artist = artistTableModel.getAt(convertRowIndexToModel(getSelectedRow()));
			}
			hideComplete = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
			if (artist != null)
				pcs.firePropertyChange(LegacyEvents.SELECT_ARTIST, null, artist);
		} else if (evt.getPropertyName() == GuiEvents.CB_FOLLOWED_ONLY) {
			followedOnly = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.SELECT_ARTIST) {
			Artist artist = (Artist) evt.getNewValue();
			int row = convertRowIndexToView(getModel().getIndexOf(artist));
			if (row != -1) {
				setRowSelectionInterval(row, row);
				scrollRectToVisible(new Rectangle(getCellRect(row, 0, true)));
			}
			pcs.firePropertyChange(LegacyEvents.ARTIST_SELECTED, null, artist);
		}
		final String name = evt.getPropertyName();
		switch (name) {
		case ARTIST_LOAD_START:
			progressArtist = 0;
			artistMonitor.setMaximum((int) evt.getNewValue());
			break;
		case ARTIST_LOAD_END:
			artistMonitor.setProgress(++progressArtist);
			artistMonitor
					.setNote(String.format("Loading artist...(%d/%d)", progressArtist, artistMonitor.getMaximum()));
			break;
		case ALBUMS_LOAD_START:
			progressAlbum = 0;
			albumMonitor.setMaximum((int) evt.getNewValue());
			break;
		case ALBUMS_LOAD_END:
			albumMonitor.setProgress(++progressAlbum);
			albumMonitor.setNote(String.format("Loading album...(%d/%d)", progressAlbum, albumMonitor.getMaximum()));
			break;
		}
	}

}
