package com.mdelattre.music_network.view.artist;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.view.MainWindow;

import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistTable extends JTable {

	private ArtistsViewModel artistTableModel;

	public ArtistTable() {
		artistTableModel = new ArtistsViewModel();

		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				if (getSelectedRow() == -1) {
					MainWindow.pcs().firePropertyChange(Events.ARTIST_SELECTED, null, null);
					return;
				}
				Artist artist = artistTableModel.getAt(convertRowIndexToModel(getSelectedRow()));
				MainWindow.pcs().firePropertyChange(Events.ARTIST_SELECTED, null, artist);
			}
		});
		setModel(artistTableModel);

		getColumnModel().getColumn(0).setPreferredWidth(50);
		setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
	}

	public ArtistsViewModel getModel() {
		return artistTableModel;
	}
}
