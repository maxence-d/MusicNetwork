package com.mdelattre.music_network.view;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JTable;

public class CenterPanel extends JPanel {
	private JTable table;
	protected ArtistsViewModel tableModel;

	public CenterPanel() {
		setLayout(new BorderLayout(0, 0));
		tableModel = new ArtistsViewModel();
		table = new JTable(tableModel);
		add(table, BorderLayout.CENTER);
	}

}
