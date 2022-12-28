package com.mdelattre.music_network.view;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Events;

import se.michaelthelin.spotify.model_objects.specification.AlbumSimplified;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class AlbumsViewModel extends AbstractTableModel implements PropertyChangeListener {

	protected Controller controller;
	private List<AlbumSimplified> albums = new ArrayList<>();
	private String[] columnNames = { "Id", "Name", "Type" };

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
		case -1:
			return albums.get(rowIndex);
		case 0:
			return albums.get(rowIndex).getId();
		case 1:
			return albums.get(rowIndex).getName();
		case 2:
			return albums.get(rowIndex).getAlbumType();
		}
		return null;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.CONTROLLER_INITIALIZED) {
			Controller controller = (Controller) evt.getNewValue();
			this.controller = controller;
		}

	}

	public void setArtist(Artist artist) {
		albums = new ArrayList<AlbumSimplified>(controller.getAlbumSimplifiedForArtist(artist));
		fireTableDataChanged();
	}

}
