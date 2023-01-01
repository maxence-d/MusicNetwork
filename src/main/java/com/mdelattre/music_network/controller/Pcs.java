package com.mdelattre.music_network.controller;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class Pcs {
	private static PropertyChangeSupport pcs = new PropertyChangeSupport(Pcs.class);

	/* PCS Boilerplate */
	public void addPropertyChangeListener(PropertyChangeListener pcl) {
		pcs.addPropertyChangeListener(pcl);
	}

	public void removePropertyChangeListener(PropertyChangeListener pcl) {
		pcs.removePropertyChangeListener(pcl);
	}

	public static PropertyChangeSupport pcs() {
		return pcs;
	}

}
