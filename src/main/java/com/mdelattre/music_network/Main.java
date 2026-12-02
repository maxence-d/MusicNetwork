package com.mdelattre.music_network;

import java.awt.Color;
import java.beans.PropertyChangeSupport;
import java.nio.file.Paths;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.Security;
import com.mdelattre.music_network.controller.SpotifyAuthenticationManager;
import com.mdelattre.music_network.controller.SpotifyService;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class Main {
	static MadeLogger logger = MadeUtils.getLogger();

	static Model model = null;
	static Controller controller = null;

	static long start;

	public static long time() {
		return System.currentTimeMillis();
	}

	public static void main(String[] args) {

		FlatDarkLaf.setSystemColorGetter(name -> {
			return name.equals("accent") ? Color.decode("#1e6b06") : null;
		});
		FlatDarkLaf.setup();
		FlatDarkLaf.updateUI();
		SpotifyService sp = null;

		try {
			SpotifyAuthenticationManager auth = new SpotifyAuthenticationManager(Security.CLIENT_ID,
					"http://127.0.0.1:8888/callback", "user-read-private user-read-email",
					Paths.get("d:/spotify.properties"));
			sp = new SpotifyService(auth);
			Thread.sleep(500);
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Could not initialize the Spotify service.");
		}

		try {
			model = new Model("jdbc:sqlite:mn.db", false);
			MainWindow view = new MainWindow(null);
			controller = new Controller(model, sp);

			// controller.refreshFollowed();

			PropertyChangeSupport pcs = Pcs.pcs();
			pcs.firePropertyChange(Event.BackendReady, false, true);
			if (true) {
				view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
				view.setSize(800, 600);
				view.pack();
				view.setVisible(true);
			}

		} catch (Exception e) {
			logger.exception(e);
		}

		try {
			if (model != null)
				model.close();
		} catch (Exception e) {
			logger.exception(e);
		}
		logger.info("Terminated.");

	}

	public static Model model() {
		return model;
	}

	public static Controller controller() {
		return controller;
	}

	public static void setModel(Model model) {
		Main.model = model;
	}

}
