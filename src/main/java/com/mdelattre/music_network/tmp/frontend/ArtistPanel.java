package com.mdelattre.music_network.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import madeutils.gui.LoggerTextPane;

public class ArtistPanel extends JPanel {
	MadeLogger logger = MadeUtils.getLogger();
	private JTable table;

	/**
	 * Create the panel.
	 */
	public ArtistPanel() {
		setLayout(new BorderLayout(0, 0));

		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		add(tabbedPane);

		JPanel panel = new JPanel();
		tabbedPane.addTab("Albums", null, panel, null);
		panel.setLayout(new BorderLayout(0, 0));

		table = new JTable();
		table.setModel(new DefaultTableModel(new Object[][] {}, new String[] { "Id", "Name", "Listened" }) {
			boolean[] columnEditables = new boolean[] { false, false, false };

			public boolean isCellEditable(int row, int column) {
				return columnEditables[column];
			}
		});
		panel.add(table);

		LoggerTextPane loggerGui = new LoggerTextPane();
		loggerGui.setLogger(logger.getLogger());
		loggerGui.setPreferredSize(new Dimension(0, 100));
		tabbedPane.addTab("Logger", null, loggerGui, null);
	}

}
