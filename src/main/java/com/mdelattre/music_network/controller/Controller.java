package com.mdelattre.music_network.controller;

import static com.mdelattre.music_network.controller.Sanitizers.cleanArtistUserInput;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import com.mdelattre.music_network.controller.events.ArtistInputEvent;
import com.mdelattre.music_network.controller.events.Event;
import com.mdelattre.music_network.model.Model;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.model_objects.specification.Artist;

public class Controller implements PropertyChangeListener {

	static MadeLogger logger = MadeUtils.getLogger();
	private PropertyChangeSupport pcs = Pcs.pcs();
	private SpotifyService sp;
	private Model model;

	public Controller(Model model) {
		this.model = model;
		pcs.addPropertyChangeListener(this);
	}

	public void init() {
		this.sp = new SpotifyService(Security.CLIENT_ID, Security.CLIENT_SECRET, Security.REFRESH_TOKEN,
				Security.ACCESS_TOKEN);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		Event e = (Event) evt.getNewValue();
		if (evt.getNewValue() instanceof ArtistInputEvent) {
			var event = e.as(ArtistInputEvent.class);
			createAndLoadArtist(event.userInput);
		}
	}

	private void createAndLoadArtist(String userInput) {
		String artistId = cleanArtistUserInput(userInput);
		Artist spArtist = sp.getArtist(artistId);
		// model.getArtistDao().createIfNotExists(new
		// com.mdelattre.music_network.model.Artist(artistId, artistId));
	}

}
