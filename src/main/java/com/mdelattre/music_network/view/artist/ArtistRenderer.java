package com.mdelattre.music_network.view.artist;

import java.awt.BorderLayout;
import java.awt.Component;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class ArtistRenderer extends JPanel implements TableCellRenderer {
	static MadeLogger logger = MadeUtils.getLogger();
	JLabel name = new JLabel();
	Map<URL, ImageIcon> cache = new HashMap<>();

	public ArtistRenderer() {
		setLayout(new BorderLayout(0, 0));

		add(name, BorderLayout.CENTER);

	}

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		Artist artist = (Artist) value;

		super.setOpaque(true);

		name.setText(artist.getName());
		try {
			URL url = new URL(artist.getImages()[2].getUrl());
			cache.putIfAbsent(url, new ImageIcon(ImageIO.read(url)));
			name.setIcon(cache.get(url));
		} catch (Exception e) {
			logger.exception(e);
		}
		return this;
	}

}
