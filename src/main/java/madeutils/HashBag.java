package madeutils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class HashBag<K, V> implements Serializable {
	/**
	 * A HashBag associates key with list of values.
	 * 
	 */

	// static MadeLogger logger = MadeUtils.getLogger();
	private Map<K, List<V>> bag = Collections.synchronizedMap(new HashMap<K, List<V>>());

	public void create(K key) {
		if (bag.get(key) == null) {
			bag.put(key, new ArrayList<V>());
		}
	}

	public boolean add(K key, V value) {
		if (bag.get(key) == null) {
			bag.put(key, new ArrayList<V>());
		}

		return bag.get(key).add(value);
	}

	public boolean remove(K key, V value) {
		if (bag.get(key) != null) {
			if (bag.get(key).contains(value)) {
				bag.get(key).remove(value);
				return true;
			} else {
				// logger.warning("key %s doesn't contain value %s", key.toString(),
				// value.toString());
			}
		} else {
			// logger.warning("bag doesn't contain key %s", key.toString());
		}
		return false;
	}

	public boolean remove(K key) {
		return bag.remove(key) == null;
	}

	public void addAll(K key, Collection<V> values) {
		for (V value : values) {
			add(key, value);
		}
	}

	public boolean containsKey(K key) {
		return bag.containsKey(key);
	}

	public List<V> get(K key) {
		return bag.get(key);
	}

	public Set<Entry<K, List<V>>> entrySet() {
		return bag.entrySet();
	}

	public int size() {
		return bag.size();
	}

	public Map<K, List<V>> getBag() {
		return bag;
	}
}
