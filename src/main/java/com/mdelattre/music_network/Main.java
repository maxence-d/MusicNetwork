package com.mdelattre.music_network;

import javax.swing.JFrame;
import javax.swing.UIManager;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Model;
import com.mdelattre.music_network.view.MainWindow;

public class Main {

	public static void main(String[] args) {

		try {
			UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
		} catch (Exception ignored) {
		}

		Model model = new Model();
		MainWindow view = new MainWindow();
		Controller controller = new Controller(model, view);

		view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		view.setSize(800, 600);
		view.setVisible(true);
	}

}
