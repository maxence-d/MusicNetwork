package com.mdelattre.music_network.frontend;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.JFrame;
import javax.swing.JPanel;

import org.graphstream.graph.*;
import org.graphstream.graph.implementations.*;
import org.graphstream.ui.swingViewer.ViewPanel;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.view.ViewerListener;
import org.graphstream.ui.view.ViewerPipe;

import madeutils.MadeGlobalExceptionHandler;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class TestGui implements ViewerListener, PropertyChangeListener {

	static MadeLogger logger = MadeUtils.getLogger();
	protected boolean loop = true;
	private JPanel mainPanel;

	public static void main(String args[]) {
		System.setProperty("org.graphstream.ui", "swing");

		TestGui mn = new TestGui();
		mn.run();
	}

	public void run() {

		Graph graph = new SingleGraph("Tutorial 1");

		graph.addNode("A");
		graph.addNode("B");
		graph.addNode("C");
		graph.addEdge("AB", "A", "B");
		graph.addEdge("BC", "B", "C");
		graph.addEdge("CA", "C", "A");

		logger.info("logger on ");

		Viewer viewer = new Viewer(graph, Viewer.ThreadingModel.GRAPH_IN_ANOTHER_THREAD);
		viewer.addDefaultView(false); // false indicates "no JFrame".
		viewer.enableAutoLayout();
		ViewPanel view = viewer.getDefaultView();
		viewer.setCloseFramePolicy(Viewer.CloseFramePolicy.EXIT);

		ViewerPipe fromViewer = viewer.newViewerPipe();
		fromViewer.addViewerListener(this);
		fromViewer.addSink(graph);

		viewer.getDefaultView().setMouseManager(new MouseManager());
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
		jframe.getContentPane().add(mainPanel);

		jframe.setVisible(true);
		jframe.requestFocus();
		
		while (loop) {
			fromViewer.pump();
		}
		jframe.dispatchEvent(new WindowEvent(jframe, WindowEvent.WINDOW_CLOSING));

		System.exit(0);
		//viewer.getDefaultView().setMouseManager(this.mnMouseManager);

	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		// TODO Auto-generated method stub

	}

	@Override
	public void viewClosed(String viewName) {
		loop = false;
	}

	@Override
	public void buttonPushed(String id) {
		// TODO Auto-generated method stub

	}

	@Override
	public void buttonReleased(String id) {
		// TODO Auto-generated method stub

	}

}
