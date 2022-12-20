package com.mdelattre.music_network.controller;

import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.view.MainWindow;

public class Controller {

	private Model model;
	private MainWindow view;

	public Controller(Model model, MainWindow view) {
		this.model = model;
		this.view = view;
	}

}
