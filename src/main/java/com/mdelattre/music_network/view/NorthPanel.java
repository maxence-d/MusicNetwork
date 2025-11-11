package com.mdelattre.music_network.view;

import static com.mdelattre.music_network.Main.controller;
import static com.mdelattre.music_network.controller.ControllerEvents.ALBUMS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ALBUMS_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.ARTIST_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.PLAYLISTS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.PLAYLISTS_LOAD_START;
import static com.mdelattre.music_network.controller.ControllerEvents.TRACKS_LOAD_END;
import static com.mdelattre.music_network.controller.ControllerEvents.TRACKS_LOAD_START;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

import com.mdelattre.music_network.Main;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.legacy.LegacyEvents;

import madeutils.MadeUtils;

public class NorthPanel extends JPanel implements PropertyChangeListener {
	private JTextField inputArtist;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private JTextField inputPlaylist;
	MultiProgressDialog dialog = new MultiProgressDialog(null);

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

		JCheckBox cbFollowedOnly = new JCheckBox("Followed Only");
		GridBagConstraints gbc_cbFollowedOnly = new GridBagConstraints();
		gbc_cbFollowedOnly.insets = new Insets(0, 0, 5, 5);
		gbc_cbFollowedOnly.gridx = 1;
		gbc_cbFollowedOnly.gridy = 0;
		panel_5.add(cbFollowedOnly, gbc_cbFollowedOnly);

		cbFollowedOnly.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(LegacyEvents.CB_FOLLOWED_ONLY, null, cb.isSelected());
			}
		});

		JCheckBox cbHideUnknown = new JCheckBox("Hide Placeholders");
		GridBagConstraints gbc_cbHideUnknown = new GridBagConstraints();
		gbc_cbHideUnknown.insets = new Insets(0, 0, 5, 5);
		gbc_cbHideUnknown.gridx = 2;
		gbc_cbHideUnknown.gridy = 0;
		panel_5.add(cbHideUnknown, gbc_cbHideUnknown);
		cbHideUnknown.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(LegacyEvents.CB_ARTIST_HIDE_PLACEHOLDER, null, cb.isSelected());
			}
		});

		JLabel lblNewLabel_2_1 = new JLabel("General:");
		GridBagConstraints gbc_lblNewLabel_2_1 = new GridBagConstraints();
		gbc_lblNewLabel_2_1.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel_2_1.gridx = 0;
		gbc_lblNewLabel_2_1.gridy = 1;
		panel_5.add(lblNewLabel_2_1, gbc_lblNewLabel_2_1);

		JCheckBox cbHideComplete = new JCheckBox("Hide Complete");
		GridBagConstraints gbc_cbHideComplete = new GridBagConstraints();
		gbc_cbHideComplete.insets = new Insets(0, 0, 5, 5);
		gbc_cbHideComplete.gridx = 1;
		gbc_cbHideComplete.gridy = 1;
		panel_5.add(cbHideComplete, gbc_cbHideComplete);
		cbHideComplete.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent event) {
				JCheckBox cb = (JCheckBox) event.getSource();
				pcs.firePropertyChange(LegacyEvents.CB_HIDE_COMPLETE, null, cb.isSelected());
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
		gbl_panel.rowHeights = new int[] { 0, 0, 0, 0, 0, 0 };
		gbl_panel.columnWeights = new double[] { 1.0, 1.0 };
		gbl_panel.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		panel.setLayout(gbl_panel);

		JLabel lblNewLabel = new JLabel("Artist ID:");
		GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
		gbc_lblNewLabel.anchor = GridBagConstraints.WEST;
		gbc_lblNewLabel.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel.gridx = 0;
		gbc_lblNewLabel.gridy = 0;
		panel.add(lblNewLabel, gbc_lblNewLabel);

		inputArtist = new JTextField();
		inputArtist.setColumns(10);
		GridBagConstraints gbc_textField = new GridBagConstraints();
		gbc_textField.weightx = 1.0;
		gbc_textField.insets = new Insets(0, 0, 5, 0);
		gbc_textField.fill = GridBagConstraints.BOTH;
		gbc_textField.gridx = 1;
		gbc_textField.gridy = 0;
		panel.add(inputArtist, gbc_textField);

		JLabel lblNewLabel_1 = new JLabel("Playlist ID:");
		GridBagConstraints gbc_lblNewLabel_1 = new GridBagConstraints();
		gbc_lblNewLabel_1.anchor = GridBagConstraints.WEST;
		gbc_lblNewLabel_1.insets = new Insets(0, 0, 5, 5);
		gbc_lblNewLabel_1.gridx = 0;
		gbc_lblNewLabel_1.gridy = 1;
		panel.add(lblNewLabel_1, gbc_lblNewLabel_1);

		inputPlaylist = new JTextField();
		GridBagConstraints gbc_textField_1 = new GridBagConstraints();
		gbc_textField_1.weightx = 1.0;
		gbc_textField_1.insets = new Insets(0, 0, 5, 0);
		gbc_textField_1.fill = GridBagConstraints.HORIZONTAL;
		gbc_textField_1.gridx = 1;
		gbc_textField_1.gridy = 1;
		panel.add(inputPlaylist, gbc_textField_1);
		inputPlaylist.setColumns(10);

		JButton btnNewButton = new JButton("Clean & Refresh Playlists");
		btnNewButton.setToolTipText(
				"Load all user playlists from Spotify, and locally delete all playlists that do not exist anymore. Also locally load all playlists starting with the mn prefix.");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					controller().cleanPlaylists();
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
			}
		});
		GridBagConstraints gbc_btnNewButton = new GridBagConstraints();
		gbc_btnNewButton.anchor = GridBagConstraints.WEST;
		gbc_btnNewButton.insets = new Insets(0, 0, 5, 5);
		gbc_btnNewButton.gridx = 0;
		gbc_btnNewButton.gridy = 2;
		panel.add(btnNewButton, gbc_btnNewButton);

		JButton btnRefreshLiked = new JButton("Refresh liked songs");
		btnRefreshLiked.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Main.controller().refreshLikedTracks();
			}
		});

		btnRefreshLiked.setHorizontalAlignment(SwingConstants.LEFT);
		GridBagConstraints gbc_btnRefreshLiked = new GridBagConstraints();
		gbc_btnRefreshLiked.anchor = GridBagConstraints.WEST;
		gbc_btnRefreshLiked.insets = new Insets(0, 0, 5, 5);
		gbc_btnRefreshLiked.gridx = 0;
		gbc_btnRefreshLiked.gridy = 3;
		panel.add(btnRefreshLiked, gbc_btnRefreshLiked);

		JButton btnNewButton_1 = new JButton("Load playlists from file");
		btnNewButton_1.setHorizontalAlignment(SwingConstants.LEFT);

		GridBagConstraints gbc_btnNewButton_1 = new GridBagConstraints();
		gbc_btnNewButton_1.anchor = GridBagConstraints.WEST;
		gbc_btnNewButton_1.insets = new Insets(0, 0, 0, 5);
		gbc_btnNewButton_1.gridx = 0;
		gbc_btnNewButton_1.gridy = 4;
		panel.add(btnNewButton_1, gbc_btnNewButton_1);

		btnNewButton_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				final JFileChooser fc = new JFileChooser();
				fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
				int returnVal = fc.showOpenDialog(btnNewButton_1);

				if (returnVal == JFileChooser.APPROVE_OPTION) {
					File file = fc.getSelectedFile();
					MadeUtils.readFile(file).forEach(line -> {
						try {
							controller().inputPlaylist(line);
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
					});
				} else {
				}
			}
		});

		JPanel panel_3 = new JPanel();
		panel_2.add(panel_3);

		var this_ = this;
		inputArtist.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					try {
						SwingUtilities.invokeLater(() -> dialog.setVisible(true));
						class Task extends SwingWorker<Void, Void> {
							@Override
							public Void doInBackground() {
								try {
									Main.controller().inputArtist(inputArtist.getText());
								} catch (Exception e) {
									e.printStackTrace();
								}
								return null;
							}

							@Override
							public void done() {
								dialog.setVisible(false);
								dialog.dispose();
								inputArtist.setText("");
							}
						}
						Task task = new Task();
						task.addPropertyChangeListener(this_);
						task.execute();
					} catch (Exception e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});

		inputPlaylist.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					try {
						SwingUtilities.invokeLater(() -> dialog.setVisible(true));
						class Task extends SwingWorker<Void, Void> {
							@Override
							public Void doInBackground() {
								try {
									Main.controller().inputPlaylist(inputPlaylist.getText());
								} catch (Exception e) {
									e.printStackTrace();
								}
								return null;
							}

							@Override
							public void done() {
								dialog.setVisible(false);
								dialog.dispose();
								inputPlaylist.setText("");
							}
						}
						Task task = new Task();
						task.addPropertyChangeListener(this_);
						task.execute();
					} catch (Exception e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				}
			}
		});

		pcs.addPropertyChangeListener(this);
	}

	public void clearTextField() {
		inputArtist.setText("");
	}

	@Override
	public void removeNotify() {
		// TODO Auto-generated method stub
		super.removeNotify();

		// prefs.put("tfDatabasePath", tfDatabasePath.getText());
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		final String name = evt.getPropertyName();
		switch (name) {
		case ARTIST_LOAD_START:
			dialog.setBar1("Artists", (int) evt.getNewValue(), 0);
			break;
		case ARTIST_LOAD_END:
			dialog.incBar1();
			break;
		case ALBUMS_LOAD_START:
			dialog.setBar2("Albums", (int) evt.getNewValue(), 0);
			break;
		case ALBUMS_LOAD_END:
			dialog.incBar2();
			break;
		case TRACKS_LOAD_START:
			dialog.setBar3("Tracks", (int) evt.getNewValue(), 0);
			break;
		case TRACKS_LOAD_END:
			dialog.incBar3();
			break;
		case PLAYLISTS_LOAD_START:
			dialog.setBar1("Playlists", (int) evt.getNewValue(), 0);
			break;
		case PLAYLISTS_LOAD_END:
			dialog.incBar1();
			break;
		}
	}
}
