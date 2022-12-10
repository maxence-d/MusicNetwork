package com.MusicNetwork.reloaded.gui;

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

public class MNMouseManager implements org.graphstream.ui.view.util.MouseManager {
	MadeLogger logger = MadeUtils.getLogger();
	MouseEvent last = null;

	/**
	 * The view this manager operates upon.
	 */
	protected View view;

	/**
	 * The graph to modify according to the view actions.
	 */
	protected GraphicGraph graph;

	protected GraphicElement clickedElement;
	protected GraphicElement clickedElementPrevious;
	protected MNPopupMenu mnPopupMenu;
	protected Set<Node> selectedElements = new TreeSet<>(new Comparator<Node>() {
		@Override
		public int compare(Node o1, Node o2) {
			return o1.getId().compareTo(o2.getId());
		}
	});

	@Override
	public void init(GraphicGraph gg, View view) {
		this.graph = gg;
		this.view = view;
		view.addMouseListener(this);
		view.addMouseMotionListener(this);

	}

	@Override
	public void release() {
		view.removeMouseListener(this);
		view.removeMouseMotionListener(this);
	}

	@Override
	public void mouseClicked(MouseEvent me) {
		view.requestFocus();
	}

	protected void updateSelected(Set<String> ids) {
		clearSelected();
		for (String id : ids) {
			Node node = graph.getNode(id);
			selectedElements.add(node);
			node.addAttribute("ui.selected");
		}

	}

	private void clearSelected() {
		for (Node selectedElement : selectedElements) {
			selectedElement.removeAttribute("ui.selected");
		}
		selectedElements.clear();
	}

	@Override
	public void mousePressed(MouseEvent me) {

		if (me.getButton() == MouseEvent.BUTTON1) {
			clickedElementPrevious = clickedElement;
			if (clickedElementPrevious != null) {
				clickedElementPrevious.removeAttribute("ui.clicked");
			}
			clickedElement = view.findNodeOrSpriteAt(me.getX(), me.getY());
			if (clickedElement != null) {
				clickedElement.addAttribute("ui.clicked");
			}

			if (MNKeyHandler.isShiftPressed() == false) {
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

		if ((clickedElement != null) || (selectedElements.isEmpty() == false)) {
			mnPopupMenu.enableRequireNodeMenus();
		} else {
			mnPopupMenu.disableRequireNodeMenus();
		}
		if (me.getButton() == MouseEvent.BUTTON3) {
			mnPopupMenu.fillAlbums();
			if (selectedElements.isEmpty() == false) {
				mnPopupMenu.fillMerge(selectedElements);
			} else {
				mnPopupMenu.disableMerge();
			}

			mnPopupMenu.show(me.getComponent(), me.getX(), me.getY());
		}

	}

	@Override
	public void mouseReleased(MouseEvent me) {
		last = null;
	}

	@Override
	public void mouseEntered(MouseEvent me) {
	}

	@Override
	public void mouseExited(MouseEvent me) {
	}

	@Override
	public void mouseDragged(MouseEvent me) {

		if (last != null) {
			Point3 p1 = view.getCamera().getViewCenter();
			Point3 p2 = view.getCamera().transformGuToPx(p1.x, p1.y, 0);
			int xdelta = me.getX() - last.getX();// determine direction
			int ydelta = me.getY() - last.getY();// determine direction
			p2.x -= xdelta;
			p2.y -= ydelta;
			Point3 p3 = view.getCamera().transformPxToGu(p2.x, p2.y);
			view.getCamera().setViewCenter(p3.x, p3.y, 0);
		}
		last = me;
	}

	@Override
	public void mouseMoved(MouseEvent me) {
	}

	public Node getClickedNode() {

		if (clickedElement != null) {
			if (clickedElement.getSelectorType() == Selector.Type.NODE) {
				return (Node) clickedElement;
			}
		}
		return null;
	}

	public void setPopupMenu(MNPopupMenu popupMenu) {
		this.mnPopupMenu = popupMenu;
		mnPopupMenu.disableRequireNodeMenus();
	}

	public Set<Node> getSelectedElements() {
		return selectedElements;
	}

}