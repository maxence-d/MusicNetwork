package com.mdelattre.music_network.view.playlist;

import static com.mdelattre.music_network.Main.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.Tags;
import com.mdelattre.music_network.model.Playlist;
import com.mdelattre.music_network.model.Track;
import com.mdelattre.music_network.view.GuiEvents;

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
			return String.format("%d%%", getCompletion(playlist));
		}
		return null;
	}

	private int getCompletion(Playlist playlist) {
		int total = 0, know = 0;
		for (Track track : model().getTracksForPlaylist(playlist)) {
			if (track.getTag() != Tags.NEW)
				know++;
			total++;
		}
		return 100 * know / total;
	}

	public Playlist getAt(int row) {
		return playlists.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == GuiEvents.PLAYLISTS_SELECTED) {
			if (evt.getNewValue() == null) {
				clear();
			} else {
				List<Playlist> playlists = (List<Playlist>) evt.getNewValue();
				clear();
				this.playlists.addAll(playlists);
				fireTableDataChanged();
			}
		} else if (evt.getPropertyName() == Event.PlaylistsAdded) {
			playlists.addAll((Collection<? extends Playlist>) evt.getNewValue());
			if (getRowCount() > 0)
				fireTableRowsInserted(getRowCount() - playlists.size(), getRowCount() - 1);
		} else if (evt.getPropertyName() == Event.BackendReady) {
			clear();
			playlists.addAll(model().getPlaylists());
			fireTableDataChanged();
		} else if (evt.getPropertyName() == GuiEvents.PLAYLIST_CHANGED) {
			Playlist playlist = (Playlist) evt.getNewValue();
			fireTableRowsUpdated(playlists.indexOf(playlist), playlists.indexOf(playlist));
		}
	}

	private void clear() {
		playlists.clear();
		fireTableDataChanged();
	}

}
