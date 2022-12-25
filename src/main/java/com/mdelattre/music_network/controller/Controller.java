package com.mdelattre.music_network.controller;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import com.mdelattre.music_network.model.Model;
import com.mdelattre.music_network.view.MainWindow;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class Controller implements PropertyChangeListener {

	static MadeLogger logger = MadeUtils.getLogger();
	private Model model;
	private MainWindow view;
	private SpotifyService sp;

	public Controller(Model model, MainWindow view) {
		this.model = model;
		this.view = view;
		this.view.addPropertyChangeListener(this);
		this.addPropertyChangeListener(view);
		this.sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName() == Events.USER_SEARCH_ID) {
			String spId = (String) evt.getNewValue();
			Artist artist = model.getArtist(spId);
			if (artist != null) {
				logger.info("Artist %s already in the model (%s)", artist.getId(), artist.getName());
				pcs.firePropertyChange(Events.USER_SEARCH_ID_SUCCESS, null, true);
				return;
			}
			// Try to get artist
			artist = this.sp.getArtist(spId);
			if (artist == null) {
				logger.severe("Couldn't get artist %s", spId);
				return;
			}
			model.addArtist(artist);
			pcs.firePropertyChange(Events.NEW_ARTIST, null, artist);
			pcs.firePropertyChange(Events.USER_SEARCH_ID_SUCCESS, null, true);
			return;
		}
	}

	/* PCS Boilerplate */
	protected PropertyChangeSupport pcs = new PropertyChangeSupport(this);

	public void addPropertyChangeListener(PropertyChangeListener pcl) {
		pcs.addPropertyChangeListener(pcl);
	}

	public void removePropertyChangeListener(PropertyChangeListener pcl) {
		pcs.removePropertyChangeListener(pcl);
	}

}
