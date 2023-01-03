package com.mdelattre.music_network.view.related;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTable;

public class RelatedArtistPanel extends JPanel {
	private JTable tableSimilarTo;
	private JTable tableSimilarFrom;

	public RelatedArtistPanel() {
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

		tableSimilarTo = new JTable();
		add(tableSimilarTo);
		tableSimilarTo.setFillsViewportHeight(true);
		tableSimilarTo.setModel(new SimilarToModel());

		tableSimilarFrom = new JTable();
		add(tableSimilarFrom);
		tableSimilarFrom.setFillsViewportHeight(true);
		tableSimilarFrom.setModel(new SimilarFromModel());
	}

}
