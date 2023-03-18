package com.mdelattre.music_network.controller;

public class Completion {

	final public int total;
	final public int known;
	final public int pc;
	final public boolean completed;

	public Completion(int total, int known) {
		super();
		this.total = total;
		this.known = known;
		this.pc = (total == 0) ? 0 : 100 * known / total;
		this.completed = ((total > 0) && (known == total)) ? true : false;
	}

	public String toString() {
		return String.format("%d%%", this.pc);
	}
}
