package com.mdelattre.music_network.view.album;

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
import com.mdelattre.music_network.view.MainWindow;

import se.michaelthelin.spotify.model_objects.specification.Album;

public class AlbumTable extends JTable implements PropertyChangeListener {

	private AlbumsViewModel albumTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private boolean hideUnknown;
	private boolean hideComplete;

	public AlbumTable() {
		albumTableModel = new AlbumsViewModel();

		setDefaultRenderer(Album.class, new AlbumRenderer());
		setModel(albumTableModel);
		setAutoCreateRowSorter(true);
		setRowHeight(160);
		setFillsViewportHeight(true);

		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				if (getSelectedRowCount() == -1) {
					pcs.firePropertyChange(LegacyEvents.ALBUM_SELECTED, null, null);
				} else if (getSelectedRowCount() == 1) {
					pcs.firePropertyChange(LegacyEvents.ALBUM_SELECTED, null,
							albumTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
				} else {
					ArrayList<Album> albums = getSelectedAlbums();
					pcs.firePropertyChange(LegacyEvents.ALBUMS_SELECTED, null, albums);
				}
			}
		});

		final JPopupMenu popupMenu = new JPopupMenu();

		JMenuItem completeMenu = new JMenuItem("Mark as completed");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = getSelectedRows();
				for (int row : rows) {
					pcs.firePropertyChange(LegacyEvents.ALBUM_COMPLETED, null,
							albumTableModel.getAt(convertRowIndexToModel(row)));
				}
			}
		});
		popupMenu.add(completeMenu);

		JMenuItem playMenu = new JMenuItem("Play album");
		playMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (getSelectedRowCount() == 1) {
					pcs.firePropertyChange(LegacyEvents.PLAY_ALBUM, null,
							albumTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
				} else {
					pcs.firePropertyChange(LegacyEvents.PLAY_ALBUMS, null, getSelectedAlbums());
				}
			}
		});
		popupMenu.add(playMenu);

		setComponentPopupMenu(popupMenu);

		setFilters();
		pcs.addPropertyChangeListener(this);
	}

	@SuppressWarnings("unchecked")
	private void setFilters() {

		RowFilter<AlbumsViewModel, Integer> completeFilter = new RowFilter<AlbumsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends AlbumsViewModel, ? extends Integer> entry) {
				if (hideComplete == false)
					return true;

				Album album = entry.getModel().getAt(entry.getIdentifier());
				if (MainWindow.controller().getCompletion(album).completed)
					return false;
				else
					return true;
			}
		};

		RowFilter<AlbumsViewModel, Integer> unknownFilter = new RowFilter<AlbumsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends AlbumsViewModel, ? extends Integer> entry) {
				if (hideUnknown == false)
					return true;

				Album album = entry.getModel().getAt(entry.getIdentifier());
				if (MainWindow.controller().getCompletion(album).total == 0)
					return false;
				else
					return true;
			}
		};
		List<RowFilter<AlbumsViewModel, Integer>> filters = new ArrayList<>();
		filters.add(unknownFilter);
		filters.add(completeFilter);

		((TableRowSorter<AlbumsViewModel>) getRowSorter()).setRowFilter(RowFilter.andFilter(filters));
	}

	public AlbumsViewModel getModel() {
		return albumTableModel;
	}

	private ArrayList<Album> getSelectedAlbums() {
		ArrayList<Album> albums = new ArrayList<Album>();
		for (int row : getSelectedRows()) {
			albums.add(albumTableModel.getAt(convertRowIndexToModel(row)));
		}
		return albums;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CB_ALBUM_HIDE_UNKNOWN) {
			hideUnknown = (boolean) evt.getNewValue();
			albumTableModel.fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.CB_ALBUM_HIDE_COMPLETE) {
			hideComplete = (boolean) evt.getNewValue();
			albumTableModel.fireTableDataChanged();
		}
	}
}
