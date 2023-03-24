package com.mdelattre.music_network.view.album;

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

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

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
		var value =  getValueAt(0, c);
		if (value != null) 
			return value.getClass();
		else
			return Class.class;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		if (rowIndex >= albums.size()) 
			return null ;
		switch (columnIndex) {
		case 0:
			return albums.get(rowIndex);
		case 1:
			return albums.get(rowIndex).getTracks().getItems().length;
		}
			
		return null;
	}

	public Album getAt(int row) {
		return albums.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CONTROLLER_INITIALIZED) {
			controller = MainWindow.controller();
		} else if (evt.getPropertyName() == LegacyEvents.TRACK_CHANGED) {
			TrackSimplified track = (TrackSimplified) evt.getNewValue();
			int row = albums.indexOf(controller.getAlbumForTrack(track));
			fireTableRowsUpdated(row, row);
		} else if (evt.getPropertyName() == LegacyEvents.ARTIST_SELECTED) {
			Artist artist = (Artist) evt.getNewValue();
			albums = new ArrayList<Album>(controller.getAlbumsForArtist(artist));
			fireTableDataChanged();
		}
	}

	public void clear() {
		albums.clear();
		fireTableDataChanged();
	}

}
