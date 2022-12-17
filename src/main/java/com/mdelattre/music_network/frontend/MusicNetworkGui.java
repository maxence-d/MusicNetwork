package com.mdelattre.music_network.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.ui.swing.SwingGraphRenderer;
import org.graphstream.ui.swing_viewer.DefaultView;
import org.graphstream.ui.swing_viewer.SwingViewer;
import org.graphstream.ui.view.View;

import com.mdelattre.music_network.backend.Kernel;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import madeutils.gui.LoggerTextPane;

public class MusicNetworkGui {

	private JFrame frame;
	private Graph graph;
	private SwingViewer viewer;
	private View view;
	private Kernel kernel;
	MadeLogger logger = MadeUtils.getLogger();
	protected JPanel east;
	private EastPanel eastPanel;
	private NorthPanel north;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					MusicNetworkGui window = new MusicNetworkGui();
					window.frame.setVisible(true);
					window.kernel = new Kernel();

					window.eastPanel.addPropertyChangeListener(window.kernel);
					window.north.addPropertyChangeListener(window.kernel);
					window.north.fireEvents();
					window.kernel.initialize();
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public MusicNetworkGui() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JPanel center = new JPanel();
		center.setBorder(new EmptyBorder(5, 5, 5, 5));
		center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
		frame.getContentPane().add(center, BorderLayout.CENTER);

		graph = new MultiGraph("embedded");
		viewer = new SwingViewer(graph, SwingViewer.ThreadingModel.GRAPH_IN_GUI_THREAD);
		viewer.enableAutoLayout();
		center.add((DefaultView) viewer.addDefaultView(false, new SwingGraphRenderer()), BorderLayout.CENTER);
		view = viewer.getDefaultView();
		view.getCamera().resetView();

		north = new NorthPanel();
		frame.getContentPane().add(north, BorderLayout.NORTH);

		JPanel south = new JPanel();
		south.setBorder(new EmptyBorder(5, 5, 5, 5));
		south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
		frame.getContentPane().add(south, BorderLayout.SOUTH);

		LoggerTextPane loggerGui = new LoggerTextPane();
		loggerGui.setLogger(logger.getLogger());
		loggerGui.setPreferredSize(new Dimension(0, 100));
		south.add(loggerGui);

		east = new JPanel();
		frame.getContentPane().add(east, BorderLayout.EAST);
		east.setLayout(new BorderLayout(0, 0));

		eastPanel = new EastPanel();
		east.add(eastPanel);

	}

}
