package com.mdelattre.music_network.events;

import java.nio.file.Path;

public class ReloadCssEvt {

	private Path path;

	public ReloadCssEvt(Path path) {
		this.path = path;
	}

	public Path getPath() {
		return path;
	}

}
