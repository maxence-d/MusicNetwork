package com.mdelattre.music_network.view;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.model.Model;

import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;

public class AlbumsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private Model model;
	private List<AlbumSimplified> albums;
	private String[] columnNames = { "Id", "Name" };

	public void setModel(Collection<AlbumSimplified> albums) {
		this.albums = new ArrayList<AlbumSimplified>(albums);
		fireTableDataChanged();
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		return albums.size();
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
		case 0:
			return albums.get(rowIndex).getId();
		case 1:
			return albums.get(rowIndex).getName();
		}
		return null;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.MODEL_LOADED) {
			Model model = (Model) evt.getNewValue();
			this.model = model;
		}

	}

}
