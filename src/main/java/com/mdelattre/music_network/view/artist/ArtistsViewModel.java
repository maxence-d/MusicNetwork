package com.mdelattre.music_network.view.artist;

import static com.mdelattre.music_network.Main.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.model.Artist;

public class ArtistsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private List<Artist> artists = new ArrayList<>();
	private String[] columnNames = { "Artist", "New Tracks", "Placeholder", "Playlists Extracted", "Tracks" };
	private PropertyChangeSupport pcs = Pcs.pcs();

	public ArtistsViewModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

	@Override
	public int getRowCount() {
		return artists.size();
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
		if (rowIndex >= artists.size())
			return null;
		switch (columnIndex) {
		case 0:
			return artists.get(rowIndex).getName();
		case 1:
			return artists.get(rowIndex).getNewTracks();
		case 2:
			return Boolean.valueOf(artists.get(rowIndex).isShallow()).toString();
		case 3:
			return Boolean.valueOf(artists.get(rowIndex).isPlaylistExtracted()).toString();
		case 4:
			return artists.get(rowIndex).getTracksCount();
		}
		return null;
	}

	public Artist getAt(int row) {
		return artists.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Event.ArtistsAdded) {
			artists.addAll((Collection<? extends Artist>) evt.getNewValue());
			if (getRowCount() > 0)
				fireTableRowsInserted(getRowCount() - artists.size(), getRowCount() - 1);
		} else if (evt.getPropertyName() == Event.ArtistsPatched) {
			List<Artist> patched = (List<Artist>) evt.getNewValue();
			patched.forEach(artist -> {
				int index = this.artists.indexOf(artist);
				if (index != -1) {
					artists.set(index, artist);
					fireTableRowsUpdated(index, index);
				}
			});
		} else if (evt.getPropertyName() == Event.BackendReady) {
			artists.clear();
			try {
				artists.addAll(model().getAll(Artist.class));
				fireTableDataChanged();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		} else if (evt.getPropertyName() == Event.ModelAdded) {
			var item = evt.getNewValue();
			if ((item instanceof Artist artist) && (!artists.contains(artist))) {
				artists.add(artist);
				fireTableRowsInserted(artists.size() - 1, artists.size() - 1);
			}
		} else if (evt.getPropertyName() == Event.ModelUpdated) {
			if (evt.getNewValue() instanceof Artist artist) {
				int row = getIndexOf(artist);
				if (row != -1) {
					artists.set(row, artist);
					fireTableRowsUpdated(row, row);
				}

			}
		}
	}

	public int getIndexOf(Artist artist) {
		return artists.indexOf(artist);
	}

}
