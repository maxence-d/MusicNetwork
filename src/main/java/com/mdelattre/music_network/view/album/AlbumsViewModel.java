package com.mdelattre.music_network.view.album;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.controller.Tags;

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class AlbumsViewModel extends AbstractTableModel implements PropertyChangeListener {

	protected Controller controller;
	private List<Album> albums = new ArrayList<>();
	private String[] columnNames = { "Name" };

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
		return getValueAt(0, c).getClass();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		switch (columnIndex) {
		case 0:
			return albums.get(rowIndex);
		case 3:
			int listened = 0;
			Album album = albums.get(rowIndex);

			for (TrackSimplified track : Arrays.asList(album.getTracks().getItems())) {
				if (controller.getTagForTrack(track) != Tags.NEW) {
					listened += 1;
				}
			}
			return String.format("%d%%", 100 * listened / album.getTracks().getItems().length);
		}
		return null;
	}

	public Album getAt(int row) {
		return albums.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.CONTROLLER_INITIALIZED) {
			Controller controller = (Controller) evt.getNewValue();
			this.controller = controller;
		} else if (evt.getPropertyName() == Events.TRACK_CHANGED) {
			TrackSimplified track = (TrackSimplified) evt.getNewValue();
			int row = albums.indexOf(controller.getAlbumForTrack(track));
			fireTableRowsUpdated(row, row);
		} else if (evt.getPropertyName() == Events.ARTIST_SELECTED) {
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
