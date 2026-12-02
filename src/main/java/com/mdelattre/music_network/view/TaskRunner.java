package com.mdelattre.music_network.view;

import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

public class TaskRunner {

	public static void run(JDialog dialog, Runnable action) {
		new SwingWorker<Void, Void>() {
			@Override
			protected Void doInBackground() {
				SwingUtilities.invokeLater(() -> dialog.setVisible(true));
				action.run();
				return null;
			}

			@Override
			protected void done() {
				dialog.setVisible(false);
				dialog.dispose();
			}
		}.execute();
	}
}
