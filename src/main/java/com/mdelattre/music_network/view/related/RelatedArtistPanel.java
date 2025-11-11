package com.mdelattre.music_network.view.related;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeSupport;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import com.mdelattre.music_network.Main;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Artist;

public class RelatedArtistPanel extends JPanel {
	private JTable table_1;
	private JTable table;
	private PropertyChangeSupport pcs = Pcs.pcs();

	public RelatedArtistPanel() {
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

		JScrollPane scrollPane = new JScrollPane();
		add(scrollPane);

		table = new JTable();
		table.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) { // to detect doble click events
					Artist artist = ((SimilarToModel) table.getModel())
							.getAt(table.convertRowIndexToModel(table.getSelectedRow()));
					pcs.firePropertyChange(LegacyEvents.SELECT_ARTIST, null, artist);
				}
			}
		});
		table.setModel(new SimilarToModel());
		table.setFillsViewportHeight(true);
		scrollPane.setViewportView(table);

		JScrollPane scrollPane_1 = new JScrollPane();
		add(scrollPane_1);

		table_1 = new JTable();
		table_1.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) { // to detect doble click events
					Artist artist = ((SimilarFromModel) table_1.getModel())
							.getAt(table_1.convertRowIndexToModel(table_1.getSelectedRow()));
					pcs.firePropertyChange(LegacyEvents.SELECT_ARTIST, null, artist);
				}
			}
		});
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
					try {
						Main.controller().loadArtists(List.of(
								((SimilarToModel) table.getModel()).getAt(table.convertRowIndexToModel(row)).getId()),
								false);
					} catch (Exception e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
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
					try {
						Main.controller().loadArtists(List.of(((SimilarFromModel) table_1.getModel())
								.getAt(table_1.convertRowIndexToModel(row)).getId()), false);
					} catch (Exception e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});
		popupMenu_1.add(completeMenu_1);

		table_1.setComponentPopupMenu(popupMenu_1);
	}

}
