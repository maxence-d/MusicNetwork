package com.mdelattre.music_network.view.song;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.LegacyController;
import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.view.MainWindow;

import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class SongsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<TrackSimplified> tracks = new ArrayList<>();
	private String[] columnNames = { "Id", "Name", "Tag", "Album", "Artists" };
	protected PropertyChangeSupport pcs = Pcs.pcs();
	private LegacyController controller;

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

	public Class<? extends Object> getColumnClass(int c) {
		return getValueAt(0, c).getClass();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		TrackSimplified track = tracks.get(rowIndex);
		switch (columnIndex) {
		case 0:
			return track.getId();
		case 1:
			return track.getName();
		case 2:
			return controller.getTagForTrack(track);
		case 3:
			return controller.getAlbumForTrack(track).getName();
		case 4:
			var artists = Arrays.stream(track.getArtists()).map(artist -> artist.getName()).toList();
			var label = String.join(", ", artists);
			return label;
		}
		return null;
	}

	public TrackSimplified getAt(int row) {
		return tracks.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CONTROLLER_INITIALIZED) {
			controller = MainWindow.controller();
		} else if (evt.getPropertyName() == LegacyEvents.ALBUM_SELECTED) {
			setAlbumSongs((Album) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.ALBUMS_SELECTED) {
			this.tracks.clear();
			List<Album> albums = (ArrayList<Album>) (evt.getNewValue());
			albums.stream().forEach(album -> addAlbum(album));
		} else if (evt.getPropertyName() == LegacyEvents.TRACK_CHANGED) {
			int row = tracks.indexOf(evt.getNewValue());
			if (row > -1)
				fireTableCellUpdated(row, 2);
		} else if (evt.getPropertyName() == LegacyEvents.TRACKLIST_SET) {
			List<TrackSimplified> tracks = (List<TrackSimplified>) evt.getNewValue();
			this.tracks.clear();
			this.tracks.addAll(tracks);
			fireTableDataChanged();
		} else if (evt.getPropertyName() == LegacyEvents.ARTIST_SELECTED) {
			this.tracks.clear();
			fireTableDataChanged();
		}
	}

	public void setAlbumSongs(Album album) {
		this.tracks.clear();
		if (album != null)
			this.tracks.addAll(Arrays.asList(album.getTracks().getItems()));
		fireTableDataChanged();
	}

	public void addAlbum(Album album) {
		int size = album.getTracks().getItems().length;
		this.tracks.addAll(Arrays.asList(album.getTracks().getItems()));
		fireTableRowsInserted(tracks.size() - size, tracks.size());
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
