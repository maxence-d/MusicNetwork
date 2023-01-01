package com.mdelattre.music_network.view;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.controller.Pcs;

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class SongsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private Controller controller;
	private List<TrackSimplified> tracks = new ArrayList<>();
	private String[] columnNames = { "Id", "Name", "Tag" };
	private PropertyChangeSupport pcs = Pcs.pcs();

	public SongsViewModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		return tracks.size();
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
			return tracks.get(rowIndex);
		case 0:
			return tracks.get(rowIndex).getId();
		case 1:
			return tracks.get(rowIndex).getName();
		case 2:
			return controller.getTagForTrack(tracks.get(rowIndex));
		}
		return null;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.CONTROLLER_INITIALIZED) {
			Controller controller = (Controller) evt.getNewValue();
			this.controller = controller;
		} else if (evt.getPropertyName() == Events.ALBUM_SELECTED) {
		}
	}

	public void setSongs(List<TrackSimplified> tracks) {
		this.tracks.clear();
		this.tracks.addAll(tracks);
		fireTableDataChanged();
	}

	public void setAlbumSongs(Album album) {
		this.tracks.clear();
		this.tracks.addAll(Arrays.asList(album.getTracks().getItems()));
		fireTableDataChanged();
	}

	public void clear() {
		this.tracks.clear();
		fireTableDataChanged();
	}

	public void rotateTag(int row, boolean b) {
		controller.rotateTag(tracks.get(row), b);
		fireTableCellUpdated(row, 2);
	}

}
