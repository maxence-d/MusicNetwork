package com.mdelattre.music_network.view.artist;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.TableCellRenderer;

import com.mdelattre.music_network.controller.Tags;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Album;
import se.michaelthelin.spotify.model_objects.specification.Artist;
import se.michaelthelin.spotify.model_objects.specification.TrackSimplified;

public class ArtistRenderer extends JPanel implements TableCellRenderer {
	static MadeLogger logger = MadeUtils.getLogger();
	Map<URL, ImageIcon> cache = new HashMap<>();
	private JLabel name;
	private JLabel image;
	private JLabel completion;

	public ArtistRenderer() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[] { 0, 0, 0, 0, 0 };
		gridBagLayout.rowHeights = new int[] { 0, 0, 0 };
		gridBagLayout.columnWeights = new double[] { 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gridBagLayout.rowWeights = new double[] { 0.0, 0.0, Double.MIN_VALUE };
		setLayout(gridBagLayout);

		image = new JLabel();
		image.setPreferredSize(new Dimension(160, 160));
		image.setMaximumSize(new Dimension(160, 160));
		image.setMinimumSize(new Dimension(160, 160));
		GridBagConstraints gbc_image = new GridBagConstraints();
		gbc_image.insets = new Insets(0, 0, 5, 5);
		gbc_image.gridx = 0;
		gbc_image.gridy = 0;
		add(image, gbc_image);

		name = new JLabel();
		name.setHorizontalAlignment(SwingConstants.CENTER);
		GridBagConstraints gbc_name = new GridBagConstraints();
		gbc_name.insets = new Insets(0, 0, 5, 5);
		gbc_name.weightx = 1.0;
		gbc_name.fill = GridBagConstraints.BOTH;
		gbc_name.gridx = 1;
		gbc_name.gridy = 0;
		add(name, gbc_name);

		completion = new JLabel();
		completion.setForeground(Color.GRAY);
		GridBagConstraints gbc_completion = new GridBagConstraints();
		gbc_completion.anchor = GridBagConstraints.EAST;
		gbc_completion.insets = new Insets(0, 0, 5, 5);
		gbc_completion.gridx = 2;
		gbc_completion.gridy = 0;
		add(completion, gbc_completion);
	}

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		Artist artist = (Artist) value;

		name.setText(artist.getName());

		getCompletion(artist);

		try {
			URL url = new URL(artist.getImages()[1].getUrl());
			if (cache.containsKey(url) == false) {

				Thread t = new Thread(new Runnable() {
					public void run() {
						try {
							cache.put(url, new ImageIcon(
									ImageIO.read(url).getScaledInstance(160, 160, java.awt.Image.SCALE_SMOOTH)));

							image.setIcon(cache.get(url));
							((ArtistsViewModel) table.getModel()).fireTableCellUpdated(row, column);

						} catch (IOException e) {
							logger.exception(e);
						}
					}
				});
				t.start();
			} else {
				image.setIcon(cache.get(url));
			}
		} catch (Exception e) {
			logger.exception(e);
		}

		if (table.isCellSelected(row, column)) {
			setBackground(UIManager.getColor("Table.selectionBackground"));
		} else {
			setBackground(UIManager.getColor("Table.background"));
		}

		return this;
	}

	private void getCompletion(Artist artist) {
		int listened = 0;
		int total = 0;
		if (MainWindow.controller().getAlbumsForArtist(artist).size() == 0) {
			completion.setText("N/A");
		} else {
			for (Album album : MainWindow.controller().getAlbumsForArtist(artist)) {
				for (TrackSimplified track : Arrays.asList(album.getTracks().getItems())) {
					if (MainWindow.controller().getTagForTrack(track) != Tags.NEW) {
						listened += 1;
					}
					total += 1;
				}
			}
			completion.setText(String.format("%d%%", 100 * listened / total));
		}
	}

}
