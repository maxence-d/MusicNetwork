package com.mdelattre.music_network.frontend;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class KeyHandler implements KeyListener {
	MadeLogger logger = MadeUtils.getLogger();

	private static volatile boolean shiftPressed = false;

	public KeyHandler() {
	}

	@Override
	public void keyTyped(KeyEvent e) {
	}

	@Override
	public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
			shiftPressed = true;
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
			shiftPressed = false;
		}
	}

	public static boolean isShiftPressed() {
		return shiftPressed;
	}
}
