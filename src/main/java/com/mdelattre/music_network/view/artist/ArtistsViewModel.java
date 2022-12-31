package com.mdelattre.music_network.view.artist;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Events;

import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private Controller controller;
	private List<Artist> artists = new ArrayList<>();
	private String[] columnNames = { "Id", "Name" };

	@Override
	public int getRowCount() {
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
		switch (columnIndex) {
		case -1:
			return artists.get(rowIndex);
		case 0:
			return artists.get(rowIndex).getId();
		case 1:
			return artists.get(rowIndex).getName();
		}
		return null;
	}

	public Artist getAt(int row) {
		return artists.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.CONTROLLER_INITIALIZED) {
			Controller controller = (Controller) evt.getNewValue();
			this.controller = controller;
			this.artists = controller.getArtists();
			fireTableRowsInserted(0, getRowCount() - 1);
		} else if (evt.getPropertyName() == Events.NEW_ARTIST) {
			Artist artist = (Artist) evt.getNewValue();
			this.artists.add(artist);
			fireTableRowsInserted(getRowCount() - 1, getRowCount() - 1);
		}
	}

}
