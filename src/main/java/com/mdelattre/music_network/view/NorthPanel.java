package com.mdelattre.music_network.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeSupport;

import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.mdelattre.music_network.controller.Events;
import com.mdelattre.music_network.controller.Pcs;
import java.awt.event.InputMethodListener;
import java.awt.event.InputMethodEvent;

public class NorthPanel extends JPanel {
	private JTextField textField;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private JTextField textField_1;
	private JTextField tf_Filter;

	/**
	 * Create the panel.
	 */
	public NorthPanel() {
		setMinimumSize(new Dimension(10, 200));
		setMaximumSize(new Dimension(32767, 50));
		setLayout(new BorderLayout(0, 0));

		JPanel panel_1 = new JPanel();
		panel_1.setMinimumSize(new Dimension(10, 200));
		add(panel_1, BorderLayout.CENTER);
		panel_1.setLayout(new BoxLayout(panel_1, BoxLayout.X_AXIS));

		JPanel panel_4 = new JPanel();
		panel_1.add(panel_4);
		panel_4.setLayout(new BoxLayout(panel_4, BoxLayout.Y_AXIS));

		FilePathsPanel filePathsPanel = new FilePathsPanel();
		GridBagLayout gridBagLayout = (GridBagLayout) filePathsPanel.getLayout();
		gridBagLayout.rowWeights = new double[] { 0.0, 0.0, 0.0 };
		gridBagLayout.rowHeights = new int[] { 0, 0, 0 };
		gridBagLayout.columnWeights = new double[] { 0.0, 1.0, 0.0, 0.0 };
		gridBagLayout.columnWidths = new int[] { 0, 0, 0, 0 };
		panel_4.add(filePathsPanel);
		
		JLabel lblNewLabel_5 = new JLabel("Filter:");
		GridBagConstraints gbc_lblNewLabel_5 = new GridBagConstraints();
		gbc_lblNewLabel_5.anchor = GridBagConstraints.EAST;
		gbc_lblNewLabel_5.insets = new Insets(0, 0, 0, 5);
		gbc_lblNewLabel_5.gridx = 0;
		gbc_lblNewLabel_5.gridy = 2;
		filePathsPanel.add(lblNewLabel_5, gbc_lblNewLabel_5);
		
		tf_Filter = new JTextField();
        DocumentListener dl = new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                updateFieldState();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateFieldState();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateFieldState();
            }

            protected void updateFieldState() {
            	pcs.firePropertyChange("FILTER", null, tf_Filter.getText());
            }
        };
        
		tf_Filter.getDocument().addDocumentListener(dl);
		
		GridBagConstraints gbc_tf_Filter = new GridBagConstraints();
		gbc_tf_Filter.insets = new Insets(0, 0, 0, 5);
		gbc_tf_Filter.fill = GridBagConstraints.HORIZONTAL;
		gbc_tf_Filter.gridx = 1;
		gbc_tf_Filter.gridy = 2;
		filePathsPanel.add(tf_Filter, gbc_tf_Filter);
		tf_Filter.setColumns(10);

		JPanel panel_5 = new JPanel();
		panel_5.setBorder(new EmptyBorder(5, 5, 5, 5));
		panel_4.add(panel_5);
		GridBagLayout gbl_panel_5 = new GridBagLayout();
		gbl_panel_5.columnWidths = new int[] { 0, 0, 0, 0, 0 };
		gbl_panel_5.rowHeights = new int[] { 0, 0, 0, 0 };
		gbl_panel_5.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_panel_5.rowWeights = new double[] { 0.0, 0.0, 0.0, Double.MIN_VALUE };
		panel_5.setLayout(gbl_panel_5);

		JLabel lblNewLabel_2 = new JLabel("Artists:");
		GridBagConstraints gbc_lblNewLabel_2 = new GridBagConstraints();
		gbc_lblNewLabel_2.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel_2.gridx = 0;
		gbc_lblNewLabel_2.gridy = 0;
		panel_5.add(lblNewLabel_2, gbc_lblNewLabel_2);

		JCheckBox cbHideComplete = new JCheckBox("Hide Complete");
		GridBagConstraints gbc_cbHideComplete = new GridBagConstraints();
		gbc_cbHideComplete.insets = new Insets(0, 0, 5, 5);
		gbc_cbHideComplete.gridx = 1;
		gbc_cbHideComplete.gridy = 0;
		panel_5.add(cbHideComplete, gbc_cbHideComplete);
		cbHideComplete.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(Events.CB_ARTIST_HIDE_COMPLETE, null, cb.isSelected());
			}
		});

		JCheckBox cbHideUnknown = new JCheckBox("Hide Unknown");
		GridBagConstraints gbc_cbHideUnknown = new GridBagConstraints();
		gbc_cbHideUnknown.insets = new Insets(0, 0, 5, 5);
		gbc_cbHideUnknown.gridx = 2;
		gbc_cbHideUnknown.gridy = 0;
		panel_5.add(cbHideUnknown, gbc_cbHideUnknown);
		cbHideUnknown.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(Events.CB_ARTIST_HIDE_UNKNOWN, null, cb.isSelected());
			}
		});

		JCheckBox cbFollowedOnly = new JCheckBox("Followed Only");
		GridBagConstraints gbc_cbFollowedOnly = new GridBagConstraints();
		gbc_cbFollowedOnly.insets = new Insets(0, 0, 5, 0);
		gbc_cbFollowedOnly.gridx = 3;
		gbc_cbFollowedOnly.gridy = 0;
		panel_5.add(cbFollowedOnly, gbc_cbFollowedOnly);

		cbFollowedOnly.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(Events.CB_FOLLOWED_ONLY, null, cb.isSelected());
			}
		});
		JLabel lblNewLabel_3 = new JLabel("Albums:");
		GridBagConstraints gbc_lblNewLabel_3 = new GridBagConstraints();
		gbc_lblNewLabel_3.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel_3.gridx = 0;
		gbc_lblNewLabel_3.gridy = 1;
		panel_5.add(lblNewLabel_3, gbc_lblNewLabel_3);

		JCheckBox cbHideComplete_1 = new JCheckBox("Hide Complete");
		GridBagConstraints gbc_cbHideComplete_1 = new GridBagConstraints();
		gbc_cbHideComplete_1.insets = new Insets(0, 0, 5, 5);
		gbc_cbHideComplete_1.gridx = 1;
		gbc_cbHideComplete_1.gridy = 1;
		panel_5.add(cbHideComplete_1, gbc_cbHideComplete_1);
		cbHideComplete_1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(Events.CB_ALBUM_HIDE_COMPLETE, null, cb.isSelected());
			}
		});

		JCheckBox cbHideUnknown_1 = new JCheckBox("Hide Unknown");
		GridBagConstraints gbc_cbHideUnknown_1 = new GridBagConstraints();
		gbc_cbHideUnknown_1.insets = new Insets(0, 0, 5, 5);
		gbc_cbHideUnknown_1.gridx = 2;
		gbc_cbHideUnknown_1.gridy = 1;
		panel_5.add(cbHideUnknown_1, gbc_cbHideUnknown_1);
		cbHideUnknown_1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(Events.CB_ALBUM_HIDE_UNKNOWN, null, cb.isSelected());
			}
		});

		JLabel lblNewLabel_4 = new JLabel("Playlists:");
		GridBagConstraints gbc_lblNewLabel_4 = new GridBagConstraints();
		gbc_lblNewLabel_4.insets = new Insets(0, 0, 0, 5);
		gbc_lblNewLabel_4.gridx = 0;
		gbc_lblNewLabel_4.gridy = 2;
		panel_5.add(lblNewLabel_4, gbc_lblNewLabel_4);

		JCheckBox cbHideComplete_2 = new JCheckBox("Hide Complete");
		GridBagConstraints gbc_chckbxNewCheckBox = new GridBagConstraints();
		gbc_chckbxNewCheckBox.insets = new Insets(0, 0, 0, 5);
		gbc_chckbxNewCheckBox.gridx = 1;
		gbc_chckbxNewCheckBox.gridy = 2;
		panel_5.add(cbHideComplete_2, gbc_chckbxNewCheckBox);
		cbHideComplete_2.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(Events.CB_PLAYLIST_HIDE_COMPLETE, null, cb.isSelected());
			}
		});

		JPanel panel_2 = new JPanel();
		panel_2.setBorder(new EmptyBorder(5, 5, 5, 5));
		panel_1.add(panel_2);
		panel_2.setLayout(new BoxLayout(panel_2, BoxLayout.Y_AXIS));

		JPanel panel = new JPanel();
		panel_2.add(panel);
		GridBagLayout gbl_panel = new GridBagLayout();
		gbl_panel.columnWidths = new int[] { 0, 0 };
		gbl_panel.rowHeights = new int[] { 0, 0, 0 };
		gbl_panel.columnWeights = new double[] { 0.0, 1.0 };
		gbl_panel.rowWeights = new double[] { 0.0, 0.0, Double.MIN_VALUE };
		panel.setLayout(gbl_panel);

		JLabel lblNewLabel = new JLabel("Artist ID:");
		GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
		gbc_lblNewLabel.anchor = GridBagConstraints.WEST;
		gbc_lblNewLabel.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel.gridx = 0;
		gbc_lblNewLabel.gridy = 0;
		panel.add(lblNewLabel, gbc_lblNewLabel);

		textField = new JTextField();
		textField.setColumns(10);
		GridBagConstraints gbc_textField = new GridBagConstraints();
		gbc_textField.insets = new Insets(0, 0, 5, 0);
		gbc_textField.fill = GridBagConstraints.BOTH;
		gbc_textField.gridx = 1;
		gbc_textField.gridy = 0;
		panel.add(textField, gbc_textField);

		JLabel lblNewLabel_1 = new JLabel("Playlist ID:");
		GridBagConstraints gbc_lblNewLabel_1 = new GridBagConstraints();
		gbc_lblNewLabel_1.anchor = GridBagConstraints.EAST;
		gbc_lblNewLabel_1.insets = new Insets(0, 0, 0, 5);
		gbc_lblNewLabel_1.gridx = 0;
		gbc_lblNewLabel_1.gridy = 1;
		panel.add(lblNewLabel_1, gbc_lblNewLabel_1);

		textField_1 = new JTextField();
		GridBagConstraints gbc_textField_1 = new GridBagConstraints();
		gbc_textField_1.fill = GridBagConstraints.HORIZONTAL;
		gbc_textField_1.gridx = 1;
		gbc_textField_1.gridy = 1;
		panel.add(textField_1, gbc_textField_1);
		textField_1.setColumns(10);

		JPanel panel_3 = new JPanel();
		panel_2.add(panel_3);

		textField.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					pcs.firePropertyChange(Events.ARTIST_ID_ENTERED, null, textField.getText());
					textField.setText("");
				}
			}
		});

		textField_1.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					pcs.firePropertyChange(Events.PLAYLIST_ID_ENTERED, null, textField_1.getText());
					textField_1.setText("");
				}
			}
		});

		cbHideComplete_2.doClick();
	}

	public void clearTextField() {
		textField.setText("");
	}

	@Override
	public void removeNotify() {
		// TODO Auto-generated method stub
		super.removeNotify();

		// prefs.put("tfDatabasePath", tfDatabasePath.getText());
	}
}
