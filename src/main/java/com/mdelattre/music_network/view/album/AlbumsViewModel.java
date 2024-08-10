package com.mdelattre.music_network.view.album;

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
import com.mdelattre.music_network.view.GuiEvents;

public class AlbumsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private Artist artist;
	private List<Album> albums = new ArrayList<>();
	private String[] columnNames = { "Name", "Tracks", "Completion", "Date" };
	private PropertyChangeSupport pcs = Pcs.pcs();

	public AlbumsViewModel() {
		super();
		pcs.addPropertyChangeListener(this);
	}

	@Override
	public int getRowCount() {
		return albums.size();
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
		if (rowIndex >= albums.size())
			return null;
		switch (columnIndex) {
		case 0:
			return albums.get(rowIndex).getName();
		case 1:
			return albums.get(rowIndex).getTracksCount();
		case 2:
			return String.format("%d%%", albums.get(rowIndex).getCompletion());
		case 3:
			return albums.get(rowIndex).getDate();
		}

		return null;
	}

	public Album getAt(int row) {
		return albums.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		try {
			if (evt.getPropertyName() == GuiEvents.ARTIST_SELECTED) {
				if (evt.getNewValue() == null) {
					artist = null;
					albums.clear();
				} else {
					artist = (Artist) evt.getNewValue();
					albums.clear();
					model().getAlbumsForArtist(artist).forEach(aa -> albums.add(aa));
					fireTableDataChanged();
				}
			} else if (evt.getPropertyName() == GuiEvents.ARTISTS_SELECTED) {
				clear();
				List<Artist> artists = (List<Artist>) evt.getNewValue();
				artists.forEach(artist -> {
					try {
						model().getAlbumsForArtist(artist).forEach(aa -> albums.add(aa));
					} catch (SQLException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				});
				fireTableDataChanged();
			} else if (evt.getPropertyName() == Event.AlbumsPatched) {
				List<Album> albums = (List<Album>) evt.getNewValue();
				albums.forEach(album -> {
					int index = this.albums.indexOf(album);
					if (index != -1) {
						this.albums.set(index, album);
						fireTableRowsUpdated(index, index);
					}
						
				});
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void clear() {
		albums.clear();
		fireTableDataChanged();
	}

}
