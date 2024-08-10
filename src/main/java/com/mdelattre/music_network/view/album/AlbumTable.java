package com.mdelattre.music_network.view.album;

import static com.mdelattre.music_network.Main.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;

import org.apache.hc.core5.http.ParseException;

import com.mdelattre.music_network.Main;
import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Album;
import com.mdelattre.music_network.view.GuiEvents;

import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;

public class AlbumTable extends JTable implements PropertyChangeListener {

	private AlbumsViewModel albumTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private boolean hideComplete;

	public AlbumTable() {
		albumTableModel = new AlbumsViewModel();

		setModel(albumTableModel);
		setAutoCreateRowSorter(true);
		setFillsViewportHeight(true);

		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				if (getSelectedRowCount() == -1) {
					pcs.firePropertyChange(GuiEvents.ALBUM_SELECTED, null, null);
				} else if (getSelectedRowCount() == 1) {
					pcs.firePropertyChange(GuiEvents.ALBUM_SELECTED, null,
							albumTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
				} else {
					ArrayList<Album> albums = getSelectedAlbums();
					pcs.firePropertyChange(GuiEvents.ALBUMS_SELECTED, null, albums);
				}
			}
		});

		final JPopupMenu popupMenu = new JPopupMenu();

		JMenuItem completeMenu = new JMenuItem("Mark as completed");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = getSelectedRows();
				for (int row : rows) {
					pcs.firePropertyChange(LegacyEvents.ALBUM_COMPLETED, null,
							albumTableModel.getAt(convertRowIndexToModel(row)));
				}
			}
		});
		popupMenu.add(completeMenu);

		JMenuItem createPlaylistMenu = new JMenuItem("Create playlist");
		createPlaylistMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = getSelectedRows();
				for (int row : rows) {
					try {
						controller().createPlaylistForAlbum(albumTableModel.getAt(convertRowIndexToModel(row)), false);
					} catch (ParseException | SpotifyWebApiException | SQLException | IOException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}

				}
			}
		});
		popupMenu.add(createPlaylistMenu);

		JMenuItem playMenu = new JMenuItem("Play album");
		playMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (getSelectedRowCount() == 1) {
					pcs.firePropertyChange(LegacyEvents.PLAY_ALBUM, null,
							albumTableModel.getAt(convertRowIndexToModel(getSelectedRow())));
				} else {
					pcs.firePropertyChange(LegacyEvents.PLAY_ALBUMS, null, getSelectedAlbums());
				}
			}
		});
		popupMenu.add(playMenu);

		setComponentPopupMenu(popupMenu);

		setFilters();
		pcs.addPropertyChangeListener(this);
	}

	@SuppressWarnings("unchecked")
	private void setFilters() {

		RowFilter<AlbumsViewModel, Integer> completeFilter = new RowFilter<AlbumsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends AlbumsViewModel, ? extends Integer> entry) {
				if (hideComplete == false)
					return true;

				Album album = entry.getModel().getAt(entry.getIdentifier());
				if (album.getCompletion() == 100)
					return false;
				else
					return true;
			}
		};

		List<RowFilter<AlbumsViewModel, Integer>> filters = new ArrayList<>();
		filters.add(completeFilter);

		((TableRowSorter<AlbumsViewModel>) getRowSorter()).setRowFilter(RowFilter.andFilter(filters));
	}

	public AlbumsViewModel getModel() {
		return albumTableModel;
	}

	private ArrayList<Album> getSelectedAlbums() {
		ArrayList<Album> albums = new ArrayList<Album>();
		for (int row : getSelectedRows()) {
			albums.add(albumTableModel.getAt(convertRowIndexToModel(row)));
		}
		return albums;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.CB_HIDE_COMPLETE) {
			hideComplete = (boolean) evt.getNewValue();
			albumTableModel.fireTableDataChanged();
		}
	}
}
