package com.mdelattre.music_network.view.playlist;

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

import se.michaelthelin.spotify.model_objects.specification.Playlist;

public class PlaylistsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Playlist> playlists = new ArrayList<>();
	private String[] columnNames = { "Id", "Owner", "Name", "Songs", "Completion" };
	private PropertyChangeSupport pcs = Pcs.pcs();
	private LegacyController controller;

	public PlaylistsViewModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

	@Override
	public int getRowCount() {
		// TODO Auto-generated method stub
		return playlists.size();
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
		if (rowIndex >= playlists.size())
			return null;
		Playlist playlist = playlists.get(rowIndex);
		switch (columnIndex) {
		case 0:
			return playlist.getId();
		case 1:
			return playlist.getOwner().getDisplayName();
		case 2:
			return playlist.getName();
		case 3:
			return controller.getPlaylistTracks(playlist).size();
		case 4:
			return controller.getCompletion(playlist).toString();
		}
		return null;
	}

	public Playlist getAt(int row) {
		return playlists.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CONTROLLER_INITIALIZED) {
			controller = MainWindow.controller();
			this.playlists = MainWindow.controller().getPlaylists();
			if (getRowCount() > 0)
				fireTableRowsInserted(0, getRowCount() - 1);
		} else if (evt.getPropertyName() == LegacyEvents.NEW_PLAYLIST) {
			Playlist playlist = (Playlist) evt.getNewValue();
			this.playlists.add(playlist);
			fireTableRowsInserted(getRowCount() - 1, getRowCount() - 1);
		} else if (evt.getPropertyName() == LegacyEvents.UPDATED_PLAYLIST) {
			Playlist playlist = (Playlist) evt.getNewValue();
			var rowIndex = playlists.indexOf(playlist);
			fireTableRowsUpdated(rowIndex, rowIndex);
		} else if (evt.getPropertyName() == LegacyEvents.PLAYLIST_CHANGED) {
			Playlist playlist = (Playlist) evt.getNewValue();
			var rowIndex = playlists.indexOf(playlist);
			fireTableRowsUpdated(rowIndex, rowIndex);
			fireTableDataChanged();
		}
	}

}
