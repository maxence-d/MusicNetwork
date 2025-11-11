package com.mdelattre.music_network.view.playlist;

import static com.mdelattre.music_network.Main.controller;
import static com.mdelattre.music_network.Main.model;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;

import org.apache.commons.lang3.StringUtils;

import com.mdelattre.music_network.Main;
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

		JMenuItem createPlaylist = new JMenuItem("Create playlist & mark as completed (all items)");
		createPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Main.controller().createPlaylistForPlaylist(
						playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())), false);
			}
		});
		popupMenu.add(createPlaylist);

		JMenuItem createPlaylistFiltered = new JMenuItem("Create playlist & mark as completed (only unknown items)");
		createPlaylistFiltered.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {

				for (var row : getSelectedRows()) {
					controller().createPlaylistForPlaylist(playlistTableModel.getAt(convertRowIndexToModel(row)), true);
				}

			}
		});
		popupMenu.add(createPlaylistFiltered);

		JMenuItem explode = new JMenuItem("Explode playlist");
		explode.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Main.controller().explode(playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())), true);
			}
		});
		popupMenu.add(explode);

		JMenuItem sortPlaylist = new JMenuItem("Sort tracks by artist");
		sortPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Main.controller().sortPlaylist(playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(sortPlaylist);

		JMenuItem cleanPlaylist = new JMenuItem("Clean playlist");
		cleanPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(LegacyEvents.CLEAN_PLAYLIST, null,
						playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(cleanPlaylist);

		JMenuItem merge = new JMenuItem("Merge playlist");
		merge.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				List<Playlist> playlists = Arrays.stream(getSelectedRows()).boxed()
						.map(row -> playlistTableModel.getAt(convertRowIndexToModel(row))).toList();
				controller().merge(playlists, true);
			}
		});

		popupMenu.add(merge);

		JMenuItem refreshPlaylist = new JMenuItem("Refresh");
		refreshPlaylist.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				for (var row : getSelectedRows()) {
					try {
						controller()
								.loadPlaylists(List.of(playlistTableModel.getAt(convertRowIndexToModel(row)).getId()));
					} catch (Exception e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(refreshPlaylist);

		JMenuItem deletePlaylist = new JMenuItem("Delete");
		deletePlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				List<String> ids = Arrays.stream(getSelectedRows()).boxed()
						.map(row -> playlistTableModel.getAt(convertRowIndexToModel(row)).getId()).toList();
				ids.forEach(id -> controller().deletePlaylist(id, true));
			}
		});
		popupMenu.add(deletePlaylist);

		JMenuItem deleteSoftPlaylist = new JMenuItem("Delete (in app only)");
		deleteSoftPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				List<String> ids = Arrays.stream(getSelectedRows()).boxed()
						.map(row -> playlistTableModel.getAt(convertRowIndexToModel(row)).getId()).toList();
				ids.forEach(id -> controller().deletePlaylist(id, false));
			}
		});
		popupMenu.add(deleteSoftPlaylist);

		JMenuItem completeMenu = new JMenuItem("Mark as completed");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = getSelectedRows();
				for (int row : rows) {
					Playlist playlist = playlistTableModel.getAt(convertRowIndexToModel(row));
					try {
						controller().markTracksCompleted(model().getTracksForPlaylist(playlist));
						controller().updatePlaylistStats(playlist);
					} catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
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
				long completion = playlist.getCompletion();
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
		if (evt.getPropertyName() == LegacyEvents.CB_HIDE_COMPLETE) {
			hideComplete = (boolean) evt.getNewValue();
			playlistTableModel.fireTableDataChanged();
		}
	}

}
