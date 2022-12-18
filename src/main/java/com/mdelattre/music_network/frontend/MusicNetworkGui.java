package com.mdelattre.music_network.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.nio.file.Paths;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.mdelattre.music_network.backend.Kernel;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import madeutils.gui.LoggerTextPane;

public class MusicNetworkGui {

	MadeLogger logger = MadeUtils.getLogger();
	private JFrame frame;
	private Kernel kernel = new Kernel();

	/**
	 * Launch the application.
	 */
	@SuppressWarnings("unused")
	public static void main(String[] args) {
		try {
			System.setProperty("org.graphstream.ui", "swing");
			MusicNetworkGui window = new MusicNetworkGui();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the application.
	 */
	public MusicNetworkGui() {
		init_gui();

	}

	/**
	 * Initialise the contents of the frame.
	 */
	private void init_gui() {
		frame = new JFrame();
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		CentralPanel center = new CentralPanel();
		frame.getContentPane().add(center, BorderLayout.CENTER);

		NorthPanel north = new NorthPanel();
		frame.getContentPane().add(north, BorderLayout.NORTH);

		JPanel south = new JPanel();
		south.setBorder(new EmptyBorder(5, 5, 5, 5));
		south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
		frame.getContentPane().add(south, BorderLayout.SOUTH);

		LoggerTextPane loggerGui = new LoggerTextPane();
		loggerGui.setLogger(logger.getLogger());
		loggerGui.setPreferredSize(new Dimension(0, 100));
		south.add(loggerGui);

		EastPanel east = new EastPanel();
		frame.getContentPane().add(east, BorderLayout.EAST);

		kernel.getDb().addPropertyChangeListener(center);
		center.mouseManager.mnPopupMenu.addPropertyChangeListener(kernel);
		north.addPropertyChangeListener(kernel);
		north.addPropertyChangeListener(center);
		east.addPropertyChangeListener(kernel);

		// Load CSS
		north.fireLoadCss();
		// load DB from gui value
		kernel.getDb().readFromFile(Paths.get(north.tfDatabasePath.getText()));

		// Sync view with DB
		kernel.getDb().streamArtists();

		// Connect to spotify
		kernel.connectToSpotify();

		frame.setVisible(true);
	}

}
