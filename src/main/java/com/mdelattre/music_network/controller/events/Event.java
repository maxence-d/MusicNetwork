package com.mdelattre.music_network.controller.events;

public abstract class Event {

	@SuppressWarnings("unchecked")
	public <T extends Event> T as(Class<T> cls) {
		return (T) this;
	}
}
