package com.mdelattre.music_network.view.playlist_song;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.LegacyController;
import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.view.MainWindow;

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.Playlist;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class PlaylistSongsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<PlaylistTrack> tracks = new ArrayList<>();
	private String[] columnNames = { "Name", "Tag", "Artist", "Album" };
	protected PropertyChangeSupport pcs = Pcs.pcs();
	private LegacyController controller;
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
		var value = getValueAt(0, c);
		if (value != null)
			return value.getClass();
		else
			return Class.class;
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		PlaylistTrack track = tracks.get(rowIndex);
		switch (columnIndex) {
		case 0:
			return track.getTrack().getName();
		case 1:
			return controller.getTagForTrack(controller.getTrack(track.getTrack().getId()));
		case 2:
			TrackSimplified trackSimplified = controller.getTrack(track.getTrack().getId());
			if (trackSimplified != null) {
				List<String> names = Arrays.asList(trackSimplified.getArtists()).stream()
						.map(artist -> artist.getName()).collect(Collectors.toList());
				return String.join(", ", names);
			} else {
				return "Track unknown";
			}
		case 3:
			Album album = controller.getAlbumForTrack(track.getTrack().getId());
			return album == null ? "N/A" : album.getName();
		}
		return null;
	}

	public PlaylistTrack getAt(int row) {
		return tracks.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CONTROLLER_INITIALIZED) {
			controller = MainWindow.controller();
		} else if (evt.getPropertyName() == LegacyEvents.PLAYLIST_SELECTED) {
			setPlaylist((Playlist) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.PLAYLIST_CHANGED) {
			if (playlist == (Playlist) evt.getNewValue())
				fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.ARTIST_CHANGED) {
			fireTableDataChanged();
		}
	}

	private void setPlaylist(Playlist playlist) {
		this.tracks.clear();
		if (playlist != null) {
			this.tracks.addAll(controller.getPlaylistTracks(playlist));
		}
		this.playlist = playlist;
		fireTableDataChanged();
	}

	public Playlist getPlaylist() {
		return playlist;
	}

	public void rotateTag(int row, boolean b) {
		controller.rotateTag(controller.getTrack(tracks.get(row).getTrack().getId()), b);
		fireTableRowsUpdated(row, row);
	}

}
