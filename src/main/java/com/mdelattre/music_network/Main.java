package com.mdelattre.music_network;

import javax.swing.JFrame;

import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Model;
import com.mdelattre.music_network.view.MainWindow;

public class Main {

	public static void main(String[] args) {

		System.setProperty("org.graphstream.ui", "swing");

		Model model = new Model();
		MainWindow view = new MainWindow();
		Controller controller = new Controller(model, view);

		view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		view.setSize(800, 600);
		view.setVisible(true);
	}

}
