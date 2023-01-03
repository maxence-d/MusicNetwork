package com.mdelattre.music_network.view.related;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public class RelatedArtistPanel extends JPanel {
	private JTable table_1;
	private JTable table;

	public RelatedArtistPanel() {
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

		JScrollPane scrollPane = new JScrollPane();
		add(scrollPane);

		table = new JTable();
		table.setModel(new SimilarToModel());
		table.setFillsViewportHeight(true);
		scrollPane.setViewportView(table);

		JScrollPane scrollPane_1 = new JScrollPane();
		add(scrollPane_1);

		table_1 = new JTable();
		table_1.setModel(new SimilarFromModel());
		table_1.setFillsViewportHeight(true);
		scrollPane_1.setViewportView(table_1);
	}

}
