package com.mdelattre.music_network.view;

import java.awt.BorderLayout;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class CenterPanel extends JPanel {
	private JTable artistTable;
	protected ArtistsViewModel artistTableModel;
	private JTable albumTable;
	protected AlbumsViewModel albumTableModel;

	public CenterPanel() {
		setLayout(new BorderLayout(0, 0));
		JPanel panel = new JPanel();
		add(panel, BorderLayout.CENTER);

		artistTable = new JTable();
		JScrollPane artistScrollPane = new JScrollPane(artistTable);

		albumTable = new JTable();
		JScrollPane albumScrollPane = new JScrollPane(albumTable);
		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
		panel.add(artistScrollPane);
		panel.add(albumScrollPane);
		init();
	}

	private void init() {
		artistTableModel = new ArtistsViewModel();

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

		albumTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		albumTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				ListSelectionModel lsm = (ListSelectionModel) e.getSource();
				int index = e.getFirstIndex();
				index = albumTable.convertRowIndexToModel(index);
				AlbumSimplified album = (AlbumSimplified) albumTableModel.getValueAt(index, -1);
				((AlbumsViewModel) albumTable.getModel()).controller.getAlbum(album.getId());
			}
		});

		artistTable.setModel(artistTableModel);
		albumTable.setModel(albumTableModel);
	}

}
