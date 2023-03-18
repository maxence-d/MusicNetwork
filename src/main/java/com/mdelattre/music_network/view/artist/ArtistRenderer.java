package com.mdelattre.music_network.view.artist;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.concurrent.Future;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.TableCellRenderer;

import com.mdelattre.music_network.controller.Consts;
import com.mdelattre.music_network.controller.ImageService;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistRenderer extends JPanel implements TableCellRenderer {
	static MadeLogger logger = MadeUtils.getLogger();
	private JLabel name;
	private JLabel image;
	private JLabel completion;
	private ImageService imgService = ImageService.getInstance();
	private JLabel followed;

	public ArtistRenderer() {
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[] { 0, 0, 0, 0, 0 };
		gridBagLayout.rowHeights = new int[] { 60, 60, 0 };
		gridBagLayout.columnWeights = new double[] { 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gridBagLayout.rowWeights = new double[] { 0.0, 0.0, Double.MIN_VALUE };
		setLayout(gridBagLayout);

		image = new JLabel();
		image.setHorizontalAlignment(SwingConstants.CENTER);
		image.setText("image");
		image.setPreferredSize(new Dimension(160, 160));
		image.setMaximumSize(new Dimension(160, 160));
		image.setMinimumSize(new Dimension(160, 160));
		GridBagConstraints gbc_image = new GridBagConstraints();
		gbc_image.gridheight = 2;
		gbc_image.insets = new Insets(0, 0, 5, 5);
		gbc_image.gridx = 0;
		gbc_image.gridy = 0;
		add(image, gbc_image);

		name = new JLabel();
		name.setText("name");
		name.setHorizontalAlignment(SwingConstants.CENTER);
		GridBagConstraints gbc_name = new GridBagConstraints();
		gbc_name.gridheight = 2;
		gbc_name.insets = new Insets(0, 0, 5, 5);
		gbc_name.weightx = 1.0;
		gbc_name.fill = GridBagConstraints.BOTH;
		gbc_name.gridx = 1;
		gbc_name.gridy = 0;
		add(name, gbc_name);

		completion = new JLabel();
		completion.setText("100%");
		completion.setForeground(Color.GRAY);
		GridBagConstraints gbc_completion = new GridBagConstraints();
		gbc_completion.anchor = GridBagConstraints.SOUTH;
		gbc_completion.insets = new Insets(0, 0, 5, 5);
		gbc_completion.gridx = 2;
		gbc_completion.gridy = 0;
		add(completion, gbc_completion);

		followed = new JLabel("\u2661");
		followed.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 22));
		GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
		gbc_lblNewLabel.anchor = GridBagConstraints.NORTH;
		gbc_lblNewLabel.insets = new Insets(0, 0, 0, 5);
		gbc_lblNewLabel.gridx = 2;
		gbc_lblNewLabel.gridy = 1;
		add(followed, gbc_lblNewLabel);

	}

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		Artist artist = (Artist) value;

		name.setText(artist.getName());
		completion.setText(MainWindow.controller().getCompletion(artist).toString());
		if (MainWindow.controller().isFollowed(artist)) {
			followed.setText(Consts.FullHeart);
		} else {
			followed.setText(Consts.EmptyHeart);
		}
		URL url = getUrl(artist);

		ImageIcon img = imgService.getImage(url);
		if (img == null) {
			Future<ImageIcon> future = imgService.loadImage(url);
			int modelRow = table.convertRowIndexToModel(row);
			Thread t = new Thread(new Runnable() {
				public void run() {
					try {
						future.get();
						image.revalidate();
						image.setIcon(imgService.getImage(url));
						((ArtistsViewModel) table.getModel()).fireTableRowsUpdated(modelRow, modelRow);

					} catch (Exception e) {
						logger.exception(e);
					}
				}
			});
			t.start();
		} else {
			image.setIcon(imgService.getImage(url));
		}
		if (table.isCellSelected(row, column)) {
			setBackground(UIManager.getColor("Table.selectionBackground"));
		} else {
			setBackground(UIManager.getColor("Table.background"));
		}

		return this;
	}

	private URL getUrl(Artist artist) {
		URL url = null;
		try {
			if (artist.getImages().length > 1)
				url = new URL(artist.getImages()[1].getUrl());
			else if (artist.getImages().length > 0)
				url = new URL(artist.getImages()[0].getUrl());
			else
				url = null;
		} catch (MalformedURLException e1) {
			logger.exception(e1);
		}
		return url;
	}

}
