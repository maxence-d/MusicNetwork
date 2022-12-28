package com.mdelattre.music_network.view;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import se.michaelthelin.spotify.model_objects.specification.Artist;

public class CenterPanel extends JPanel {
	private JTable artistTable;
	protected ArtistsViewModel artistTableModel;
	private JTable albumTable;
	protected AlbumsViewModel albumTableModel;

	public CenterPanel() {
		setLayout(new BorderLayout(0, 0));
		JPanel panel = new JPanel(new BorderLayout());
		add(panel, BorderLayout.CENTER);

		artistTableModel = new ArtistsViewModel();
		artistTable = new JTable(artistTableModel);
		JScrollPane artistScrollPane = new JScrollPane(artistTable);

		artistTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		artistTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				ListSelectionModel lsm = (ListSelectionModel) e.getSource();
				int index = e.getFirstIndex();
				index = artistTable.convertRowIndexToModel(index);
				Artist artist = (Artist) artistTableModel.getValueAt(index, -1);
				albumTableModel.setArtist(artist);
			}
		});

		albumTableModel = new AlbumsViewModel();
		albumTable = new JTable(albumTableModel);
		JScrollPane albumScrollPane = new JScrollPane(albumTable);

		albumTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		albumTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				ListSelectionModel lsm = (ListSelectionModel) e.getSource();
				int index = e.getFirstIndex();
				index = albumTable.convertRowIndexToModel(index);
				// Artist album = (Artist) albumTableModel.getValueAt(index, -1);
			}
		});
		panel.add(artistScrollPane);
	}

}
