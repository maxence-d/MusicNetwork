package com.mdelattre.music_network.frontend;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.prefs.Preferences;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.mdelattre.music_network.events.Events;

public class NorthPanel extends JPanel {

	Preferences prefs = Preferences.userRoot().node(this.getClass().getName());
	protected JTextField textField;

	/**
	 * Create the panel.
	 */
	public NorthPanel() {
		setBorder(new EmptyBorder(5, 5, 5, 5));

		JButton btnNewButton = new JButton("Save");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(Events.EVT_MN_SAVE.toString(), null, true);
			}
		});
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

		textField = new JTextField();
		textField.setBorder(new EmptyBorder(5, 5, 5, 5));
		textField.setText(prefs.get("textField", ""));
		add(textField);
		textField.getDocument().addDocumentListener(new DocumentListener() {
			public void changedUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, textField.getText());
				prefs.put("textField", textField.getText());
			}

			public void removeUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, textField.getText());
				prefs.put("textField", textField.getText());
			}

			public void insertUpdate(DocumentEvent e) {
				pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, textField.getText());
				prefs.put("textField", textField.getText());
			}
		});
		textField.setColumns(10);

		Component horizontalStrut = Box.createHorizontalStrut(5);
		add(horizontalStrut);
		add(btnNewButton);

	}

	/* PCS Boilerplate */
	private PropertyChangeSupport pcs = new PropertyChangeSupport(this);

	public void addPropertyChangeListener(PropertyChangeListener pcl) {
		pcs.addPropertyChangeListener(pcl);
	}

	public void removePropertyChangeListener(PropertyChangeListener pcl) {
		pcs.removePropertyChangeListener(pcl);
	}

	public void fireEvents() {
		pcs.firePropertyChange(Events.EVT_DB_PATH.toString(), null, textField.getText());
	}

}
