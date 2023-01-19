package com.mdelattre.music_network;

import java.awt.Color;

import javax.swing.JFrame;

import com.formdev.flatlaf.FlatDarkLaf;
import com.mdelattre.music_network.controller.Controller;
import com.mdelattre.music_network.controller.Model;
import com.mdelattre.music_network.view.MainWindow;

public class Main {

	public static void main(String[] args) {

		FlatDarkLaf.setSystemColorGetter( name -> {
			return name.equals( "accent" ) ? Color.decode("#1e6b06") : null;
		} );
		FlatDarkLaf.setup();
		FlatDarkLaf.updateUI();
		Model model = new Model();
		Controller controller = new Controller(model);
		MainWindow view = new MainWindow(controller);
		controller.init();
		view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		view.setSize(800, 600);
		view.pack();
		view.setVisible(true);
	}

}
