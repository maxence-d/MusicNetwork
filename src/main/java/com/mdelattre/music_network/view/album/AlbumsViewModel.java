package com.mdelattre.music_network.view.album;

import static com.mdelattre.music_network.Main.model;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.events.AlbumAddedEvent;
import com.mdelattre.music_network.controller.events.AlbumPatchedEvent;
import com.mdelattre.music_network.controller.events.Event;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.view.GuiEvents;

import madeutils.MadeException;

public class AlbumsViewModel extends AbstractTableModel implements PropertyChangeListener {

	private Artist artist;
	private List<Album> albums = new ArrayList<>();
	private String[] columnNames = { "Name", "Tracks" };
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
			return albums.get(rowIndex).getTracks().size();
		}

		return null;
	}

	public Album getAt(int row) {
		return albums.get(row);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		try {
			if (!(evt.getNewValue() instanceof Event)) {
				if (evt.getPropertyName() == GuiEvents.ARTIST_SELECTED) {
					if (evt.getNewValue() == null) {
						artist = null;
						albums.clear();
					} else if (artist != evt.getNewValue()) {
						artist = (Artist) evt.getNewValue();
						albums.clear();
						model().getAlbumsForArtist(artist).forEach(aa -> albums.add(aa.getAlbum()));
						fireTableDataChanged();
					}
				}
			} else {
				Event e = (Event) evt.getNewValue();
				if (evt.getNewValue() instanceof AlbumAddedEvent) {
					Album album = e.as(AlbumAddedEvent.class).album;
					if (model().getArtistsForAlbum(album).contains(artist)) {
						albums.add(album);
						fireTableRowsInserted(getRowCount() - 1, getRowCount() - 1);
					}
				} else if (evt.getNewValue() instanceof AlbumPatchedEvent) {
					int index = albums.indexOf(e.as(AlbumPatchedEvent.class).album);
					if (index != -1)
						fireTableRowsUpdated(index, index);
				}
			}
		} catch (Exception e) {
			throw new MadeException(e.getMessage());
		}

	}

	public void clear() {
		albums.clear();
		fireTableDataChanged();
	}

}
