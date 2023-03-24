package com.mdelattre.music_network.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.mdelattre.music_network.controller.LegacyEvents;
import com.mdelattre.music_network.controller.Pcs;

public class FilePathsPanel extends JPanel implements PropertyChangeListener {

	private JTextField tfDatabasePath;
	private JTextField tfCssPath;
	private PropertyChangeSupport pcs = Pcs.pcs();

	/**
	 * Create the panel.
	 */
	public FilePathsPanel() {
		pcs.addPropertyChangeListener(this);
		setBorder(new EmptyBorder(5, 5, 5, 5));
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[] {0, 0, 0, 0};
		gridBagLayout.rowHeights = new int[] { 0, 0, 0 };
		gridBagLayout.columnWeights = new double[] { 0.0, 1.0, 0.0, 0.0 };
		gridBagLayout.rowWeights = new double[] { 0.0, 0.0, Double.MIN_VALUE };
		setLayout(gridBagLayout);

		JLabel lblNewLabel = new JLabel("Database path:");
		GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
		gbc_lblNewLabel.fill = GridBagConstraints.BOTH;
		gbc_lblNewLabel.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel.gridx = 0;
		gbc_lblNewLabel.gridy = 0;
		add(lblNewLabel, gbc_lblNewLabel);

		tfDatabasePath = new JTextField();
		tfDatabasePath.getDocument().addDocumentListener(new DocumentListener() {
			public void changedUpdate(DocumentEvent e) {
				pcs.firePropertyChange(LegacyEvents.WRITE_PATH_DB, null, tfDatabasePath.getText());
			}

			public void removeUpdate(DocumentEvent e) {
				pcs.firePropertyChange(LegacyEvents.WRITE_PATH_DB, null, tfDatabasePath.getText());
			}

			public void insertUpdate(DocumentEvent e) {
				pcs.firePropertyChange(LegacyEvents.WRITE_PATH_DB, null, tfDatabasePath.getText());
			}
		});
		GridBagConstraints gbc_tfDatabasePath = new GridBagConstraints();
		gbc_tfDatabasePath.weightx = 1.0;
		gbc_tfDatabasePath.insets = new Insets(0, 0, 5, 5);
		gbc_tfDatabasePath.fill = GridBagConstraints.BOTH;
		gbc_tfDatabasePath.gridx = 1;
		gbc_tfDatabasePath.gridy = 0;
		add(tfDatabasePath, gbc_tfDatabasePath);
		tfDatabasePath.setColumns(10);

		JButton btnNewButton = new JButton("Save");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(LegacyEvents.SAVE_DB, null, true);
			}
		});
		GridBagConstraints gbc_btnNewButton = new GridBagConstraints();
		gbc_btnNewButton.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnNewButton.insets = new Insets(0, 0, 5, 5);
		gbc_btnNewButton.gridx = 2;
		gbc_btnNewButton.gridy = 0;
		add(btnNewButton, gbc_btnNewButton);
		
		JButton btnLoad = new JButton("Load");
		btnLoad.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				pcs.firePropertyChange(LegacyEvents.LOAD_DB, null, true);
			}
		});
		GridBagConstraints gbc_btnLoad = new GridBagConstraints();
		gbc_btnLoad.insets = new Insets(0, 0, 5, 0);
		gbc_btnLoad.gridx = 3;
		gbc_btnLoad.gridy = 0;
		add(btnLoad, gbc_btnLoad);

		JLabel lblNewLabel_1 = new JLabel("CSS path:");
		lblNewLabel_1.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel_1.setVerticalAlignment(SwingConstants.TOP);
		GridBagConstraints gbc_lblNewLabel_1 = new GridBagConstraints();
		gbc_lblNewLabel_1.fill = GridBagConstraints.BOTH;
		gbc_lblNewLabel_1.insets = new Insets(0, 0, 0, 5);
		gbc_lblNewLabel_1.gridx = 0;
		gbc_lblNewLabel_1.gridy = 1;
		add(lblNewLabel_1, gbc_lblNewLabel_1);

		tfCssPath = new JTextField();
		tfCssPath.getDocument().addDocumentListener(new DocumentListener() {
			public void changedUpdate(DocumentEvent e) {
				pcs.firePropertyChange(LegacyEvents.WRITE_PATH_CSS, null, tfCssPath.getText());
			}

			public void removeUpdate(DocumentEvent e) {
				pcs.firePropertyChange(LegacyEvents.WRITE_PATH_CSS, null, tfCssPath.getText());
			}

			public void insertUpdate(DocumentEvent e) {
				pcs.firePropertyChange(LegacyEvents.WRITE_PATH_CSS, null, tfCssPath.getText());
			}
		});
		GridBagConstraints gbc_tfCssPath = new GridBagConstraints();
		gbc_tfCssPath.insets = new Insets(0, 0, 0, 5);
		gbc_tfCssPath.fill = GridBagConstraints.BOTH;
		gbc_tfCssPath.gridx = 1;
		gbc_tfCssPath.gridy = 1;
		add(tfCssPath, gbc_tfCssPath);
		tfCssPath.setColumns(10);

		JButton btnNewButton_1 = new JButton("Reload CSS");
		GridBagConstraints gbc_btnNewButton_1 = new GridBagConstraints();
		gbc_btnNewButton_1.gridwidth = 2;
		gbc_btnNewButton_1.anchor = GridBagConstraints.EAST;
		gbc_btnNewButton_1.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnNewButton_1.gridx = 2;
		gbc_btnNewButton_1.gridy = 1;
		add(btnNewButton_1, gbc_btnNewButton_1);

	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == LegacyEvents.LOAD_PATH_CSS) {
			this.tfCssPath.setText((String) evt.getNewValue());
		} else if (evt.getPropertyName() == LegacyEvents.LOAD_PATH_DB) {
			this.tfDatabasePath.setText((String) evt.getNewValue());
		}
	}

}
