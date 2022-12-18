package com.mdelattre.music_network.events;

import java.nio.file.Path;

public class SaveDbEvt {

	private Path path;

	public SaveDbEvt(Path path) {
		this.path = path;
	}

	public Path getPath() {
		return path;
	}

}
