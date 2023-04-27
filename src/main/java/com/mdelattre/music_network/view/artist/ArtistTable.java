package com.mdelattre.music_network.view.artist;

import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.table.TableRowSorter;

import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistTable extends JTable implements PropertyChangeListener {

	MadeLogger logger = MadeUtils.getLogger();
	private ArtistsViewModel artistTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private boolean hideUnknown;
	private boolean hideComplete;
	private boolean followedOnly;
	private String filter = "";

	public ArtistTable() {
		artistTableModel = new ArtistsViewModel();

		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				if (getSelectedRow() == -1) {
					pcs.firePropertyChange(Events.ARTIST_SELECTED, null, null);
					return;
				}

				Artist artist = artistTableModel.getAt(convertRowIndexToModel(getSelectedRow()));
				pcs.firePropertyChange(Events.ARTIST_SELECTED, null, artist);
			}
		});
		setDefaultRenderer(Artist.class, new ArtistRenderer());
		setModel(artistTableModel);
		setAutoCreateRowSorter(true);
		// setTableHeader(null);
		setRowHeight(160);
		setFillsViewportHeight(true);

		final JPopupMenu popupMenu = new JPopupMenu();

		JMenuItem completeMenu = new JMenuItem("Load artist");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = getSelectedRows();
				for (int row : rows) {
					pcs.firePropertyChange(Events.ARTIST_ID_ENTERED, null,
							artistTableModel.getAt(convertRowIndexToModel(row)).getId());
				}
			}
		});
		popupMenu.add(completeMenu);

		JMenuItem getTopTracksMenu = new JMenuItem("Get top tracks");
		getTopTracksMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.ARTIST_GET_TOP_TRACKS, null,
						artistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(getTopTracksMenu);

		JMenuItem createPlaylist = new JMenuItem("Create playlist & mark as completed");
		createPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.CREATE_ARTIST_PLAYLIST, null,
						artistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(createPlaylist);

		JMenuItem createPlaylistFiltered = new JMenuItem("Create playlist & mark as completed (filter)");
		createPlaylistFiltered.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.CREATE_ARTIST_PLAYLIST_FILTERED, null,
						artistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(createPlaylistFiltered);

		JMenuItem extractPlaylists = new JMenuItem("Extract playlists");
		extractPlaylists.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.EXTRACT_PLAYLISTS, null,
						artistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(extractPlaylists);

		setComponentPopupMenu(popupMenu);

		popupMenu.addPopupMenuListener(new PopupMenuListener() {

			@Override
			public void popupMenuWillBecomeVisible(PopupMenuEvent e) {

				List<Integer> rows = Arrays.stream(getSelectedRows()).boxed().toList();
				List<Artist> items = rows.stream().map(row -> artistTableModel.getAt(convertRowIndexToModel(row)))
						.toList();
				Set<Artist> artists = MainWindow.controller().getArtistsForItems(items);
				artists.forEach(a -> logger.info(a.getName()));
			}

			@Override
			public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void popupMenuCanceled(PopupMenuEvent e) {
				// TODO Auto-generated method stub

			}
		});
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

				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				if (MainWindow.controller().getArtistCompletion(artist).equals("100%"))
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
				if (MainWindow.controller().getArtistCompletion(artist).equals("Artist not loaded"))
					return false;
				else
					return true;
			}
		};

		RowFilter<ArtistsViewModel, Integer> followedFilter = new RowFilter<ArtistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends ArtistsViewModel, ? extends Integer> entry) {
				if (followedOnly == false)
					return true;

				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				return MainWindow.controller().isFollowed(artist);
			}
		};

		RowFilter<ArtistsViewModel, Integer> nameFilter = new RowFilter<ArtistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends ArtistsViewModel, ? extends Integer> entry) {
				
				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				return artist.getName().toUpperCase().contains(filter.toUpperCase());
			}
		};
		
		List<RowFilter<ArtistsViewModel, Integer>> filters = new ArrayList<>();
		filters.add(unknownFilter);
		filters.add(completeFilter);
		filters.add(followedFilter);
		filters.add(nameFilter);

		((TableRowSorter<ArtistsViewModel>) getRowSorter()).setRowFilter(RowFilter.andFilter(filters));
	}

	public ArtistsViewModel getModel() {
		return artistTableModel;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == "FILTER") {
			this.filter = (String) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == Events.CB_ARTIST_HIDE_UNKNOWN) {
			hideUnknown = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == Events.CB_ARTIST_HIDE_COMPLETE) {
			hideComplete = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == Events.CB_FOLLOWED_ONLY) {
			followedOnly = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == Events.SELECT_ARTIST) {
			Artist artist = (Artist) evt.getNewValue();
			int row = convertRowIndexToView(getModel().getIndexOf(artist));
			setRowSelectionInterval(row, row);
			scrollRectToVisible(new Rectangle(getCellRect(row, 0, true)));
			pcs.firePropertyChange(Events.ARTIST_SELECTED, null, artist);
		}
	}

}
