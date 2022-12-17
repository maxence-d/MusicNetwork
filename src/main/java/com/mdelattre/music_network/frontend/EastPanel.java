package com.mdelattre.music_network.frontend;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import com.mdelattre.music_network.events.Events;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class EastPanel extends JPanel {
	MadeLogger logger = MadeUtils.getLogger();
	private JTextField textField;

	public EastPanel() {
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		JPanel panel = new JPanel();
		panel.setBorder(new EmptyBorder(5, 5, 5, 5));
		panel.setMaximumSize(new Dimension(32767, 30));
		add(panel);
		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

		JLabel lblNewLabel = new JLabel("Spotify ID");
		lblNewLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
		panel.add(lblNewLabel);

		textField = new JTextField();
		textField.setBorder(new EmptyBorder(5, 5, 5, 5));
		textField.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					pcs.firePropertyChange(Events.EVT_SP_ID_ENTERED.toString(), null, textField.getText());
					textField.setText("");
				}
			}
		});

		Component horizontalStrut = Box.createHorizontalStrut(5);
		panel.add(horizontalStrut);
		panel.add(textField);
		textField.setColumns(10);

		JPanel panel_1 = new JPanel();
		add(panel_1);
	}

	/* PCS Boilerplate */
	private PropertyChangeSupport pcs = new PropertyChangeSupport(this);

	public void addPropertyChangeListener(PropertyChangeListener pcl) {
		pcs.addPropertyChangeListener(pcl);
	}

	public void removePropertyChangeListener(PropertyChangeListener pcl) {
		pcs.removePropertyChangeListener(pcl);
	}

}
