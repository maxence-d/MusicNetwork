package com.mdelattre.music_network.view.related;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.LegacyController;
import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.view.MainWindow;

import se.michaelthelin.spotify.model_objects.specification.Artist;

public class SimilarFromModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Artist> artists = new ArrayList<>();
	private String[] columnNames = { "Name", "Completion" };
	private PropertyChangeSupport pcs = Pcs.pcs();
	private LegacyController controller;

	public SimilarFromModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		return artists.size();
	}

	@Override
	public int getColumnCount() {
		return columnNames.length;
	}

	public String getColumnName(int col) {
		return columnNames[col];
	}

	public Class<? extends Object> getColumnClass(int c) {
		return getValueAt(0, c).getClass();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		Artist artist = artists.get(rowIndex);
		switch (columnIndex) {
		case 0:
			return artist.getName();
		case 1:
			return controller.getCompletion(artist).toString();
		}
		return null;
	}

	public Artist getAt(int row) {
		return artists.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CONTROLLER_INITIALIZED) {
			controller = MainWindow.controller();
		} else if (evt.getPropertyName() == LegacyEvents.ARTIST_SELECTED) {
			this.artists = new ArrayList<Artist>(controller.getSimilarFrom((Artist) evt.getNewValue()));
			fireTableDataChanged();
		}
	}

}
