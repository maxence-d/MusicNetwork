package com.mdelattre.music_network.view.artist;

import java.beans.PropertyChangeSupport;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.controller.Pcs;

import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistTable extends JTable {

	private ArtistsViewModel artistTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();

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
		setTableHeader(null);
		setRowHeight(160);
		setFillsViewportHeight(true);

	}

	public ArtistsViewModel getModel() {
		return artistTableModel;
	}

}
