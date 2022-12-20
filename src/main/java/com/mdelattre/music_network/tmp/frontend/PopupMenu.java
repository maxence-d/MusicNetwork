package com.mdelattre.music_network.frontend;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import com.mdelattre.music_network.events.Events;
import com.mdelattre.music_network.events.EvtGetRelatedArtists;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class PopupMenu extends JPopupMenu {

	MadeLogger logger = MadeUtils.getLogger();
	private JMenuItem menuGetRelated;
	private MouseManager mouseManager;
	private JMenuItem menuGetDisco;

	public PopupMenu(MouseManager mn) {
		this.mouseManager = mn;

		/* popup menu */

		menuGetRelated = new JMenuItem();
		menuGetRelated.setText("Get related artists");
		menuGetRelated.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				var node = mouseManager.getClickedNode();
				if (node != null) {
					pcs.firePropertyChange(Events.EVT_GET_RELATED_ARTISTS.toString(), null,
							new EvtGetRelatedArtists(node.getId()));
				}
			}
		});
		this.add(menuGetRelated);

		menuGetDisco = new JMenuItem();
		menuGetDisco.setText("Get related artists");
		menuGetDisco.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				var node = mouseManager.getClickedNode();
				if (node != null) {
					pcs.firePropertyChange(Events.EVT_GET_DISCO.toString(), null, node.getId());
				}
			}
		});
		this.add(menuGetDisco);

	}

	public void disableRequireNodeMenus() {
		this.menuGetRelated.setEnabled(false);
	}

	public void enableRequireNodeMenus() {
		this.menuGetRelated.setEnabled(true);
	}

	public class MyMenuItem extends JCheckBoxMenuItem {

		public MyMenuItem() {
		}

		public MyMenuItem(Icon icon) {
			super(icon);
		}

		public MyMenuItem(String text) {
			super(text);
		}

		public MyMenuItem(Action a) {
			super(a);
		}

		public MyMenuItem(String text, Icon icon) {
			super(text, icon);
		}

		public MyMenuItem(String text, boolean b) {
			super(text, b);
		}

		public MyMenuItem(String text, Icon icon, boolean b) {
			super(text, icon, b);
		}

		@Override
		protected void processMouseEvent(MouseEvent evt) {
			if (evt.getID() == MouseEvent.MOUSE_RELEASED && contains(evt.getPoint())) {
				doClick();
				setArmed(true);
			} else {
				super.processMouseEvent(evt);
			}
		}
	}

	/* PCS Boilerplate */
	private PropertyChangeSupport pcs = new PropertyChangeSupport(this);

	public void addPropertyChangeListener(PropertyChangeListener pcl) {
		pcs.addPropertyChangeListener(pcl);
	}

	public void removePropertyChangeListener(PropertyChangeListener pcl) {
		pcs.removePropertyChangeListener(pcl);
	}

}
