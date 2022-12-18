package com.mdelattre.music_network.events;

import java.nio.file.Path;

public class EvtReloadCss {

	private Path path;

	public EvtReloadCss(Path path) {
		this.path = path;
	}

	public Path getPath() {
		return path;
	}

}
