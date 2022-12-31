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

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Events;

import madeutils.MadeGlobalExceptionHandler;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MainWindow extends JFrame implements PropertyChangeListener {
	MadeLogger logger = MadeUtils.getLogger();

	public MainWindow() {
		pcs = new PropertyChangeSupport(this);

		getContentPane().setLayout(new BorderLayout(0, 0));

		EastPanel eastPanel = new EastPanel();
		getContentPane().add(eastPanel, BorderLayout.EAST);

		centerPanel = new CenterPanel();
		getContentPane().add(centerPanel, BorderLayout.CENTER);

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
				MainWindow.pcs.firePropertyChange(Events.APP_CLOSING, null, true);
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

	public static PropertyChangeSupport pcs() {
		return MainWindow.pcs;
	}

	/* PCS Boilerplate */
	private static PropertyChangeSupport pcs;
	protected NorthPanel northPanel;
	protected CenterPanel centerPanel;

	public void addPropertyChangeListener(PropertyChangeListener pcl) {
		pcs.addPropertyChangeListener(pcl);
	}

	public void removePropertyChangeListener(PropertyChangeListener pcl) {
		pcs.removePropertyChangeListener(pcl);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.USER_SEARCH_ID_SUCCESS) {
			this.northPanel.clearTextField();
		}
	}

	public void listenToController(Controller controller) {
		controller.addPropertyChangeListener(this);
		controller.addPropertyChangeListener(this.northPanel.filePathsPanel);
		controller.addPropertyChangeListener(this.centerPanel.artistTable.getModel());
		controller.addPropertyChangeListener(this.centerPanel.albumTable.getModel());
		controller.addPropertyChangeListener(this.centerPanel.songTableModel);
		controller.addPropertyChangeListener(this.centerPanel);
		pcs.addPropertyChangeListener(this.centerPanel.albumTable.getModel());
	}

}
