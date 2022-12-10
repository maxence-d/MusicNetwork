package com.MusicNetwork.reloaded.gui;

import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import org.graphstream.graph.Node;

import com.MusicNetwork.reloaded.EnumArtistTag;
import com.MusicNetwork.reloaded.MNArtistFactory;
import com.MusicNetwork.reloaded.MNKernel;
import com.MusicNetwork.reloaded.model.MnArtistLastFm;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MNPopupMenu extends JPopupMenu {

	MadeLogger logger = MadeUtils.getLogger();

	private final JMenuItem iKnow;
	private final JMenuItem iLike;
	private final JMenuItem iDontLike;
	protected final JMenuItem menuGetFromSearch;
	private final JMenuItem spotify;
	private final JMenuItem lastFm;
	private final JMenuItem dumpMonoArtist;
	private final JMenu merge;
	private final JMenu albums;

	private final MNKernel mnKernel;
	private final MusicNetworkGui mnGui;

	private final MNMouseManager mnMouseManager;

	public MNPopupMenu(MNMouseManager mnMouseManager, MNKernel mnKernel, MusicNetworkGui mnGui) {
		this.mnKernel = mnKernel;
		this.mnGui = mnGui;
		this.mnMouseManager = mnMouseManager;

		/* popup menu */

		lastFm = new JMenuItem();
		lastFm.setText("Goto LastFm");
		lastFm.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent evt) {
				if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
					try {
						if (mnMouseManager.clickedElement != null) {
							String url;
							Node clickedNode = mnMouseManager.getClickedNode();
							MnArtistLastFm artist = MNArtistFactory.getArtistWithUid(clickedNode.getId());
							url = artist.getUrl();
							Desktop.getDesktop().browse(new URI(url));
						}
					} catch (IOException e) {
						logger.exception(e);
					} catch (URISyntaxException e) {
						logger.exception(e);
					}
				}
			}
		});
		this.add(lastFm);

		spotify = new JMenuItem();
		spotify.setText("Goto Spotify");
		spotify.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
					try {
						if (mnMouseManager.clickedElement != null) {
							String url;
							url = "https://open.spotify.com/search/" + URLEncoder.encode(mnMouseManager.clickedElement.getLabel(), "UTF-8").replace("+", "%20") + ("/artists");
							Desktop.getDesktop().browse(new URI(url));
						}
					} catch (IOException e) {
						logger.exception(e);
					} catch (URISyntaxException e) {
						logger.exception(e);
					}
				}
			}
		});
		this.add(spotify);

		iLike = new JMenuItem();
		iLike.setText("I like this!");
		iLike.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				Set<String> urls = new TreeSet<>();
				for (Node selectedNode : mnMouseManager.getSelectedElements()) {
					selectedNode.addAttribute("ui.class", "known");
					selectedNode.addAttribute("ui.class", "liked");
					MnArtistLastFm artist = MNArtistFactory.getArtistWithUid(selectedNode.getId());
					urls.add(artist.getUrl());
				}
				mnKernel.loadNewArtists(urls);

				for (String url : urls) {
					MNArtistFactory.getArtist(url).getAllTags().add(EnumArtistTag.KNOWN);
					MNArtistFactory.getArtist(url).getAllTags().add(EnumArtistTag.LIKED);
				}
				mnGui.refreshNodes();
				mnGui.refreshEdges();
			}
		});
		this.add(iLike);

		iDontLike = new JMenuItem();
		iDontLike.setText("I don't like this!");
		iDontLike.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {

				Set<String> urls = new TreeSet<>();
				for (Node selectedNode : mnMouseManager.getSelectedElements()) {
					selectedNode.addAttribute("ui.class", "known");
					selectedNode.addAttribute("ui.class", "unliked");
					MnArtistLastFm artist = MNArtistFactory.getArtistWithUid(selectedNode.getId());
					urls.add(artist.getUrl());
				}
				mnKernel.loadNewArtists(urls);

				for (String url : urls) {
					MNArtistFactory.getArtist(url).getAllTags().add(EnumArtistTag.KNOWN);
					MNArtistFactory.getArtist(url).getAllTags().add(EnumArtistTag.UNLIKED);
				}
				mnGui.refreshNodes();
				mnGui.refreshEdges();
			}
		});
		this.add(iDontLike);

		iKnow = new JMenuItem();
		iKnow.setText("I know this");
		iKnow.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {

				Set<String> urls = new TreeSet<>();
				for (Node selectedNode : mnMouseManager.getSelectedElements()) {
					selectedNode.addAttribute("ui.class", "known");
					MnArtistLastFm artist = MNArtistFactory.getArtistWithUid(selectedNode.getId());
					urls.add(artist.getUrl());
				}
				mnKernel.loadNewArtists(urls);

				for (String url : urls) {
					MNArtistFactory.getArtist(url).getAllTags().add(EnumArtistTag.KNOWN);
				}
				mnGui.refreshNodes();
				mnGui.refreshEdges();
			}
		});
		this.add(iKnow);

		menuGetFromSearch = new JMenuItem();
		menuGetFromSearch.setText("");
		menuGetFromSearch.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent evt) {
				String artistName = menuGetFromSearch.getText().substring("Get: ".length());
				String url = MNArtistFactory.getUrlForSource(artistName);
				mnKernel.loadNewArtist(url);
				mnGui.refreshNodes();
				mnGui.refreshEdges();
				mnGui.searchRefresh();

			}
		});
		this.add(menuGetFromSearch);

		dumpMonoArtist = new JMenuItem();
		dumpMonoArtist.setText("Dump artist");
		dumpMonoArtist.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {

				Node clickedNode = mnMouseManager.getClickedNode();
				if (clickedNode != null) {
					MnArtistLastFm artist = MNArtistFactory.getArtistWithUid(clickedNode.getId());
					MNArtistFactory.getAllMonoArtists().get(artist.getUrl()).dump();
				}
			}
		});
		this.add(dumpMonoArtist);

		merge = new JMenu();
		merge.setText("Merge");
		this.add(merge);

		albums = new JMenu();
		albums.setText("Albums");
		this.add(albums);
	}

	public void disableRequireNodeMenus() {
		this.iKnow.setEnabled(false);
		this.iLike.setEnabled(false);
		this.iDontLike.setEnabled(false);
		this.spotify.setEnabled(false);
		this.lastFm.setEnabled(false);
		this.merge.setEnabled(false);
		this.albums.setEnabled(false);
	}

	public void enableRequireNodeMenus() {
		this.iKnow.setEnabled(true);
		this.iDontLike.setEnabled(true);
		this.iLike.setEnabled(true);
		this.spotify.setEnabled(true);
		this.lastFm.setEnabled(true);
		this.merge.setEnabled(true);
		this.albums.setEnabled(true);
	}

	public void disableMerge() {
		this.merge.setEnabled(false);
	}

	public void fillMerge(Set<Node> selectedNodes) {
		merge.removeAll();
		List<MnArtistLastFm> artists = new ArrayList<>();
		for (Node selectedNode : selectedNodes) {
			MnArtistLastFm mnArtist = MNArtistFactory.getArtistWithUid(selectedNode.getId());
			artists.add(mnArtist);
		}

		for (MnArtistLastFm artist : artists) {
			JMenuItem newMenuItem = new JMenuItem();
			if (artist.getAllTags().contains(EnumArtistTag.VIRTUAL)) {
				newMenuItem.setText(artist.getName());
			} else {
				newMenuItem.setText(artist.getName() + "(" + artist.getListeners() + ")");
			}

			newMenuItem.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {

					Set<String> urls = new TreeSet<>();
					for (MnArtistLastFm artist : artists) {
						urls.add(artist.getUrl());
					}
					mnKernel.loadNewArtists(urls);

					for (MnArtistLastFm artist : artists) {
						mnGui.removeArtist(MNArtistFactory.getAllMonoArtists().get(artist.getUrl()));
					}
					MNArtistFactory.mergeArtists(artist, artists);
					mnGui.refreshNodes();
					mnGui.refreshEdges();
				}
			});
			merge.add(newMenuItem);
		}

	}

	public void fillAlbums() {
		/*
		albums.removeAll();
		
		Node clickedNode = mnMouseManager.getClickedNode();
		if (clickedNode != null) {
			MNArtist artist = MNArtistFactory.getArtistWithUid(clickedNode.getId());
			for (final MNAlbum album : artist.getAllAlbums()) {
		
				MyMenuItem newMenuItem = new MyMenuItem();
		
				newMenuItem.setText(album.getTitle());
				newMenuItem.setSelected(album.isKnown());
		
				newMenuItem.addItemListener(new ItemListener() {
					public void itemStateChanged(ItemEvent e) {
						album.setKnown(newMenuItem.isSelected());
					}
				});
		
				albums.add(newMenuItem);
			}
		}
		*/
	}

	public class MyMenuItem extends JCheckBoxMenuItem {

		public MyMenuItem() {
		}

		public MyMenuItem(Icon icon) {
			super(icon);
		}

		public MyMenuItem(String text) {
			super(text);
		}

		public MyMenuItem(Action a) {
			super(a);
		}

		public MyMenuItem(String text, Icon icon) {
			super(text, icon);
		}

		public MyMenuItem(String text, boolean b) {
			super(text, b);
		}

		public MyMenuItem(String text, Icon icon, boolean b) {
			super(text, icon, b);
		}

		@Override
		protected void processMouseEvent(MouseEvent evt) {
			if (evt.getID() == MouseEvent.MOUSE_RELEASED && contains(evt.getPoint())) {
				doClick();
				setArmed(true);
			} else {
				super.processMouseEvent(evt);
			}
		}
	}
}
