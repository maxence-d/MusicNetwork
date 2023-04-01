package com.mdelattre.music_network.view.song;

import static com.mdelattre.music_network.Main.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.events.Event;
import com.mdelattre.music_network.controller.events.TrackPatchedEvent;
import com.mdelattre.music_network.legacy.LegacyController;
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Track;

import madeutils.MadeException;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class SongsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Track> tracks = new ArrayList<>();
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
		Track track = tracks.get(rowIndex);
		switch (columnIndex) {
		case 0:
			return track.getId();
		case 1:
			return track.getName();
		case 2:
			return track.getTag();
		case 3:
			return track.getAlbum().getName();
		case 4:
			List<String> artists;
			try {
				artists = model().getArtistsForTrack(track).stream().map(at -> at.getArtist().getName()).toList();
				var label = String.join(", ", artists);
				return label;
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return "";
		}
		return null;
	}

	public Track getAt(int row) {
		return tracks.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		try {
			if (!(evt.getNewValue() instanceof Event)) {
				if (evt.getPropertyName() == LegacyEvents.ALBUM_SELECTED) {
					clear();
					addAlbum((Album) evt.getNewValue());
				} else if (evt.getPropertyName() == LegacyEvents.ALBUMS_SELECTED) {
					clear();
					((ArrayList<Album>) evt.getNewValue()).stream().forEach(album -> addAlbum(album));
				} else if (evt.getPropertyName() == LegacyEvents.TRACKLIST_SET) {
					clear();
					List<TrackSimplified> tracks = (List<TrackSimplified>) evt.getNewValue();
					// this.tracks.addAll(tracks);
					fireTableDataChanged();
				} else if (evt.getPropertyName() == LegacyEvents.ARTIST_SELECTED) {
					this.tracks.clear();
					fireTableDataChanged();
				}
			} else {
				Event e = (Event) evt.getNewValue();
				if (evt.getNewValue() instanceof TrackPatchedEvent) {
					int index = tracks.indexOf(e.as(TrackPatchedEvent.class).track);
					if (index != -1)
						fireTableRowsUpdated(index, index);
				}
			}
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}

	}

	public void addAlbum(Album album) {
		this.tracks.addAll(album.getTracks());
		fireTableRowsInserted(tracks.size() - album.getTracks().size(), tracks.size());
	}

	public void clear() {
		this.tracks.clear();
		fireTableDataChanged();
	}

	public void rotateTag(int row, boolean b) {
		// controller.rotateTag(tracks.get(row), b);
		fireTableCellUpdated(row, 2);
	}

}
