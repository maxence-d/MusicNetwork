package com.mdelattre.music_network.frontend;

import java.awt.event.MouseEvent;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

import org.graphstream.graph.Node;
import org.graphstream.ui.geom.Point3;
import org.graphstream.ui.graphicGraph.GraphicElement;
import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.graphicGraph.stylesheet.Selector;
import org.graphstream.ui.view.View;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MouseManager implements org.graphstream.ui.view.util.MouseManager {
	MadeLogger logger = MadeUtils.getLogger();
	private GraphicGraph graph;
	private View view;

	@Override
	public void mouseClicked(MouseEvent e) {
		logger.debug(e);
	}

	@Override
	public void mousePressed(MouseEvent e) {
		logger.debug(e);
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		logger.debug(e);
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		logger.debug(e);
	}

	@Override
	public void mouseExited(MouseEvent e) {
		logger.debug(e);
	}

	@Override
	public void mouseDragged(MouseEvent e) {
		logger.debug(e);
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		logger.debug(e);
	}

	@Override
	public void init(GraphicGraph gg, View view) {
		this.graph = gg;
		this.view = view;
		view.addMouseListener(this);
		view.addMouseMotionListener(this);
	}

	@Override
	public void release() {
	}


}