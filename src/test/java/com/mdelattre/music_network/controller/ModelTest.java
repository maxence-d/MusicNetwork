package com.mdelattre.music_network.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;
import static com.mdelattre.music_network.controller.Utils.*;
import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class ModelTest implements PropertyChangeListener {

	static MadeLogger logger = MadeUtils.getLogger();
	private static Model model;
	private PropertyChangeEvent evt = null;

	@BeforeAll
	public static void onlyOnce() throws Exception {
		model = new Model("jdbc:sqlite:tmp.db", true);
		assertEquals(8, model.getDaos().size());
	}

	@BeforeEach
	public void each() throws SQLException {
		Pcs.pcs().addPropertyChangeListener(this);
		model.clear();
	}

	@Test
	public void test_Model() throws Exception {
		var clazz = Artist.class;
		// Checking if an object is not in the model
		Artist artist = artist(1);
		assertEquals(false, model.has(clazz, artist.getId()));
		assertEquals(null, model.get(clazz, artist.getId()));
		assertEquals(false, model.has(clazz, artist));
		assertEquals(null, model.get(clazz, artist));

		// Adding an object is not in the model -> fir event
		assertEquals(artist(1), model.getOrMake(clazz, artist(1)));
		assertEquals(Event.ModelAdded, this.evt.getPropertyName());
		
		assertEquals(true, model.has(clazz, artist.getId()));
		assertEquals(artist(1), model.get(clazz, artist.getId()));
		assertEquals(true, model.has(clazz, artist));
		assertEquals(artist(1), model.get(clazz, artist));

		// Adding a duplicate is OK
		this.evt = null;
		assertEquals(artist(1), model.getOrMake(clazz, artist(1)));
		assertEquals(null, this.evt);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		this.evt = evt;
	}
}
