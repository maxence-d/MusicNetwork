package com.mdelattre.music_network.events;

import java.nio.file.Path;

public class EvtSaveDb {

	private Path path;

	public EvtSaveDb(Path path) {
		this.path = path;
	}

	public Path getPath() {
		return path;
	}

}
