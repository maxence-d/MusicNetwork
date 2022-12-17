package com.mdelattre.music_network.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.mdelattre.music_network.backend.Kernel;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import madeutils.gui.LoggerTextPane;

public class MusicNetworkGui {

	private JFrame frame;
	private Kernel kernel;
	MadeLogger logger = MadeUtils.getLogger();
	protected JPanel east;
	private EastPanel eastPanel;
	private NorthPanel north;
	private CentralPanel center;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					System.setProperty("org.graphstream.ui", "swing");
					MusicNetworkGui window = new MusicNetworkGui();
					window.frame.setVisible(true);
					window.kernel = new Kernel();

					window.eastPanel.addPropertyChangeListener(window.kernel);
					window.north.addPropertyChangeListener(window.kernel);
					window.kernel.getDb().addPropertyChangeListener(window.center);
					// Transfer GUI values to kernel
					window.north.fireEvents();
					// Init kernel using GUI values
					window.kernel.initialize();
					// Sync view with DB
					window.kernel.getDb().streamArtists();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public MusicNetworkGui() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		center = new CentralPanel();
		frame.getContentPane().add(center, BorderLayout.CENTER);
		north = new NorthPanel();
		frame.getContentPane().add(north, BorderLayout.NORTH);

		JPanel south = new JPanel();
		south.setBorder(new EmptyBorder(5, 5, 5, 5));
		south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
		frame.getContentPane().add(south, BorderLayout.SOUTH);

		LoggerTextPane loggerGui = new LoggerTextPane();
		loggerGui.setLogger(logger.getLogger());
		loggerGui.setPreferredSize(new Dimension(0, 100));
		south.add(loggerGui);

		east = new JPanel();
		frame.getContentPane().add(east, BorderLayout.EAST);
		east.setLayout(new BorderLayout(0, 0));

		eastPanel = new EastPanel();
		east.add(eastPanel);

	}

}
