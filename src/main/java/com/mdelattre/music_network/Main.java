package com.mdelattre.music_network;

import java.awt.Color;
import java.beans.PropertyChangeSupport;

import javax.swing.JFrame;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.controller.Security;
import com.mdelattre.music_network.controller.SpotifyService;
import com.mdelattre.music_network.controller.events.ArtistInputEvent;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class Main {
	static MadeLogger logger = MadeUtils.getLogger();

	static Model model = null;

	public static void main(String[] args) {

		FlatDarkLaf.setSystemColorGetter(name -> {
			return name.equals("accent") ? Color.decode("#1e6b06") : null;
		});
		FlatDarkLaf.setup();
		FlatDarkLaf.updateUI();

		try {
			model = new Model("MusicNetwork", true);
			Controller controller = new Controller(model);
			SpotifyService sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
					Security.ACCESS_TOKEN);
			controller.setSp(sp);
			MainWindow view = new MainWindow(null);

			PropertyChangeSupport pcs = Pcs.pcs();
			if (false) {
				pcs.firePropertyChange("", null, new ArtistInputEvent(
						"https://open.spotify.com/artist/6zRQFFhjTlS6lVM8pGT2uC?si=vCgKwEgWQ_GtMTYgiNXSzQ"));
				pcs.firePropertyChange("", null, new ArtistInputEvent(
						"https://open.spotify.com/artist/6oZfAOrVYegzxjJaaQ0LpA?si=61UcKqPYR4eJYLgSrcHzVQ"));
				pcs.firePropertyChange("", null, new ArtistInputEvent("1LrLutXxJnTNYVekd2C5ag"));
			}
			controller.refreshFollowed();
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

}
