package com.mdelattre.music_network.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

import com.mdelattre.music_network.view.album.AlbumTable;
import com.mdelattre.music_network.view.artist.ArtistTable;
import com.mdelattre.music_network.view.playlist.SongTable;
import com.mdelattre.music_network.view.playlist.SongsViewModel;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class CenterPanel extends JPanel {
	static MadeLogger logger = MadeUtils.getLogger();
	protected ArtistTable artistTable = new ArtistTable();
	protected AlbumTable albumTable = new AlbumTable();
	private JTable songTable = new SongTable();
	protected SongsViewModel songTableModel;

	public CenterPanel() {
		setLayout(new BorderLayout(0, 0));
		JPanel panel = new JPanel();
		add(panel, BorderLayout.CENTER);

		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

		JPanel panelArtists = new JPanel();
		panelArtists.setBorder(new EmptyBorder(5, 5, 5, 5));
		panelArtists.setLayout(new GridLayout(0, 1, 0, 0));
		JScrollPane artistScrollPane = new JScrollPane(artistTable);
		panelArtists.add(artistScrollPane);

		JPanel panelAlbums = new JPanel();
		panelAlbums.setBorder(new EmptyBorder(5, 5, 5, 5));
		panelAlbums.setLayout(new GridLayout(0, 1, 0, 0));
		JScrollPane albumScrollPane = new JScrollPane(albumTable);
		panelAlbums.add(albumScrollPane);

		JPanel panelSongs = new JPanel();
		panelSongs.setBorder(new EmptyBorder(5, 5, 5, 5));
		panelSongs.setLayout(new GridLayout(0, 1, 0, 0));
		JScrollPane songScrollPane = new JScrollPane(songTable);
		panelSongs.add(songScrollPane);

		panel.add(panelArtists);
		panel.add(panelAlbums);
		panel.add(panelSongs);
	}

}
