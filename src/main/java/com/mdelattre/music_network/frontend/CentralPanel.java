package com.mdelattre.music_network.frontend;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.ui.swing.SwingGraphRenderer;
import org.graphstream.ui.swing_viewer.DefaultView;
import org.graphstream.ui.swing_viewer.SwingViewer;
import org.graphstream.ui.view.View;

import com.mdelattre.music_network.events.EventsDb;
import com.mdelattre.music_network.model.Artist;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class CentralPanel extends JPanel implements PropertyChangeListener {
	static MadeLogger logger = MadeUtils.getLogger();

	private Graph graph;
	private SwingViewer viewer;
	private View view;

	/**
	 * Create the panel.
	 */
	public CentralPanel() {

		setBorder(new EmptyBorder(5, 5, 5, 5));
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		graph = new MultiGraph("embedded");
		viewer = new SwingViewer(graph, SwingViewer.ThreadingModel.GRAPH_IN_GUI_THREAD);
		viewer.enableAutoLayout();
		add((DefaultView) viewer.addDefaultView(false, new SwingGraphRenderer()), BorderLayout.CENTER);
		view = viewer.getDefaultView();
		view.getCamera().resetView();

	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		logger.debug("%s : %s", evt.getPropertyName(), evt.getNewValue());
		Artist artist;
		switch (EventsDb.valueOf(evt.getPropertyName())) {
		case DB_ARTIST_ADD:
			artist = (Artist) evt.getNewValue();
			graph.addNode(artist.getId()).setAttribute("ui.label", artist.getName());
			break;
		case DB_ARTIST_INFO:
			artist = (Artist) evt.getNewValue();
			graph.addNode(artist.getId()).setAttribute("ui.label", artist.getName());
			break;
		default:
			break;
		}
	}

}
