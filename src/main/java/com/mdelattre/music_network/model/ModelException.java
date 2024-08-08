package com.mdelattre.music_network.model;

public class ModelException extends Exception {
	public ModelException(String s, Object... args) {
		super(String.format(s, args));
	}

	public ModelException(String s) {
		super(s);
	}
}
