package com.mdelattre.music_network.view;

import java.awt.BorderLayout;

import javax.swing.JFrame;

import madeutils.MadeGlobalExceptionHandler;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MainWindow extends JFrame {
	MadeLogger logger = MadeUtils.getLogger();

	public MainWindow() {

		getContentPane().setLayout(new BorderLayout(0, 0));

		Menu menu = new Menu();
		getContentPane().add(menu, BorderLayout.NORTH);

		EastPanel eastPanel = new EastPanel();
		getContentPane().add(eastPanel, BorderLayout.EAST);

		CenterPanel centerPanel = new CenterPanel();
		getContentPane().add(centerPanel, BorderLayout.CENTER);

		SouthPanel southPanel = new SouthPanel();
		getContentPane().add(southPanel, BorderLayout.SOUTH);

		Thread.setDefaultUncaughtExceptionHandler(new MadeGlobalExceptionHandler(logger));
	}

}
