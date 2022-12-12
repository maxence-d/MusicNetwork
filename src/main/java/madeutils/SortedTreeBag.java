package madeutils;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

public class SortedTreeBag<K extends Comparable<K>, V extends Comparable<V>> {

	private Map<K, TreeSet<V>> bag;

	public SortedTreeBag() {
		bag = new TreeMap<K, TreeSet<V>>();
	}

	public SortedTreeBag(Comparator<? super K> comparator) {
		bag = new TreeMap<K, TreeSet<V>>(comparator);
	}

	public boolean add(K key, V value) {
		if (bag.get(key) == null) {
			bag.put(key, new TreeSet<V>());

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

	public TreeSet<V> get(K key) {
		return bag.get(key);
	}

	public Map<K, TreeSet<V>> getBag() {
		return bag;
	}
}
