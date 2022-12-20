package com.mdelattre.music_network.view;

import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class StatusBar extends JPanel {
	public StatusBar() {
		setMaximumSize(new Dimension(32767, 20));
		setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));

		JLabel lblStatus = new JLabel("status");
		add(lblStatus);
	}

}
