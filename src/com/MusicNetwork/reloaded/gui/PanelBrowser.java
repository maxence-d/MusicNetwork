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
import com.MusicNetwork.reloaded.MNArtistFactory;
import com.MusicNetwork.reloaded.model.MnArtistLastFm;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.SpringLayout;
import javax.swing.border.EmptyBorder;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class PanelBrowser extends JPanel {

	protected static final String PROP_SPOTIFY_SEARCH = "PROP_SPOTIFY_SEARCH";
	static MadeLogger logger = MadeUtils.getLogger();
	private JTable table;
	private DefaultTableModel model;
	protected JComboBox comboBox;
	private Collection<Node> nodeSet;
	private MNMouseManager mouseManager;
	private JTextField textField;
	private JPanel panel_1;
	private JPanel panel_2;
	private JLabel lblSpId;

	/**
	 * Create the panel.
	 */
	public PanelBrowser(MNMouseManager mouseManager) {
		this.mouseManager = mouseManager;

		setLayout(new BorderLayout(0, 0));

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
				MnArtistLastFm artist = MNArtistFactory.getArtistWithUid(id);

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
		
		panel_1 = new JPanel();
		add(panel_1, BorderLayout.NORTH);
				panel_1.setLayout(new BoxLayout(panel_1, BoxLayout.Y_AXIS));
				
				panel_2 = new JPanel();
				panel_2.setBorder(new EmptyBorder(5, 5, 5, 5));
				panel_1.add(panel_2);
				panel_2.setLayout(new BoxLayout(panel_2, BoxLayout.X_AXIS));
				
				lblSpId = new JLabel("Spotify ID");
				lblSpId.setBorder(new EmptyBorder(5, 5, 5, 5));
				panel_2.add(lblSpId);
				
				textField = new JTextField();
				textField.addKeyListener(new KeyAdapter() {
					@Override
					public void keyReleased(KeyEvent e) {
						if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					        support.firePropertyChange(PROP_SPOTIFY_SEARCH, null, textField.getText());
							logger.info(textField.getText());
					        textField.setText("");
						}
					}
				});
				textField.setBorder(new EmptyBorder(5, 5, 5, 5));
				panel_2.add(textField);
				textField.setColumns(10);
		
				comboBox = new JComboBox();
				panel_1.add(comboBox);
				comboBox.setModel(new DefaultComboBoxModel(EnumBroswerSelection.values()));
				comboBox.addActionListener(new ActionListener() {

					@Override
					public void actionPerformed(ActionEvent e) {
						refreshTable();
					}
				});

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

    private PropertyChangeSupport support = new PropertyChangeSupport(this);

    public void addPropertyChangeListener(PropertyChangeListener pcl) {
        support.addPropertyChangeListener(pcl);
    }

    public void removePropertyChangeListener(PropertyChangeListener pcl) {
        support.removePropertyChangeListener(pcl);
    }

}
