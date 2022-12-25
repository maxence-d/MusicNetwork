package com.mdelattre.music_network.view;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

import com.mdelattre.music_network.controller.Events;

import madeutils.MadeGlobalExceptionHandler;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MainWindow extends JFrame implements PropertyChangeListener {
	MadeLogger logger = MadeUtils.getLogger();

	public MainWindow() {
		MainWindow.pcs = new PropertyChangeSupport(this);

		getContentPane().setLayout(new BorderLayout(0, 0));

		EastPanel eastPanel = new EastPanel();
		getContentPane().add(eastPanel, BorderLayout.EAST);

		CenterPanel centerPanel = new CenterPanel();
		getContentPane().add(centerPanel, BorderLayout.CENTER);

		SouthPanel southPanel = new SouthPanel();
		getContentPane().add(southPanel, BorderLayout.SOUTH);

		JPanel north = new JPanel();
		getContentPane().add(north, BorderLayout.NORTH);
		north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));

		Menu menu = new Menu();
		north.add(menu);

		northPanel = new NorthPanel();
		north.add(northPanel);

		Thread.setDefaultUncaughtExceptionHandler(new MadeGlobalExceptionHandler(logger));

	}

	/* PCS Boilerplate */
	protected static PropertyChangeSupport pcs;
	protected NorthPanel northPanel;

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

}
