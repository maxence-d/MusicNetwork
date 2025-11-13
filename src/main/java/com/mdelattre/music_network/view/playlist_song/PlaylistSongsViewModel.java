package com.mdelattre.music_network.view.playlist_song;

import static com.mdelattre.music_network.Main.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.PlaylistTrack;
import com.mdelattre.music_network.model.Track;

public class PlaylistSongsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Track> tracks = new ArrayList<>();
	private String[] columnNames = { "Name", "Tag", "Artist", "Album" };
	protected PropertyChangeSupport pcs = Pcs.pcs();
	private Playlist playlist;

	public PlaylistSongsViewModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

	@Override
	public int getRowCount() {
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
		var value = getValueAt(0, c);
		if (value != null)
			return value.getClass();
		else
			return Class.class;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		if (rowIndex >= tracks.size())
			return null;
		Track track = tracks.get(rowIndex);
		switch (columnIndex) {
		case 0:
			return track.getName();
		case 1:
			return track.getTag();
		case 2:
			return String.join(", ", track.getArtistNames());
		case 3:
			return track.getAlbum() == null ? "N/A" : track.getAlbum().getName();
		}
		return null;
	}

	public Track getAt(int row) {
		return tracks.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.PLAYLIST_SELECTED) {
			setPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == Event.ModelUpdated) {
			if (evt.getNewValue() instanceof Track track) {
				int row = tracks.indexOf(track);
				if (row != -1) {
					tracks.set(row, track);
					fireTableRowsUpdated(row, row);
				}
			}
		} else if (evt.getPropertyName() == Event.ModelDeleted) {
			if (evt.getNewValue() instanceof PlaylistTrack pt) {
				int row = tracks.indexOf(pt.getTrack());
				if (row != -1) {
					tracks.remove(row);
					fireTableRowsDeleted(row, row);
				}
			}
		}
	}

	private void setPlaylist(Playlist playlist) {
		this.tracks.clear();
		try {
			if (playlist != null) {
				this.tracks.addAll(model().getTracksForPlaylist(playlist));
			}
			this.playlist = playlist;
		} catch (Exception e) {
			// TODO: handle exception
		}
		fireTableDataChanged();
	}

	public Playlist getPlaylist() {
		return playlist;
	}

}
