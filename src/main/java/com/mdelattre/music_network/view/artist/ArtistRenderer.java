package com.mdelattre.music_network.view.artist;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.net.URL;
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

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistRenderer extends JPanel implements TableCellRenderer {
	static MadeLogger logger = MadeUtils.getLogger();
	JLabel name = new JLabel("Hello");
	Map<URL, ImageIcon> cache = new HashMap<>();
	private JLabel image;

	public ArtistRenderer() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[] { 0, 0 };
		gridBagLayout.rowHeights = new int[] { 0 };
		gridBagLayout.columnWeights = new double[] { 0.0, 1.0 };
		gridBagLayout.rowWeights = new double[] { 0.0 };
		setLayout(gridBagLayout);

		image = new JLabel("");
		image.setPreferredSize(new Dimension(160, 160));
		image.setMaximumSize(new Dimension(160, 160));
		image.setMinimumSize(new Dimension(160, 160));
		GridBagConstraints gbc_image = new GridBagConstraints();
		gbc_image.fill = GridBagConstraints.BOTH;
		gbc_image.insets = new Insets(5, 5, 5, 5);
		gbc_image.gridx = 0;
		gbc_image.gridy = 0;
		add(image, gbc_image);
		name.setHorizontalAlignment(SwingConstants.CENTER);
		name.setFont(new Font("Tahoma", Font.PLAIN, 16));

		GridBagConstraints gbc_name = new GridBagConstraints();
		gbc_name.fill = GridBagConstraints.HORIZONTAL;
		gbc_name.insets = new Insets(5, 5, 5, 5);
		gbc_name.anchor = GridBagConstraints.WEST;
		gbc_name.gridx = 1;
		gbc_name.gridy = 0;
		add(name, gbc_name);

		super.setOpaque(true);
	}

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		Artist artist = (Artist) value;

		name.setText(artist.getName());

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

}
