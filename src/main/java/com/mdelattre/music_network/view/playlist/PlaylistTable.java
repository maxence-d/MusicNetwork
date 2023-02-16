package com.mdelattre.music_network.view.playlist;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeSupport;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.controller.Pcs;

public class PlaylistTable extends JTable {

	private PlaylistsViewModel playlistTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();

	public PlaylistTable() {
		playlistTableModel = new PlaylistsViewModel();
		setModel(playlistTableModel);
		setFillsViewportHeight(true);

		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				if (getSelectedRowCount() == -1) {
					pcs.firePropertyChange(Events.PLAYLIST_SELECTED, null, null);
				} else if (getSelectedRowCount() == 1) {
					pcs.firePropertyChange(Events.PLAYLIST_SELECTED, null,
							playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
				}
			}
		});

		final JPopupMenu popupMenu = new JPopupMenu();

		JMenuItem completeMenu = new JMenuItem("Get tracks");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.GET_PLAYLIST_TRACKS, null,
						playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(completeMenu);

		JMenuItem importMenu = new JMenuItem("Import playlist");
		importMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.IMPORT_PLAYLIST, null,
						playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(importMenu);

		JMenuItem cleanPlaylist = new JMenuItem("Remove duplicates");
		cleanPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.CLEAN_PLAYLIST, null,
						playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(cleanPlaylist);

		JMenuItem refreshPlaylist = new JMenuItem("Refresh");
		refreshPlaylist.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.REFRESH_PLAYLIST, null,
						playlistTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
			}
		});
		popupMenu.add(refreshPlaylist);
		setComponentPopupMenu(popupMenu);
	}

}
