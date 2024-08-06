package com.mdelattre.music_network.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import org.junit.jupiter.api.Test;

import com.mdelattre.music_network.controller.Sanitizers;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

public class PcsTest {
	static MadeLogger logger = MadeUtils.getLogger();

	private class Listener implements PropertyChangeListener {
		public int calls;
		@Override
		public void propertyChange(PropertyChangeEvent evt) {
			calls++;
		}
	}

	@Test
	public void test_CanAddAndCallListener() {
		Pcs pcs = new Pcs();
		Listener listener = new Listener();
		pcs.addPropertyChangeListener(listener);
		
		pcs.pcs().firePropertyChange("test_event", null, true);
		
		assertEquals(listener.calls, 1);
	}
	
	@Test
	public void test_CanRemoverListener() {
		Pcs pcs = new Pcs();
		Listener listener = new Listener();
		pcs.addPropertyChangeListener(listener);
		
		pcs.pcs().firePropertyChange("test_event", null, true);
		
		assertEquals(listener.calls, 1);

		pcs.removePropertyChangeListener(listener);
		
		pcs.pcs().firePropertyChange("test_event", null, true);
		assertEquals(listener.calls, 1);
	}


}
