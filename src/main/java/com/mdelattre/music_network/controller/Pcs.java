package com.mdelattre.music_network.controller;

import java.beans.PropertyChangeSupport;

/**
 * Hacky class to easily connect events from UI to Controller
 * Any UI element can get the PCS through Pcs.pcs() then publish events to it.
 * Identically, any backend element can listen to events.
 * @author 
 *
 */
public class Pcs {
	private static PropertyChangeSupport pcs = new PropertyChangeSupport(Pcs.class);

	public static PropertyChangeSupport pcs() {
		return pcs;
	}

	private Pcs() {
		
	}
}
