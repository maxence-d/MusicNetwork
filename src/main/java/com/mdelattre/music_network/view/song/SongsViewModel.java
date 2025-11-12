package com.mdelattre.music_network.view.song;

import static com.mdelattre.music_network.Main.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Track;
import com.mdelattre.music_network.view.GuiEvents;

import madeutils.MadeException;

public class SongsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Track> tracks = new ArrayList<>();
	private String[] columnNames = { "Id", "Name", "Tag", "Album", "Artists" };
	protected PropertyChangeSupport pcs = Pcs.pcs();

	public SongsViewModel() {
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
		try {
			switch (columnIndex) {
			case 0:
				return track.getId();
			case 1:
				return track.getName();
			case 2:
				return track.getTag();
			case 3:
				if (track.getAlbum() != null)
					return track.getAlbum().getName();
				else
					return "Album not fetched yet";
			case 4:
				List<String> artists;

				artists = model().getArtistsForTrack(track).stream().map(at -> at.getName()).toList();

				var label = String.join(", ", artists);
				return label;
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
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
			if (evt.getPropertyName() == GuiEvents.ALBUM_SELECTED) {
				if (evt.getNewValue() == null) {
					clear();
				} else {
					Album album = (Album) evt.getNewValue();
					clear();
					tracks.addAll(album.getTracks());
					fireTableDataChanged();
				}
			} else if (evt.getPropertyName() == GuiEvents.ARTIST_SELECTED) {
				Artist artist = (Artist) evt.getNewValue();
				clear();
				if (artist != null) {
					tracks.addAll(model().getTracksForArtist(artist));
					fireTableDataChanged();
				}
			} else if (evt.getPropertyName() == GuiEvents.ARTISTS_SELECTED) {
				clear();
				List<Artist> artists = (List<Artist>) evt.getNewValue();
				artists.forEach(artist -> {
					try {
						tracks.addAll(model().getTracksForArtist(artist));
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				});
				tracks = new ArrayList<Track>(tracks.stream().distinct().toList());
				fireTableDataChanged();
			} else if (evt.getPropertyName() == Event.ModelUpdated) {
				if (evt.getNewValue() instanceof Track track) {
					int row = tracks.indexOf(track);
					if (row != -1) {
						tracks.set(row, track);
						fireTableRowsUpdated(row, row);
					}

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
