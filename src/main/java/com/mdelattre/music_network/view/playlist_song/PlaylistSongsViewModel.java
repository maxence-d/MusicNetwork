package com.mdelattre.music_network.view.playlist_song;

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
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Playlist;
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
			List<String> artists = model().getArtistsForTrack(track).stream().map(aa -> aa.getArtist().getName())
					.toList();
			return String.join(", ", artists);
		case 3:
			return track.getAlbum() == null ? "N/A" : track.getAlbum().getName();
		}
		return null;
	}

	public Track getAt(int row) {
		return tracks.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.PLAYLIST_SELECTED) {
			setPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.PLAYLIST_CHANGED) {
			if (playlist == (Playlist) evt.getNewValue())
				fireTableDataChanged();
		} else if (evt.getPropertyName() == Event.PlaylistsPatched) {
			((Collection<? extends Playlist>) evt.getNewValue()).forEach(p -> {
				if (this.playlist != null)
					if (this.playlist.getId().equals(p.getId()))
						setPlaylist(playlist);
			});
			fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.ARTIST_CHANGED) {
			fireTableDataChanged();
		} else if (evt.getPropertyName() == Event.TracksPatched) {
			List<Track> evttracks = (List<Track>) evt.getNewValue();
			evttracks.forEach(track -> {
				if (tracks.contains(track)) {
					tracks.set(tracks.indexOf(track), track);
					fireTableRowsUpdated(tracks.indexOf(track), tracks.indexOf(track));
				}
			});
		} else if (evt.getPropertyName() == Event.PlaylistsDeleted) {
			Playlist p = (Playlist) evt.getNewValue();
			if (this.playlist != null)
				if (this.playlist.getId().equals(p.getId())) {
					this.playlist = null;
					this.tracks.clear();
					fireTableDataChanged();
				}

		}
	}

	private void setPlaylist(Playlist playlist) {
		this.tracks.clear();
		if (playlist != null) {
			this.tracks.addAll(model().getTracksForPlaylist(playlist));
		}
		this.playlist = playlist;
		fireTableDataChanged();
	}

	public Playlist getPlaylist() {
		return playlist;
	}

}
