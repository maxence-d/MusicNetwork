package com.mdelattre.music_network.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.nio.file.Paths;
import java.util.prefs.Preferences;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.mdelattre.music_network.events.Events;
import com.mdelattre.music_network.events.EvtReloadCss;
import com.mdelattre.music_network.events.EvtSaveDb;

public class NorthPanel extends JPanel {

	Preferences prefs = Preferences.userRoot().node(this.getClass().getName());
	protected JTextField tfDatabasePath;
	protected JTextField tfCssPath;

	/**
	 * Create the panel.
	 */
	public NorthPanel() {
		setBorder(new EmptyBorder(5, 5, 5, 5));
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

		initBoxDatabasePath();
		initBoxCssPath();
	}

	private void initBoxDatabasePath() {
	}

	private void initBoxCssPath() {

		panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

		tfDatabasePath = new JTextField();
		panel.add(tfDatabasePath);
		tfDatabasePath.setBorder(new EmptyBorder(5, 5, 5, 5));
		tfDatabasePath.setText(prefs.get("tfDatabasePath", ""));
		tfDatabasePath.getDocument().addDocumentListener(new DocumentListener() {
			public void changedUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, tfDatabasePath.getText());
				prefs.put("tfDatabasePath", tfDatabasePath.getText());
			}

			public void removeUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, tfDatabasePath.getText());
				prefs.put("tfDatabasePath", tfDatabasePath.getText());
			}

			public void insertUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, tfDatabasePath.getText());
				prefs.put("tfDatabasePath", tfDatabasePath.getText());
			}
		});
		tfDatabasePath.setColumns(10);

		tfCssPath = new JTextField();
		panel.add(tfCssPath);
		tfCssPath.setBorder(new EmptyBorder(5, 5, 5, 5));
		tfCssPath.setText(prefs.get("tfCssPath", ""));
		tfCssPath.getDocument().addDocumentListener(new DocumentListener() {
			public void changedUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, tfCssPath.getText());
				prefs.put("tfCssPath", tfCssPath.getText());
			}

			public void removeUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, tfCssPath.getText());
				prefs.put("tfCssPath", tfCssPath.getText());
			}

			public void insertUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, tfCssPath.getText());
				prefs.put("tfCssPath", tfCssPath.getText());
			}
		});

		JPanel panel_4 = new JPanel();
		panel_4.setMaximumSize(new Dimension(200, 32767));
		add(panel_4);
		panel_4.setLayout(new BoxLayout(panel_4, BoxLayout.Y_AXIS));

		JPanel panel_5 = new JPanel();
		panel_4.add(panel_5);
		panel_5.setLayout(new BorderLayout(0, 0));

		JLabel lblNewLabel = new JLabel("Database path");
		panel_5.add(lblNewLabel, BorderLayout.CENTER);

		JPanel panel_6 = new JPanel();
		panel_4.add(panel_6);
		panel_6.setLayout(new BorderLayout(0, 0));

		JLabel lblNewLabel_1 = new JLabel("CSS path");
		panel_6.add(lblNewLabel_1, BorderLayout.CENTER);
		tfCssPath.setColumns(10);
		add(panel);

		JPanel panel_1 = new JPanel();
		panel_1.setMaximumSize(new Dimension(200, 32767));
		add(panel_1);
		panel_1.setLayout(new BoxLayout(panel_1, BoxLayout.Y_AXIS));

		JPanel panel_2 = new JPanel();
		panel_1.add(panel_2);
		panel_2.setLayout(new BorderLayout(0, 0));

		JButton btnNewButton = new JButton("Save");
		panel_2.add(btnNewButton);

		JPanel panel_3 = new JPanel();
		panel_1.add(panel_3);
		panel_3.setLayout(new BorderLayout(0, 0));

		JButton btnLoadCss = new JButton("Reload CSS");
		btnLoadCss.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.EVT_LOAD_CSS.toString(), null,
						new EvtReloadCss(Paths.get(tfCssPath.getText())));
			}
		});
		panel_3.add(btnLoadCss);
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.EVT_MN_SAVE.toString(), null,
						new EvtSaveDb(Paths.get(tfDatabasePath.getText())));
			}
		});

	}

	public void fireLoadCss() {
		pcs.firePropertyChange(Events.EVT_LOAD_CSS.toString(), null, new EvtReloadCss(Paths.get(tfCssPath.getText())));
	}

	/* PCS Boilerplate */
	private PropertyChangeSupport pcs = new PropertyChangeSupport(this);
	private JPanel panel;

	public void addPropertyChangeListener(PropertyChangeListener pcl) {
		pcs.addPropertyChangeListener(pcl);
	}

	public void removePropertyChangeListener(PropertyChangeListener pcl) {
		pcs.removePropertyChangeListener(pcl);
	}

}
