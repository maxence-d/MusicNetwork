package com.MusicNetwork.reloaded.gui;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import org.graphstream.graph.Graph;

import com.MusicNetwork.reloaded.MNOptions;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class MNKeyHandler implements KeyListener {
	MadeLogger logger = MadeUtils.getLogger();

	private final Graph graph;
	private MusicNetworkGui gui;
	private static volatile boolean shiftPressed = false;

	public MNKeyHandler(MusicNetworkGui gui) {
		this.gui = gui;
		this.graph = gui.graph;
	}

	@Override
	public void keyTyped(KeyEvent e) {
	}

	@Override
	public void keyPressed(KeyEvent e) {
		// logger.info(e.getKeyCode());
		graph.setAttribute("ui.stylesheet", "url('" + MNOptions.pathCss + "')");
		if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
			shiftPressed = true;
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {

		if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
			shiftPressed = false;
		}

		gui.mainPanel.revalidate();
		gui.mainPanel.repaint();
	}

	public static boolean isShiftPressed() {
		return shiftPressed;
	}
}
