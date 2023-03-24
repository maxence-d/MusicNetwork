package com.mdelattre.music_network.view.related;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeSupport;

import javax.swing.BoxLayout;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;

public class RelatedArtistPanel extends JPanel {
	private JTable table_1;
	private JTable table;
	private PropertyChangeSupport pcs = Pcs.pcs();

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

		final JPopupMenu popupMenu = new JPopupMenu();

		JMenuItem completeMenu = new JMenuItem("Load artist");
		completeMenu.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = table.getSelectedRows();
				for (int row : rows) {
					pcs.firePropertyChange(LegacyEvents.ARTIST_ID_ENTERED, null,
							((SimilarToModel) table.getModel()).getAt(table.convertRowIndexToModel(row)).getId());
				}
			}
		});
		popupMenu.add(completeMenu);

		table.setComponentPopupMenu(popupMenu);

		final JPopupMenu popupMenu_1 = new JPopupMenu();

		JMenuItem completeMenu_1 = new JMenuItem("Load artist");
		completeMenu_1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int[] rows = table_1.getSelectedRows();
				for (int row : rows) {
					pcs.firePropertyChange(LegacyEvents.ARTIST_ID_ENTERED, null,
							((SimilarFromModel) table_1.getModel()).getAt(table_1.convertRowIndexToModel(row)).getId());
				}
			}
		});
		popupMenu_1.add(completeMenu_1);

		table_1.setComponentPopupMenu(popupMenu_1);
	}

}
