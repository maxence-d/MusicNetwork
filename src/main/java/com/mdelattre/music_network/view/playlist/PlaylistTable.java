package com.mdelattre.music_network.view.playlist;

import static com.mdelattre.music_network.Main.model;
import static com.mdelattre.music_network.controller.CompletionUtils.getCompletion;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;

import org.apache.commons.lang3.StringUtils;

import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Playlist;

public class PlaylistTable extends JTable implements PropertyChangeListener {

	private PlaylistsViewModel playlistTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private boolean hideComplete;

	public PlaylistTable() {
		playlistTableModel = new PlaylistsViewModel();
		setModel(playlistTableModel);
		setFillsViewportHeight(true);

		TableRowSorter<PlaylistsViewModel> rowSorter = new TableRowSorter<PlaylistsViewModel>(playlistTableModel);
		setRowSorter(rowSorter);
		rowSorter.setComparator(4, new Comparator<String>() {
			@Override
			public int compare(String o1, String o2) {
				return Integer.compare(Integer.parseInt(StringUtils.chop(o1)), Integer.parseInt(StringUtils.chop(o2)));
			}
		});

		getSelectionModel().setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				if (getSelectedRowCount() == -1) {
					pcs.firePropertyChange(LegacyEvents.PLAYLIST_SELECTED, null, null);
				} else if (getSelectedRowCount() == 1) {
					pcs.firePropertyChange(LegacyEvents.PLAYLIST_SELECTED, null,
							playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
				} else {

				}
			}
		});

		final JPopupMenu popupMenu = new JPopupMenu();

		JMenuItem getTracks = new JMenuItem("Get tracks");
		getTracks.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var row : getSelectedRows()) {
					pcs.firePropertyChange(LegacyEvents.GET_PLAYLIST_TRACKS, null,
							playlistTableModel.getAt(convertRowIndexToModel(row)));
				}
			}
		});
		popupMenu.add(getTracks);

		JMenuItem importMenu = new JMenuItem("Import playlist to user (with filter)");
		importMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var row : getSelectedRows()) {
					pcs.firePropertyChange(LegacyEvents.IMPORT_PLAYLIST, null,
							playlistTableModel.getAt(convertRowIndexToModel(row)));
				}
			}
		});
		popupMenu.add(importMenu);

		JMenuItem cleanPlaylist = new JMenuItem("Clean playlist");
		cleanPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(LegacyEvents.CLEAN_PLAYLIST, null,
						playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(cleanPlaylist);

		JMenuItem refreshPlaylist = new JMenuItem("Refresh");
		refreshPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var row : getSelectedRows()) {
					pcs.firePropertyChange(LegacyEvents.REFRESH_PLAYLIST, null,
							playlistTableModel.getAt(convertRowIndexToModel(row)));
				}
			}
		});
		popupMenu.add(refreshPlaylist);

		JMenuItem mergePlaylists = new JMenuItem("Merge & Create");
		mergePlaylists.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ArrayList<Playlist> playlists = new ArrayList<Playlist>();
				for (var row : getSelectedRows()) {
					playlists.add(playlistTableModel.getAt(convertRowIndexToModel(row)));
				}
				pcs.firePropertyChange(LegacyEvents.MERGE_PLAYLISTS, null, playlists);
			}
		});
		popupMenu.add(mergePlaylists);
		popupMenu.add(new JSeparator());

		JMenuItem completeMenu = new JMenuItem("Mark as completed");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = getSelectedRows();
				for (int row : rows) {
					pcs.firePropertyChange(LegacyEvents.PLAYLIST_COMPLETED, null,
							playlistTableModel.getAt(convertRowIndexToModel(row)));
				}
			}
		});
		popupMenu.add(completeMenu);

		setComponentPopupMenu(popupMenu);
		setFilters();
		pcs.addPropertyChangeListener(this);
	}

	@SuppressWarnings("unchecked")
	private void setFilters() {

		RowFilter<PlaylistsViewModel, Integer> completeFilter = new RowFilter<PlaylistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends PlaylistsViewModel, ? extends Integer> entry) {
				if (hideComplete == false)
					return true;

				Playlist playlist = entry.getModel().getAt(entry.getIdentifier());
				long completion = getCompletion(model().getTracksForPlaylist(playlist));
				if (completion == 100)
					return false;
				else
					return true;
			}
		};

		List<RowFilter<PlaylistsViewModel, Integer>> filters = new ArrayList<>();
		filters.add(completeFilter);

		((TableRowSorter<PlaylistsViewModel>) getRowSorter()).setRowFilter(RowFilter.andFilter(filters));
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CB_PLAYLIST_HIDE_COMPLETE) {
			hideComplete = (boolean) evt.getNewValue();
			playlistTableModel.fireTableDataChanged();
		}

	}

}