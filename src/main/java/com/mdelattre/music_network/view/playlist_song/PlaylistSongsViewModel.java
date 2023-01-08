package com.mdelattre.music_network.view.playlist_song;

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
import com.mdelattre.music_network.view.MainWindow;

import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;

public class PlaylistSongsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<PlaylistTrack> tracks = new ArrayList<>();
	private String[] columnNames = { "Id", "Name", "Tag", "Album" };
	protected PropertyChangeSupport pcs = Pcs.pcs();
	private Controller controller;
	private Playlist playlist;

	public PlaylistSongsViewModel() {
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

	public Class<? extends Object> getColumnClass(int c) {
		return getValueAt(0, c).getClass();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		PlaylistTrack track = tracks.get(rowIndex);
		switch (columnIndex) {
		case 0:
			return track.getTrack().getId();
		case 1:
			return track.getTrack().getName();
		case 2:
			return "NA";// controller.getTagForTrack(track.getTrack());
		case 3:
			return "NA";
		}
		return null;
	}

	public PlaylistTrack getAt(int row) {
		return tracks.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.CONTROLLER_INITIALIZED) {
			controller = MainWindow.controller();
		} else if (evt.getPropertyName() == Events.PLAYLIST_SELECTED) {
			setPlaylist((Playlist) evt.getNewValue());
		}
	}

	private void setPlaylist(Playlist playlist) {
		this.tracks.clear();
		if (playlist != null)
			this.tracks.addAll(Arrays.asList(playlist.getTracks().getItems()));
		this.playlist = playlist;
		fireTableDataChanged();
	}

	public Playlist getPlaylist() {
		return playlist;
	}

}
