package com.mdelattre.music_network.view.artist;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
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

		JMenuItem spotifyPageMenu = new JMenuItem("Go to Spotify page");
		spotifyPageMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = getSelectedRows();
				for (int row : rows) {
					Runtime rt = Runtime.getRuntime();
					String url = "http://stackoverflow.com";
					try {
						rt.exec("rundll32 url.dll,FileProtocolHandler "
								+ artistTableModel.getAt(convertRowIndexToModel(row)).getUri());
					} catch (IOException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu.add(spotifyPageMenu);

		setComponentPopupMenu(popupMenu);

	}

	public ArtistsViewModel getModel() {
		return artistTableModel;
	}

}
