package com.mdelattre.music_network.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;

import com.mdelattre.music_network.view.playlist.PlaylistTable;
import com.mdelattre.music_network.view.playlist_song.PlaylistSongTable;

public class PlaylistViewer extends JPanel {

	/**
	 * Create the panel.
	 */
	private JTable songTable = new PlaylistSongTable();
	private JTable playlistTable = new PlaylistTable();

	public PlaylistViewer() {

		setLayout(new BorderLayout(0, 0));
		JPanel panel = new JPanel();
		add(panel, BorderLayout.CENTER);

		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

		JPanel panelPlaylists = new JPanel();
		panelPlaylists.setBorder(new EmptyBorder(5, 5, 5, 5));
		panelPlaylists.setLayout(new GridLayout(0, 1, 0, 0));
		JScrollPane playlistScrollPane = new JScrollPane(playlistTable);
		panelPlaylists.add(playlistScrollPane);
		panel.add(panelPlaylists);

		JPanel panelSongs = new JPanel();
		panelSongs.setBorder(new EmptyBorder(5, 5, 5, 5));
		panelSongs.setLayout(new GridLayout(0, 1, 0, 0));
		JScrollPane songScrollPane = new JScrollPane(songTable);
		panelSongs.add(songScrollPane);
		panel.add(panelSongs);
	}

}
