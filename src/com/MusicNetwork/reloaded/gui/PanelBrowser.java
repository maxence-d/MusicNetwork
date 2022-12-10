package com.MusicNetwork.reloaded.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import org.graphstream.graph.Node;

import com.MusicNetwork.reloaded.EnumArtistTag;
import com.MusicNetwork.reloaded.MNArtist;
import com.MusicNetwork.reloaded.MNArtistFactory;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class PanelBrowser extends JPanel {

	static MadeLogger logger = MadeUtils.getLogger();
	private JTable table;
	private DefaultTableModel model;
	protected JComboBox comboBox;
	private Collection<Node> nodeSet;
	private MNMouseManager mouseManager;

	/**
	 * Create the panel.
	 */
	public PanelBrowser(MNMouseManager mouseManager) {
		this.mouseManager = mouseManager;

		setLayout(new BorderLayout(0, 0));

		comboBox = new JComboBox();
		comboBox.setModel(new DefaultComboBoxModel(EnumBroswerSelection.values()));
		comboBox.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				refreshTable();
			}
		});
		add(comboBox, BorderLayout.NORTH);

		JPanel panel = new JPanel();
		add(panel);

		table = new JTable();

		model = new DefaultTableModel(new Object[][] {}, new String[] { "Name", "Connections", "Id" }) {

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		table.setModel(model);

		TableRowSorter<DefaultTableModel> rowSorter = new TableRowSorter<DefaultTableModel>(model);
		table.setRowSorter(rowSorter);
		rowSorter.setComparator(1, new Comparator<Object>() {
			@Override
			public int compare(Object o1, Object o2) {
				return ((Integer) (o1)).compareTo(((Integer) (o2)));
			}
		});

		table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting())
					return;
				Set<String> ids = new TreeSet<>();

				int[] selectedRow = table.getSelectedRows();

				for (int i = 0; i < selectedRow.length; i++) {
					ids.add(table.getValueAt(selectedRow[i], 2).toString());
				}
				mouseManager.updateSelected(ids);
			}
		});

		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				final Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

				int modelRow = table.getRowSorter().convertRowIndexToModel(row);
				String id = model.getValueAt(modelRow, 2).toString();
				MNArtist artist = MNArtistFactory.getArtistWithUid(id);

				if (artist.getAllTags().contains(EnumArtistTag.KNOWN)) {
					c.setBackground(Color.CYAN);
				} else if (artist.getAllTags().contains(EnumArtistTag.LIKED)) {
					c.setBackground(Color.PINK);
				} else if (artist.getAllTags().contains(EnumArtistTag.UNLIKED)) {
					c.setBackground(Color.MAGENTA);
				} else {
					c.setBackground(Color.WHITE);
				}

				return c;
			}
		});

		panel.add(new JScrollPane(table), BorderLayout.CENTER);

	}

	public void updateNodeSet(Collection<Node> nodeSet) {
		this.nodeSet = nodeSet;
		refreshTable();
	}

	private void refreshTable() {
		model.setRowCount(0);
		for (Node node : nodeSet) {

			String name = node.getAttribute("ui.label");
			int connections = 0;
			switch ((EnumBroswerSelection) comboBox.getModel().getSelectedItem()) {
			case Connections:
				connections = node.getInDegree();
				model.addRow(new Object[] { name, connections, node.getId() });
				break;
			case Listeners:
				connections = Math.round(MNArtistFactory.getArtistWithUid(node.getId()).getListeners());
				model.addRow(new Object[] { name, connections, node.getId() });
				break;
			case Suggestions:
				if (node.getAttribute("ui.class").equals("unknown") == false) {
					continue;
				}
				Iterator<Node> it = node.getNeighborNodeIterator();
				while (it.hasNext()) {
					Node edge = it.next();
					if (edge.getAttribute("ui.class") == "liked") {
						connections++;
					}
				}
				model.addRow(new Object[] { name, connections, node.getId() });
				break;
			default:
				break;

			}
		}
		table.getRowSorter().toggleSortOrder(1);
		table.getRowSorter().toggleSortOrder(1);
	}

}
