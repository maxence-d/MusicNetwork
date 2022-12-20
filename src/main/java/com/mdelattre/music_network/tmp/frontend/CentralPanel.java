package com.mdelattre.music_network.frontend;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.ui.swingViewer.ViewPanel;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.view.ViewerPipe;

import com.mdelattre.music_network.events.Events;
import com.mdelattre.music_network.events.EvtReloadCss;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class CentralPanel extends JPanel implements PropertyChangeListener {
	static MadeLogger logger = MadeUtils.getLogger();

	private Graph graph;
	private Viewer viewer;
	private ViewPanel view;

	protected ViewerPipe pipe;

	protected MouseManager mouseManager;

	/**
	 * Create the panel.
	 */
	public CentralPanel() {

		setBorder(new EmptyBorder(5, 5, 5, 5));
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		graph = new MultiGraph("embedded");
		graph.setAutoCreate(true);
		graph.setStrict(false);
		viewer = new Viewer(graph, Viewer.ThreadingModel.GRAPH_IN_GUI_THREAD);
		viewer.enableAutoLayout();
		viewer.addDefaultView(false); // false indicates "no JFrame".
		view = viewer.getDefaultView();
		view.getCamera().resetView();
		add(view, BorderLayout.CENTER);
		mouseManager = new MouseManager();
		viewer.getDefaultView().setMouseManager(mouseManager);
		viewer.getDefaultView().addKeyListener(new KeyHandler());
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		logger.debug("%s : %s", evt.getPropertyName(), evt.getNewValue());
		Artist artist;
		try {
			switch (Events.valueOf(evt.getPropertyName())) {
			case EVT_DB_PATH:
				break;
			case EVT_LOAD_CSS:
				EvtReloadCss reloadEvt = (EvtReloadCss) evt.getNewValue();
				graph.setAttribute("ui.stylesheet", "url('" + reloadEvt.getPath() + "')");
				break;
			case EVT_MN_SAVE:
				break;
			case EVT_SP_ID_ENTERED:
				break;
			case DB_ARTIST_ADD:
				artist = (Artist) evt.getNewValue();
				putArtistOnGraph(artist);
				break;
			case DB_ARTIST_INFO:
				artist = (Artist) evt.getNewValue();
				putArtistOnGraph(artist);
				break;
			default:
				break;
			}
		} catch (Exception e) {
			logger.exception(e);
		}
	}

	void putArtistOnGraph(Artist artist) {
		graph.addNode(artist.getId()).setAttribute("ui.label", artist.getName());
		for (Artist related : db) {
			try {
				graph.addEdge(String.format("%s_%s", artist.getId(), related.getId()), artist.getId(), related.getId(),
						true);
			} catch (Exception e) {
				logger.exception(e);
			}
		}
	}

}
