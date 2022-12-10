package com.MusicNetwork.reloaded.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Panel;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.ui.swingViewer.ViewPanel;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.view.ViewerListener;
import org.graphstream.ui.view.ViewerPipe;

import com.MusicNetwork.reloaded.EnumArtistTag;
import com.MusicNetwork.reloaded.MNArtistFactory;
import com.MusicNetwork.reloaded.MNKernel;
import com.MusicNetwork.reloaded.MNMonoArtist;
import com.MusicNetwork.reloaded.MNOptions;
import com.MusicNetwork.reloaded.model.MnArtistLastFm;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import madeutils.gui.LoggerTextPane;

/**
 * test
 */
public class MusicNetworkGui implements ViewerListener,  PropertyChangeListener{
	private final MNKernel mnKernel;
	MadeLogger logger = MadeUtils.getLogger();
	protected Graph graph;
	private double viewPc;
	private BigDecimal zerofive = new BigDecimal("0.5");
	private BigDecimal zerozeroone = new BigDecimal("0.01");
	private MNMouseManager mnMouseManager;
	private MNPopupMenu popupMenu;
	protected boolean loop = true;
	protected JEditorPane searchBar;
	protected JPanel mainPanel;
	protected PanelBrowser panelBrowser;
	protected JButton btnSave;

	public MusicNetworkGui(MNKernel mnKernel) {
		this.mnKernel = mnKernel;
	}

	public void run() {
		mnMouseManager = new MNMouseManager();
		panelBrowser = new PanelBrowser(mnMouseManager);

		mnKernel.loadCSV();
		mnKernel.loadSources();

		graph = new MultiGraph("asdf");
		graph.setStrict(true);
		graph.setAutoCreate(false); // create nodes if they dont exist
		loadGraph(graph);

		Viewer viewer = new Viewer(graph, Viewer.ThreadingModel.GRAPH_IN_ANOTHER_THREAD);
		viewer.addDefaultView(false); // false indicates "no JFrame".
		viewer.enableAutoLayout();
		ViewPanel view = viewer.getDefaultView();

		viewer.getDefaultView().setMouseManager(this.mnMouseManager);
		viewer.getDefaultView().addMouseWheelListener(new MouseWheelListener() {
			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {
				int notches = e.getWheelRotation();
				if (notches < 0) {
					viewPc = viewPc * 0.9;
				} else {
					viewPc = viewPc * 1.1;
				}
				view.getCamera().setViewPercent(viewPc);

			}
		});
		viewPc = 10;
		view.getCamera().setViewPercent(viewPc);

		viewer.getDefaultView().addKeyListener(new MNKeyHandler(this));

		JFrame jframe = new JFrame();
		jframe.setSize(new Dimension(800, 600));
		jframe.addWindowListener(new WindowAdapter() {

			@Override

			public void windowClosing(WindowEvent e) {
				loop = false;

			}

		});

		mainPanel = new JPanel(new BorderLayout());
		mainPanel.add(view, BorderLayout.CENTER);

		mainPanel.add(panelBrowser, BorderLayout.EAST);

		searchBar = new JEditorPane();
		searchBar.setBorder(new LineBorder(Color.BLACK));
		searchBar.getDocument().addDocumentListener(new DocumentListener() {

			@Override
			public void insertUpdate(DocumentEvent e) {
				searchRefresh();

			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				searchRefresh();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
			}
		});

		LoggerTextPane loggerGui = new LoggerTextPane();
		loggerGui.setLogger(logger.getLogger());
		loggerGui.setPreferredSize(new Dimension(0, 100));

		btnSave = new JButton("Save");
		btnSave.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				mnKernel.writeOutput();
			}
		});

		Panel p = new Panel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

		Panel h = new Panel();
		h.setLayout(new BoxLayout(h, BoxLayout.X_AXIS));
		h.add(searchBar);
		h.add(btnSave);
		p.add(h);
		p.add(loggerGui);
		mainPanel.add(p, BorderLayout.SOUTH);

		mainPanel.addKeyListener(new MNKeyHandler(this));
		jframe.getContentPane().add(mainPanel);
		jframe.addKeyListener(new MNKeyHandler(this));
		jframe.setVisible(true);
		jframe.requestFocus();

		graph.setAttribute("ui.stylesheet", "url('" + MNOptions.pathCss + "')");

		popupMenu = new MNPopupMenu(mnMouseManager, mnKernel, this);
		mnMouseManager.setPopupMenu(popupMenu);

		// The default action when closing the view is to quit
		// the program.
		viewer.setCloseFramePolicy(Viewer.CloseFramePolicy.EXIT);

		// We connect back the viewer to the graph,
		// the graph becomes a sink for the viewer.
		// We also install us as a viewer listener to
		// intercept the graphic events.

		ViewerPipe fromViewer = viewer.newViewerPipe();
		fromViewer.addViewerListener(this);
		fromViewer.addSink(graph);

		// load obbservers
		this.panelBrowser.addPropertyChangeListener(this);
		/*
		Timer timer = new Timer();
		MyTimer timed = new MyTimer(graph);
		timer.schedule(timed, 250, 250);
		 */

		while (loop) {
			fromViewer.pump();
		}
		mnKernel.writeOutput();

		jframe.dispatchEvent(new WindowEvent(jframe, WindowEvent.WINDOW_CLOSING));

		System.exit(0);
	}

	private void loadGraph(Graph graph) {
		refreshNodes();
		refreshEdges();
		setNodesSizes();
	}

	public void refreshNodes() {
		for (MNMonoArtist monoArtist : MNArtistFactory.getAllMonoArtists().values()) {
			addNodeIfNotExist(monoArtist);
		}
	}

	public void refreshEdges() {
		Map<MnArtistLastFm, List<MnArtistLastFm>> edges = MNArtistFactory.getAllEdges().getBag();
		for (MnArtistLastFm srcArtist : edges.keySet()) {
			for (MnArtistLastFm dstArtist : edges.get(srcArtist)) {
				MNMonoArtist monoSrc = MNArtistFactory.getAllMonoArtists().get(srcArtist.getUrl());
				MNMonoArtist monoDst = MNArtistFactory.getAllMonoArtists().get(dstArtist.getUrl());
				String edgeId = monoSrc.getUidAsStr() + "_" + monoDst.getUidAsStr();
				if (graph.getEdge(edgeId) == null) {
					Edge newEdge = graph.addEdge(edgeId, monoSrc.getUidAsStr(), monoDst.getUidAsStr(), true);
				}
			}
		}
		panelBrowser.updateNodeSet(graph.getNodeSet());
	}

	public void displayNewArtist(MNMonoArtist monoArtist) {
		displayNewArtist(monoArtist, true);
	}

	private void configureNode(Node node, MNMonoArtist monoArtist) {

		if (monoArtist.getAllTags().contains(EnumArtistTag.LIKED)) {
			node.addAttribute("ui.class", "liked");
			return;
		}
		if (monoArtist.getAllTags().contains(EnumArtistTag.UNLIKED)) {
			node.addAttribute("ui.class", "unliked");
			return;
		}
		if (monoArtist.getAllTags().contains(EnumArtistTag.KNOWN)) {
			node.addAttribute("ui.class", "known");
			node.addAttribute("ui.known");
			return;
		}
		node.addAttribute("ui.class", "unknown");
	}

	public void removeArtist(MNMonoArtist mnMonoArtist) {
		Node node;
		if (graph.getNode(mnMonoArtist.getUidAsStr()) != null) {
			graph.removeNode(mnMonoArtist.getUidAsStr());
		}
	}

	public Node addNodeIfNotExist(MNMonoArtist monoArtist) {
		Node node;
		if (graph.getNode(monoArtist.getUidAsStr()) == null) {
			node = graph.addNode(monoArtist.getUidAsStr());
			node.addAttribute("ui.label", monoArtist.getName());

			if (null == node.getAttribute("ui.style")) {
				node.addAttribute("ui.style", "size:50px;");
			}

		} else {
			// node already exists, normally because it wys created by a previous node with edge to this node
			node = graph.getNode(monoArtist.getUidAsStr());
		}
		configureNode(node, monoArtist);
		return node;
	}

	public void displayNewArtist(MNMonoArtist monoArtist, boolean setSizes) {
		Node node;
		node = addNodeIfNotExist(monoArtist);
		configureNode(node, monoArtist);

		if (setSizes) {
			setNodesSizes();
			searchRefresh();
		}
	}

	public void viewClosed(String id) {
		loop = false;
	}

	public void buttonPushed(String id) {
	}

	public void buttonReleased(String id) {
	}

	public void setNodesSizes() {
		for (Node n : graph.getEachNode()) {
			setNodeSize(n);
		}
	}

	public void setNodeSize(Node n) {

		if (null == n.getAttribute("ui.style")) {
			n.addAttribute("ui.style", "size:0px;");
		}

		MnArtistLastFm artist = MNArtistFactory.getArtistWithUid(n.getId());

		if (artist.getListeners() < 100) {
			n.setAttribute("ui.style", n.getAttribute("ui.style") + " size: 10px;");
		}

		else if (artist.getListeners() < 1000) {
			n.setAttribute("ui.style", n.getAttribute("ui.style") + " size: 20px;");
		}

		else if (artist.getListeners() < 10000) {
			n.setAttribute("ui.style", n.getAttribute("ui.style") + " size: 25px;");
		}

		else if (artist.getListeners() < 25000) {
			n.setAttribute("ui.style", n.getAttribute("ui.style") + " size: 30px;");
		}

		else if (artist.getListeners() < 50000) {
			n.setAttribute("ui.style", n.getAttribute("ui.style") + " size: 40px;");
		}

		else if (artist.getListeners() < 100000) {
			n.setAttribute("ui.style", n.getAttribute("ui.style") + " size: 50px;");
		} else {
			n.setAttribute("ui.style", n.getAttribute("ui.style") + " size: 75px;");
		}

	}

	String searchString = "";

	public void searchClear() {
		searchString = "";
		searchRefresh();
	}

	public void searchAdd(Character keyChar) {
		searchRefresh();
	}

	public void searchBackspace() {
		if (searchString.length() > 0) {
			searchString = searchString.substring(0, searchString.length() - 1);
		}
		searchRefresh();
	}

	void searchRefresh() {

		String searchString = searchBar.getText();
		for (Node node : graph) {
			if (searchString.isEmpty()) {
				node.setAttribute("ui.style", node.getAttribute("ui.style") + " text-size: 12px;");
			} else {
				if (node.getAttribute("ui.label", String.class).toUpperCase().contains(searchString.toUpperCase())) {
					node.setAttribute("ui.style", node.getAttribute("ui.style") + " text-size: 32px;");
				} else {
					node.setAttribute("ui.style", node.getAttribute("ui.style") + " text-size: 12px;");
				}
			}
		}

		popupMenu.menuGetFromSearch.setText("Get: " + searchString);

		if (searchString.length() > 0) {
			searchBar.setVisible(true);
			popupMenu.menuGetFromSearch.setText("Get: " + searchString);
			popupMenu.menuGetFromSearch.setEnabled(true);
		} else {
			/*
			searchBar.setText("");
			searchBar.setVisible(false);
			*/
			popupMenu.menuGetFromSearch.setText("");
			popupMenu.menuGetFromSearch.setEnabled(false);
		}

	}

	public void propertyChange(PropertyChangeEvent evt) {
		this.mnKernel.loadNewArtistSpotify((String) evt.getNewValue());
    }

}
