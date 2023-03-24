package com.mdelattre.music_network.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.mdelattre.music_network.controller.LegacyController;
import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;

import madeutils.MadeGlobalExceptionHandler;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MainWindow extends JFrame implements PropertyChangeListener {
	MadeLogger logger = MadeUtils.getLogger();
	private static LegacyController controller;
	protected NorthPanel northPanel;
	protected CenterPanel centerPanel;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private PlaylistViewer playlistViewer;

	public MainWindow(LegacyController controller) {
		pcs.addPropertyChangeListener(this);
		MainWindow.controller = controller;

		getContentPane().setLayout(new BorderLayout(0, 0));

		EastPanel eastPanel = new EastPanel();
		getContentPane().add(eastPanel, BorderLayout.EAST);

		JTabbedPane centerTabbedPane = new JTabbedPane(JTabbedPane.TOP);
		getContentPane().add(centerTabbedPane, BorderLayout.CENTER);

		centerPanel = new CenterPanel();
		playlistViewer = new PlaylistViewer();
		centerTabbedPane.addTab("Artist viewer", null, centerPanel, null);
		centerTabbedPane.addTab("Playlist viewer", null, playlistViewer, null);

		SouthPanel southPanel = new SouthPanel();
		southPanel.setMaximumSize(new Dimension(32767, 200));
		getContentPane().add(southPanel, BorderLayout.SOUTH);

		JPanel north = new JPanel();
		getContentPane().add(north, BorderLayout.NORTH);
		north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));

		Menu menu = new Menu();
		north.add(menu);

		northPanel = new NorthPanel();
		north.add(northPanel);

		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		getContentPane().add(tabbedPane, BorderLayout.WEST);

		Thread.setDefaultUncaughtExceptionHandler(new MadeGlobalExceptionHandler(logger));

		this.addWindowListener(new WindowListener() {

			@Override
			public void windowOpened(WindowEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void windowIconified(WindowEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void windowDeiconified(WindowEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void windowDeactivated(WindowEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void windowClosing(WindowEvent e) {
				pcs.firePropertyChange(LegacyEvents.APP_CLOSING, null, true);
			}

			@Override
			public void windowClosed(WindowEvent e) {
				// TODO Auto-generated method stub

			}

			@Override
			public void windowActivated(WindowEvent e) {
				// TODO Auto-generated method stub

			}
		});

	}

	public static LegacyController controller() {
		return MainWindow.controller;
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
	}

}
