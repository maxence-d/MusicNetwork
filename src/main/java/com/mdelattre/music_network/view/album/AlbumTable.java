package com.mdelattre.music_network.view.album;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.controller.Pcs;

import se.michaelthelin.spotify.model_objects.specification.Album;

public class AlbumTable extends JTable {

	private AlbumsViewModel albumTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();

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
					pcs.firePropertyChange(Events.ALBUM_SELECTED, null, null);
				} else if (getSelectedRowCount() == 1) {
					pcs.firePropertyChange(Events.ALBUM_SELECTED, null,
							albumTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
				} else {
					ArrayList<Album> albums = getSelectedAlbums();
					pcs.firePropertyChange(Events.ALBUMS_SELECTED, null, albums);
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
					pcs.firePropertyChange(Events.ALBUM_COMPLETED, null,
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
					pcs.firePropertyChange(Events.PLAY_ALBUM, null,
							albumTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
				} else {
					pcs.firePropertyChange(Events.PLAY_ALBUMS, null, getSelectedAlbums());
				}
			}
		});
		popupMenu.add(playMenu);

		setComponentPopupMenu(popupMenu);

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
}
