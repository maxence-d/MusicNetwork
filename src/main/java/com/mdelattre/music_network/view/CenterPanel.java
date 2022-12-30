package com.mdelattre.music_network.view;

import java.awt.BorderLayout;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Events;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class CenterPanel extends JPanel implements PropertyChangeListener {
	static MadeLogger logger = MadeUtils.getLogger();
	private JTable artistTable;
	protected ArtistsViewModel artistTableModel;
	private JTable albumTable;
	protected AlbumsViewModel albumTableModel;
	private JTable songTable;
	protected SongsViewModel songTableModel;
	private Controller controller;

	public CenterPanel() {
		setLayout(new BorderLayout(0, 0));
		JPanel panel = new JPanel();
		add(panel, BorderLayout.CENTER);

		artistTable = new JTable();
		JScrollPane artistScrollPane = new JScrollPane(artistTable);

		albumTable = new JTable();
		JScrollPane albumScrollPane = new JScrollPane(albumTable);

		songTable = new JTable();
		JScrollPane songScrollPane = new JScrollPane(songTable);

		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
		panel.add(artistScrollPane);
		panel.add(albumScrollPane);
		panel.add(songScrollPane);
		init();
	}

	private void init() {
		artistTableModel = new ArtistsViewModel();

		artistTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		artistTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				ListSelectionModel lsm = (ListSelectionModel) e.getSource();
				int index = e.getFirstIndex();
				index = artistTable.convertRowIndexToModel(index);
				Artist artist = (Artist) artistTableModel.getValueAt(index, -1);
				albumTableModel.setArtist(artist);
			}
		});

		albumTableModel = new AlbumsViewModel();

		albumTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		albumTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				ListSelectionModel lsm = (ListSelectionModel) e.getSource();
				int index = lsm.getMinSelectionIndex();
				if (index == -1) {
					songTableModel.clear();
				} else {
					index = albumTable.convertRowIndexToModel(index);
					Album album = (Album) albumTableModel.getValueAt(index, -1);
					logger.debug("model: %d", index);
					logger.debug("album: %s", album.getId());
					songTableModel.setAlbumSongs(album);
				}

			}
		});

		songTableModel = new SongsViewModel();

		songTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
		songTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				ListSelectionModel lsm = (ListSelectionModel) e.getSource();
				int index = e.getFirstIndex();
				index = songTable.convertRowIndexToModel(index);
			}
		});

		songTable.addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent mouseEvent) {

				JTable table = (JTable) mouseEvent.getSource();
				Point point = mouseEvent.getPoint();
				int row = table.rowAtPoint(point);
				int col = table.columnAtPoint(point);
				// Single-click on Tag
				if (row != -1 && col == 2) {
					int index = songTable.convertRowIndexToModel(row);
					songTableModel.rotateTag(index, mouseEvent.getButton() == MouseEvent.BUTTON1);
				}
				// Double-click
				else if (mouseEvent.getClickCount() == 2 && row != -1) {
					int index = songTable.convertRowIndexToModel(row);
					TrackSimplified track = (TrackSimplified) songTableModel.getValueAt(index, -1);
					controller.playTrack(track);
				}
			}
		});

		songTable.addKeyListener(new KeyListener() {

			@Override
			public void keyTyped(KeyEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					int[] rows = songTable.getSelectedRows();
					List<TrackSimplified> tracks = new ArrayList<>();
					for (int row : rows) {
						tracks.add(
								(TrackSimplified) songTableModel.getValueAt(songTable.convertRowIndexToModel(row), -1));
					}
					controller.playTracks(tracks);
				}
			}

			@Override
			public void keyPressed(KeyEvent e) {
				// TODO Auto-generated method stub

			}
		});
		artistTable.setModel(artistTableModel);
		albumTable.setModel(albumTableModel);
		songTable.setModel(songTableModel);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.CONTROLLER_INITIALIZED) {
			Controller controller = (Controller) evt.getNewValue();
			this.controller = controller;
		}
	}

}
