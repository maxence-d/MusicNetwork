package com.mdelattre.music_network;

import java.awt.Color;

import javax.swing.JFrame;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mdelattre.music_network.controller.LegacyController;
import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class Main {
	static MadeLogger logger = MadeUtils.getLogger();

	public static void main(String[] args) {

		FlatDarkLaf.setSystemColorGetter(name -> {
			return name.equals("accent") ? Color.decode("#1e6b06") : null;
		});
		FlatDarkLaf.setup();
		FlatDarkLaf.updateUI();

		Model model = null;
		try {
			model = new Model("MusicNetwork", false);
			LegacyController controller = new LegacyController(model);
			MainWindow view = new MainWindow(controller);
			controller.init();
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

}
