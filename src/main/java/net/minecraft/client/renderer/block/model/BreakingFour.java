package net.minecraft.client.renderer.block.model;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * 1.8 OptiFine class: a BakedQuad whose texture was substituted, used when a block
 * model quad has to be drawn with a different sprite than the one it was baked with.
 */
public class BreakingFour extends BakedQuad
{
    private final BakedQuad quad;

    public BreakingFour(BakedQuad quadIn, TextureAtlasSprite textureIn)
    {
        super(quadIn.getVertexData(), quadIn.getVertexDataWithNormals(), quadIn.getTintIndex(), quadIn.getFace(), textureIn);
        this.quad = quadIn;
    }

    public BakedQuad getQuad()
    {
        return this.quad;
    }
}
