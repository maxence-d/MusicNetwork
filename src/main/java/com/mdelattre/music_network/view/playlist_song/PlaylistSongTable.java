package com.mdelattre.music_network.view.playlist_song;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeSupport;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.events.PlayPlaylistTrack;

import se.michaelthelin.spotify.model_objects.specification.Track;

public class PlaylistSongTable extends JTable {

	private PlaylistSongsViewModel playlistSongTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();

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

		addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent mouseEvent) {
				int row = rowAtPoint(mouseEvent.getPoint());
				int col = columnAtPoint(mouseEvent.getPoint());
				if (mouseEvent.getClickCount() == 2 && row != -1) {
					int index = convertRowIndexToModel(row);
					pcs.firePropertyChange(LegacyEvents.PLAY_PLAYLIST_TRACK, null, new PlayPlaylistTrack(
							playlistSongTableModel.getAt(index), playlistSongTableModel.getPlaylist()));
				}
				// Single-click on Tag
				else if (row != -1 && col == 1) {
					int index = convertRowIndexToModel(row);
					playlistSongTableModel.rotateTag(index, mouseEvent.getButton() == MouseEvent.BUTTON1);
				}
			}
		});

		final JPopupMenu popupMenu = new JPopupMenu();

		JMenuItem ignoreMenu = new JMenuItem("Ignore Artist");
		ignoreMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for (var row : getSelectedRows()) {
					Track track = (Track) playlistSongTableModel.getAt(convertRowIndexToModel(row)).getTrack();
					pcs.firePropertyChange(LegacyEvents.IGNORE_ARTIST, null, track.getArtists()[0]);
				}
			}
		});
		popupMenu.add(ignoreMenu);

		popupMenu.add(new JSeparator());
		setComponentPopupMenu(popupMenu);

	}
}
