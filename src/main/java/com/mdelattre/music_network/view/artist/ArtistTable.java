package com.mdelattre.music_network.view.artist;

import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;

import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class ArtistTable extends JTable implements PropertyChangeListener {

	MadeLogger logger = MadeUtils.getLogger();
	private ArtistsViewModel artistTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private boolean hideUnknown;
	private boolean hideComplete;
	private boolean followedOnly;

	public ArtistTable() {
		artistTableModel = new ArtistsViewModel();

		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				if (getSelectedRow() == -1) {
					pcs.firePropertyChange(LegacyEvents.ARTIST_SELECTED, null, null);
					return;
				}

				Artist artist = artistTableModel.getAt(convertRowIndexToModel(getSelectedRow()));
				pcs.firePropertyChange(LegacyEvents.ARTIST_SELECTED, null, artist);
			}
		});
		setModel(artistTableModel);
		setAutoCreateRowSorter(true);
		setFillsViewportHeight(true);

		final JPopupMenu popupMenu = new JPopupMenu();

		JMenuItem completeMenu = new JMenuItem("Load artist");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = getSelectedRows();
				for (int row : rows) {
					pcs.firePropertyChange(LegacyEvents.ARTIST_ID_ENTERED, null,
							artistTableModel.getAt(convertRowIndexToModel(row)).getId());
				}
			}
		});
		popupMenu.add(completeMenu);

		JMenuItem getTopTracksMenu = new JMenuItem("Get top tracks");
		getTopTracksMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(LegacyEvents.ARTIST_GET_TOP_TRACKS, null,
						artistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(getTopTracksMenu);

		JMenuItem createPlaylist = new JMenuItem("Create playlist & mark as completed");
		createPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(LegacyEvents.CREATE_ARTIST_PLAYLIST, null,
						artistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(createPlaylist);

		JMenuItem createPlaylistFiltered = new JMenuItem("Create playlist & mark as completed (filter)");
		createPlaylistFiltered.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(LegacyEvents.CREATE_ARTIST_PLAYLIST_FILTERED, null,
						artistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(createPlaylistFiltered);

		JMenuItem extractPlaylists = new JMenuItem("Extract playlists");
		extractPlaylists.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(LegacyEvents.EXTRACT_PLAYLISTS, null,
						artistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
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

				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				if (MainWindow.controller().getCompletion(artist).completed)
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
				if (MainWindow.controller().getCompletion(artist).total == 0)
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
		List<RowFilter<ArtistsViewModel, Integer>> filters = new ArrayList<>();
		filters.add(unknownFilter);
		filters.add(completeFilter);
		filters.add(followedFilter);

		((TableRowSorter<ArtistsViewModel>) getRowSorter()).setRowFilter(RowFilter.andFilter(filters));
	}

	public ArtistsViewModel getModel() {
		return artistTableModel;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {

		if (evt.getPropertyName() == LegacyEvents.CB_ARTIST_HIDE_UNKNOWN) {
			hideUnknown = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.CB_ARTIST_HIDE_COMPLETE) {
			hideComplete = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.CB_FOLLOWED_ONLY) {
			followedOnly = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.SELECT_ARTIST) {
			Artist artist = (Artist) evt.getNewValue();
			int row = convertRowIndexToView(getModel().getIndexOf(artist));
			setRowSelectionInterval(row, row);
			scrollRectToVisible(new Rectangle(getCellRect(row, 0, true)));
			pcs.firePropertyChange(LegacyEvents.ARTIST_SELECTED, null, artist);
		}
	}

}
