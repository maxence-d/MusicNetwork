package com.mdelattre.music_network.frontend;

import java.awt.event.MouseEvent;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

import org.graphstream.graph.Node;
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
	protected PopupMenu mnPopupMenu = new PopupMenu(this);

	protected GraphicElement clickedElement;
	protected GraphicElement clickedElementPrevious;

	protected Set<Node> selectedElements = new TreeSet<>(new Comparator<Node>() {
		@Override
		public int compare(Node o1, Node o2) {
			return o1.getId().compareTo(o2.getId());
		}
	});

	private void clearSelected() {
		for (Node selectedElement : selectedElements) {
			selectedElement.removeAttribute("ui.selected");
		}
		selectedElements.clear();
	}

	@Override
	public void mouseClicked(MouseEvent me) {
		// logger.debug(e);
		view.requestFocus();
	}

	@Override
	public void mousePressed(MouseEvent me) {
		// logger.debug(me);

		if (me.getButton() == MouseEvent.BUTTON1) {
			clickedElementPrevious = clickedElement;
			if (clickedElementPrevious != null) {
				clickedElementPrevious.removeAttribute("ui.clicked");
			}
			clickedElement = view.findNodeOrSpriteAt(me.getX(), me.getY());
			if (clickedElement != null) {
				clickedElement.addAttribute("ui.clicked");
			}

			if (KeyHandler.isShiftPressed() == false) {
				clearSelected();
				if (clickedElement != null) {
					selectedElements.add((Node) clickedElement);
				}
			} else {
				if (clickedElementPrevious != null) {
					clickedElementPrevious.addAttribute("ui.selected");
					selectedElements.add((Node) clickedElementPrevious);
				}
				if (clickedElement != null) {
					clickedElement.addAttribute("ui.selected");
					selectedElements.add((Node) clickedElement);
				}
			}
		}

		if (me.getButton() == MouseEvent.BUTTON3) {
			mnPopupMenu.show(me.getComponent(), me.getX(), me.getY());
		}

	}

	public Node getClickedNode() {
		if (clickedElement != null) {
			if (clickedElement.getSelectorType() == Selector.Type.NODE) {
				return (Node) clickedElement;
			}
		}
		return null;
	}

	@Override
	public void mouseReleased(MouseEvent me) {
		// logger.debug(e);
	}

	@Override
	public void mouseEntered(MouseEvent me) {
		// logger.debug(e);
	}

	@Override
	public void mouseExited(MouseEvent me) {
		// logger.debug(e);
	}

	@Override
	public void mouseDragged(MouseEvent me) {
		// logger.debug(e);
	}

	@Override
	public void mouseMoved(MouseEvent me) {
		// logger.debug(e);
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