package com.mdelattre.music_network.view;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Events;

import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private Controller controller;
	private List<Artist> artists = new ArrayList<>();
	private String[] columnNames = { "Id", "Name" };

	public void setModel(Collection<Artist> artists) {
		this.artists = new ArrayList<Artist>(artists);
		fireTableDataChanged();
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

	@SuppressWarnings("unchecked")
	public Class getColumnClass(int c) {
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

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.CONTROLLER_INITIALIZED) {
			Controller controller = (Controller) evt.getNewValue();
			this.controller = controller;
			this.artists = controller.getArtists();
		} else if (evt.getPropertyName() == Events.NEW_ARTIST) {
			Artist artist = (Artist) evt.getNewValue();
			this.artists.add(artist);
			fireTableDataChanged();
		}
	}

}
