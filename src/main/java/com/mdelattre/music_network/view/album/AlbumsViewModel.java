package com.mdelattre.music_network.view.album;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.events.AlbumAddedEvent;
import com.mdelattre.music_network.controller.events.AlbumPatchedEvent;
import com.mdelattre.music_network.controller.events.Event;
import com.mdelattre.music_network.legacy.LegacyController;
import com.mdelattre.music_network.model.Album;

public class AlbumsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Album> albums = new ArrayList<>();
	private String[] columnNames = { "Name", "Tracks" };
	private PropertyChangeSupport pcs = Pcs.pcs();
	private LegacyController controller;

	public AlbumsViewModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

	@Override
	public int getRowCount() {
		return albums.size();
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
		if (rowIndex >= albums.size())
			return null;
		switch (columnIndex) {
		case 0:
			return albums.get(rowIndex);
		case 1:
			return albums.get(rowIndex).getTracks().size();
		}

		return null;
	}

	public Album getAt(int row) {
		return albums.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {

		if (!(evt.getNewValue() instanceof Event))
			return;
		Event e = (Event) evt.getNewValue();

		if (evt.getNewValue() instanceof AlbumAddedEvent) {
			// albums.add(e.as(AlbumAddedEvent.class).album);
			// fireTableRowsInserted(getRowCount() - 1, getRowCount() - 1);
		} else if (evt.getNewValue() instanceof AlbumPatchedEvent) {
			int index = albums.indexOf(e.as(AlbumAddedEvent.class).album);
			if (index != -1)
				fireTableRowsUpdated(index, index);
		}

	}

	public void clear() {
		albums.clear();
		fireTableDataChanged();
	}

}
