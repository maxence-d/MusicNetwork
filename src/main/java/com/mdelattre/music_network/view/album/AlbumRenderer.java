package com.mdelattre.music_network.view.album;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Collections;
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

import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Album;

public class AlbumRenderer extends JPanel implements TableCellRenderer {
	static MadeLogger logger = MadeUtils.getLogger();
	Map<URL, ImageIcon> cache = Collections.synchronizedMap(new HashMap<>());
	private JLabel name;
	private JLabel image;
	private JLabel completion;

	public AlbumRenderer() {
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

		BufferedImage image = new BufferedImage(160, 160, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = image.createGraphics();

		graphics.setPaint(new Color(0, 0, 0));
		graphics.fillRect(0, 0, image.getWidth(), image.getHeight());

		ImageIcon imageIcon = new ImageIcon(image);
		cache.put(null, imageIcon);
	}

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		
		//Track column
		if(column == 1) {
			return new JLabel((int)value +"");
		}
		
		// Main column
		Album album = (Album) value;

		name.setText(album.getName());
		completion.setText(MainWindow.controller().getAlbumCompletion(album));

		URL url = getUrl(album);

		if (url != null) {
			try {
				if (cache.containsKey(url) == false) {
					image.setIcon(cache.get(null));
					int modelRow = table.convertRowIndexToModel(row);
					Thread t = new Thread(new Runnable() {
						public void run() {
							try {
								image.setIcon(null);
								image.revalidate();
								cache.put(url, new ImageIcon(
										ImageIO.read(url).getScaledInstance(160, 160, java.awt.Image.SCALE_SMOOTH)));
								image.setIcon(cache.get(url));
								((AlbumsViewModel) table.getModel()).fireTableRowsUpdated(modelRow, modelRow);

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
		} else {
			image.setIcon(null);
		}

		if (table.isCellSelected(row, column)) {
			setBackground(UIManager.getColor("Table.selectionBackground"));
		} else {
			setBackground(UIManager.getColor("Table.background"));
		}

		return this;
	}

	private URL getUrl(Album album) {
		URL url = null;
		try {
			if (album.getImages().length > 1)
				url = new URL(album.getImages()[1].getUrl());
			else if (album.getImages().length > 0)
				url = new URL(album.getImages()[0].getUrl());
			else
				url = null;
		} catch (MalformedURLException e1) {
			logger.exception(e1);
		}
		return url;
	}

}
