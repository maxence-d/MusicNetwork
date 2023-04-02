package com.mdelattre.music_network.view.playlist;

import static com.mdelattre.music_network.Main.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.events.Event;
import com.mdelattre.music_network.controller.events.PlaylistAddedEvent;
import com.mdelattre.music_network.controller.events.PlaylistPatchedEvent;
import com.mdelattre.music_network.controller.events.PlaylistsAddedEvent;
import com.mdelattre.music_network.model.Playlist;

import madeutils.MadeException;

public class PlaylistsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Playlist> playlists = new ArrayList<>();
	private String[] columnNames = { "Id", "Owner", "Name", "Songs", "Completion" };
	private PropertyChangeSupport pcs = Pcs.pcs();

	public PlaylistsViewModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

	@Override
	public int getRowCount() {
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
			return playlist.getOwner();
		case 2:
			return playlist.getName();
		case 3:
			return model().getTracksForPlaylist(playlist).size();
		case 4:
			return 0;
		}
		return null;
	}

	public Playlist getAt(int row) {
		return playlists.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		try {
			if (!(evt.getNewValue() instanceof Event)) {
			} else {
				Event e = (Event) evt.getNewValue();
				if (evt.getNewValue() instanceof PlaylistAddedEvent) {
					playlists.add(e.as(PlaylistAddedEvent.class).playlist);
					fireTableRowsInserted(getRowCount() - 1, getRowCount() - 1);
				} else if (evt.getNewValue() instanceof PlaylistsAddedEvent) {
					playlists.addAll(e.as(PlaylistsAddedEvent.class).playlists);
					if (getRowCount() > 0)
						fireTableRowsInserted(getRowCount() - playlists.size(), getRowCount() - 1);
				} else if (evt.getNewValue() instanceof PlaylistPatchedEvent) {
					int index = playlists.indexOf(e.as(PlaylistPatchedEvent.class).playlist);
					if (index != -1)
						fireTableRowsUpdated(index, index);
				}
			}
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}
	}

}
