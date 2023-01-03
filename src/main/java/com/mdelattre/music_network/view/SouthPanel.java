package com.mdelattre.music_network.view;

import java.awt.Dimension;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import com.mdelattre.music_network.view.related.RelatedArtistPanel;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import madeutils.gui.LoggerTextPane;

public class SouthPanel extends JPanel {
	MadeLogger logger = MadeUtils.getLogger();

	public SouthPanel() {
		setPreferredSize(new Dimension(10, 200));
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		add(tabbedPane);

		RelatedArtistPanel panel = new RelatedArtistPanel();
		tabbedPane.addTab("Related artists", null, panel, null);

		LoggerTextPane loggerTextPane = new LoggerTextPane().setLogger(logger.getLogger());
		tabbedPane.addTab("Logger", null, loggerTextPane, null);

		StatusBar statusBar = new StatusBar();
		add(statusBar);
	}

}
