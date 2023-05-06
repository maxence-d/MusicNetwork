package com.mdelattre.music_network.view.song;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;

import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.Tags;
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Track;

import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class SongTable extends JTable implements PropertyChangeListener {

	private SongsViewModel songTableModel = new SongsViewModel();
	private PropertyChangeSupport pcs = Pcs.pcs();
	private boolean hideComplete;

	public SongTable() {
		setModel(songTableModel);
		setAutoCreateRowSorter(true);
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
					pcs.firePropertyChange(LegacyEvents.PLAY_TRACK, null, songTableModel.getAt(index));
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
					pcs.firePropertyChange(LegacyEvents.PLAY_TRACKS, null, tracks);
				}
			}

			@Override
			public void keyPressed(KeyEvent e) {
				// TODO Auto-generated method stub

			}
		});
		setFilters();
		pcs.addPropertyChangeListener(this);
	}

	@SuppressWarnings("unchecked")
	private void setFilters() {

		RowFilter<SongsViewModel, Integer> completeFilter = new RowFilter<SongsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends SongsViewModel, ? extends Integer> entry) {
				if (hideComplete == false)
					return true;

				Track track = entry.getModel().getAt(entry.getIdentifier());
				if (track.getTag() != Tags.NEW)
					return false;
				else
					return true;
			}
		};

		List<RowFilter<SongsViewModel, Integer>> filters = new ArrayList<>();
		filters.add(completeFilter);

		((TableRowSorter<SongsViewModel>) getRowSorter()).setRowFilter(RowFilter.andFilter(filters));
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CB_HIDE_COMPLETE) {
			hideComplete = (boolean) evt.getNewValue();
			songTableModel.fireTableDataChanged();
		}
	}
}
