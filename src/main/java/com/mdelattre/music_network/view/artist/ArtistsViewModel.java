package com.mdelattre.music_network.view.artist;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.view.MainWindow;

import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Artist> artists = new ArrayList<>();
	private String[] columnNames = { "Artist" };
	private PropertyChangeSupport pcs = Pcs.pcs();

	public ArtistsViewModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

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
		var value = getValueAt(0, c);
		if (value != null)
			return value.getClass();
		else
			return Class.class;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		if (rowIndex >= artists.size())
			return null;
		switch (columnIndex) {
		case 0:
			return artists.get(rowIndex);
		}
		return null;
	}

	public Artist getAt(int row) {
		return artists.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CONTROLLER_INITIALIZED) {
			this.artists = MainWindow.controller().getArtists();
			fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.NEW_ARTIST) {
			Artist artist = (Artist) evt.getNewValue();
			this.artists.add(artist);
			fireTableRowsInserted(getRowCount() - 1, getRowCount() - 1);
		}
	}

	public int getIndexOf(Artist artist) {
		return artists.indexOf(artist);
	}

}
