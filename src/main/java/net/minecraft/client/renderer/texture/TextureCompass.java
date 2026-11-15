package net.minecraft.client.renderer.texture;

import net.lax1dude.eaglercraft.v1_8.minecraft.EaglerTextureAtlasSprite;

/**
 * Animated compass-atlas sprite. Eaglercraft drives the animation itself, so
 * this only exists to keep the sprite type hierarchy of the 1.8 client intact.
 */
public class TextureCompass extends TextureAtlasSprite {

	public TextureCompass(String spriteName) {
		super(spriteName);
	}

}
