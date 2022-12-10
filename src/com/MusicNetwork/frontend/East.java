package com.MusicNetwork.frontend;

import java.awt.Dimension;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class East extends JPanel {
	private JTextField textField;

	/**
	 * Create the panel.
	 */
	public East() {
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		JPanel panel = new JPanel();
		panel.setMaximumSize(new Dimension(32767, 30));
		add(panel);
		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

		JLabel lblNewLabel = new JLabel("New label");
		lblNewLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
		panel.add(lblNewLabel);

		textField = new JTextField();
		textField.setBorder(new EmptyBorder(5, 5, 5, 5));
		panel.add(textField);
		textField.setColumns(10);

		JPanel panel_1 = new JPanel();
		add(panel_1);

	}

}
