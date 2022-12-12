package madeutils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class TreeBag<K extends Comparable<K>, V extends Comparable<V>> {

	private Map<K, ArrayList<V>> bag;

	public TreeBag() {
		bag = new TreeMap<K, ArrayList<V>>();
	}

	public TreeBag(Comparator<? super K> comparator) {
		bag = new TreeMap<K, ArrayList<V>>(comparator);
	}

	public boolean add(K key, V value) {
		if (bag.get(key) == null) {
			bag.put(key, new ArrayList<V>());

		}
		return bag.get(key).add(value);
	}

	public void addAll(Collection<K> keys, V value) {
		for (K key : keys) {
			add(key, value);
		}
	}

	public boolean containsKey(K key) {
		return bag.containsKey(key);
	}

	public List<V> get(K key) {
		return bag.get(key);
	}

	public Map<K, ArrayList<V>> getBag() {
		return bag;
	}
}
