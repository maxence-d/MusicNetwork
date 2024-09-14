package com.mdelattre.music_network.view.album;

import static com.mdelattre.music_network.Main.model;
import static com.mdelattre.music_network.view.GuiEvents.*;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.view.GuiEvents;

public class AlbumsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private Map<Album, Integer> albums = new HashMap<>();
	private List<Album> albumList = new ArrayList<>();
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
			return albumList.get(rowIndex).getName();
		case 1:
			return albumList.get(rowIndex).getTracksCount();
		case 2:
			return String.format("%d%%", albumList.get(rowIndex).getCompletion());
		case 3:
			return albumList.get(rowIndex).getDate();
		}

		return null;
	}

	public Album getAt(int row) {
		return albumList.get(row);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		try {
			final String name = evt.getPropertyName();

			switch (name) {
			case ARTISTS_SELECTED:
				albums.clear();
				albumList.clear();
				List<Artist> artists = (List<Artist>) evt.getNewValue();
				for (var artist : artists) {
					var als = model().getAlbumsForArtist(artist);
					als.forEach(album -> {
						albums.put(album, albums.size());
						albumList.add(album);
					});
				}
				fireTableDataChanged();
				break;
			}

			if (evt.getPropertyName() == Event.ModelAdded) {
				var item = evt.getNewValue();
				if ((item instanceof Album album) && (!albums.containsKey(album))) {
					albums.put(album, albums.size());
					albumList.add(album);
					fireTableRowsInserted(albums.size() - 1, albums.size() - 1);
				}
			}
			if (evt.getPropertyName() == Event.ModelUpdated) {
				var item = evt.getNewValue();
				if ((item instanceof Album album) && (albums.containsKey(album))) {
					Integer index = albums.get(album);
					albumList.set(index, album);
					albums.remove(album);
					albums.put(album, index);
					
					fireTableRowsUpdated(albums.get(album), albums.get(album));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

	}
}
