package com.mdelattre.music_network.view.playlist_song;

import static com.mdelattre.music_network.Main.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.List;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.mdelattre.music_network.Main;
import com.mdelattre.music_network.model.Track;

public class PlaylistSongTable extends JTable {

	private PlaylistSongsViewModel playlistSongTableModel;

	public PlaylistSongTable() {
		playlistSongTableModel = new PlaylistSongsViewModel();
		setModel(playlistSongTableModel);
		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
			}
		});

		final JPopupMenu popupMenu = new JPopupMenu();
		JMenuItem getRatioMenu = new JMenuItem("Get radio");
		getRatioMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				List<Track> tracks = Arrays.stream(getSelectedRows()).boxed()
						.map(row -> playlistSongTableModel.getAt(convertRowIndexToModel(row))).toList();
				controller().getRadio(tracks);
			}
		});
		popupMenu.add(getRatioMenu);

		JMenuItem completeMenu = new JMenuItem("Extract songs to new playlist");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {

				List<Track> tracks = Arrays.stream(getSelectedRows()).boxed()
						.map(row -> playlistSongTableModel.getAt(convertRowIndexToModel(row))).toList();
				controller().extractTracks(playlistSongTableModel.getPlaylist(), tracks);
			}
		});
		popupMenu.add(completeMenu);

		setComponentPopupMenu(popupMenu);

		addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent mouseEvent) {
				int row = rowAtPoint(mouseEvent.getPoint());
				int col = columnAtPoint(mouseEvent.getPoint());
				if (mouseEvent.getClickCount() == 2 && row != -1) {
					Main.controller().playTrack(playlistSongTableModel.getAt(convertRowIndexToModel(row)));
				}
			}
		});

	}
}
