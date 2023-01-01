package com.mdelattre.music_network.view.playlist;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.controller.Pcs;

import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class SongTable extends JTable {

	private SongsViewModel songTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();

	public SongTable() {
		songTableModel = new SongsViewModel();
		setModel(songTableModel);
		setFillsViewportHeight(true);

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
				// Single-click on Tag
				if (row != -1 && col == 2) {
					int index = convertRowIndexToModel(row);
					songTableModel.rotateTag(index, mouseEvent.getButton() == MouseEvent.BUTTON1);
				}
				// Double-click
				else if (mouseEvent.getClickCount() == 2 && row != -1) {
					int index = convertRowIndexToModel(row);
					pcs.firePropertyChange(Events.PLAY_TRACK, null, songTableModel.getAt(index));
				}
			}
		});

		addKeyListener(new KeyListener() {

			@Override
			public void keyTyped(KeyEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					int[] rows = getSelectedRows();
					List<TrackSimplified> tracks = new ArrayList<>();
					for (int row : rows) {
						tracks.add((TrackSimplified) songTableModel.getValueAt(convertRowIndexToModel(row), -1));
					}
					pcs.firePropertyChange(Events.PLAY_TRACKS, null, tracks);
				}
			}

			@Override
			public void keyPressed(KeyEvent e) {
				// TODO Auto-generated method stub

			}
		});
	}
}
