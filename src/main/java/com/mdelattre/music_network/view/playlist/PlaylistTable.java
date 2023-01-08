package com.mdelattre.music_network.view.playlist;

import java.beans.PropertyChangeSupport;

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

	}

}
