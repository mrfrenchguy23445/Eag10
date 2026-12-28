package net.minecraft.client.audio;

import net.minecraft.util.ITickable;

/**
 * Music disabled for this build (assets removed to keep offline download small).
 */
public class MusicTicker implements ITickable {
	public MusicTicker(net.minecraft.client.Minecraft mcIn) {
	}

	@Override
	public void update() {
	}

	public void playMusic(Object requestedMusicType) {
	}

	public void stopMusic() {
	}
}