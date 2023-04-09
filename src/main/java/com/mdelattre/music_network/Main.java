package com.mdelattre.music_network;

import java.awt.Color;
import java.beans.PropertyChangeSupport;

import javax.swing.JFrame;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.Security;
import com.mdelattre.music_network.controller.SpotifyService;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class Main {
	static MadeLogger logger = MadeUtils.getLogger();

	static Model model = null;
	static Controller controller = null;

	public static void main(String[] args) {

		FlatDarkLaf.setSystemColorGetter(name -> {
			return name.equals("accent") ? Color.decode("#1e6b06") : null;
		});
		FlatDarkLaf.setup();
		FlatDarkLaf.updateUI();

		try {
			// model = new Model("MusicNetwork", true);
			model = new Model("MusicNetwork", false);
			MainWindow view = new MainWindow(null);
			controller = new Controller(model);
			SpotifyService sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
					Security.ACCESS_TOKEN);
			controller.setSp(sp);

			PropertyChangeSupport pcs = Pcs.pcs();
			pcs.firePropertyChange(Event.BackendReady, false, true);
			// pcs.firePropertyChange("", null, new PlaylistInputEvent(
			// "https://open.spotify.com/playlist/37i9dQZF1E4uNYLW3wU0SY?si=61dd646ca0244384"));

			// controller.refreshFollowed();

			view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			view.setSize(800, 600);
			view.pack();
			view.setVisible(true);
		} catch (Exception e) {
			logger.exception(e);
		}
		try {
			if (model != null)
				model.close();
		} catch (Exception e) {
			logger.exception(e);
		}

	}

	public static Model model() {
		return model;
	}

	public static Controller controller() {
		return controller;
	}

}
