package com.mdelattre.music_network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.j256.ormlite.dao.Dao;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.model.Model;

import madeutils.MadeLogger;
import madeutils.MadeUtils;

/**
 * Unit test for simple App.
 */
public class ModelTest {
	static MadeLogger logger = MadeUtils.getLogger();

	@Test
	public void test_Model() {
		try {

			// Test create empty table
			Model m = new Model("test_mn", true);

			for (Dao<?, ?> dao : m.getDaos()) {
				assertEquals(dao.countOf(), 0);
			}

			// Test no reset table
			m.addArtist(new Artist("test_id", "test_name"));

			m = new Model("test_mn", false);
			assertEquals(m.getArtist("test_id"), new Artist("test_id", "test_name"));

			// Test reset table
			m = new Model("test_mn", true);
			for (Dao<?, ?> dao : m.getDaos()) {
				assertEquals(dao.countOf(), 0);
			}

		} catch (Exception e) {
			logger.exception(e);
			assert (false);
		}
	}

}
