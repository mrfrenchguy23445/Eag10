package net.minecraft.client.renderer.block.model;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

public class BakedQuad
{
    /**
     * Joined 4 vertex records, each stores packed data according to the VertexFormat of the quad. Vanilla minecraft
     * uses DefaultVertexFormats.BLOCK, Forge uses (usually) ITEM, use BakedQuad.getFormat() to get the correct format.
     */
    protected final int[] vertexData;

    /** 1.8 kept a second copy of the vertex data with normals. */
    protected final int[] vertexDataWithNormals;
    protected final int tintIndex;
    protected final EnumFacing face;
    protected final TextureAtlasSprite sprite;
    protected final boolean faceQuad;
    private final float midX;
    private final float midY;
    private final float midZ;

    public BakedQuad(int[] vertexDataIn, int tintIndexIn, EnumFacing faceIn, TextureAtlasSprite spriteIn)
    {
        this(vertexDataIn, (int[])null, tintIndexIn, faceIn, spriteIn);
    }

    /**
     * 1.8 constructor used by the Eaglercraft/OptiFine code.
     */
    public BakedQuad(int[] vertexDataIn, int[] vertexDataWithNormalsIn, int tintIndexIn, EnumFacing faceIn, TextureAtlasSprite spriteIn)
    {
        this.vertexData = vertexDataIn;
        this.vertexDataWithNormals = vertexDataWithNormalsIn;
        this.tintIndex = tintIndexIn;
        this.face = faceIn;
        this.sprite = spriteIn;
        this.faceQuad = faceIn != null;
        this.midX = faceQuad ? this.computeMid(0) : 0.0F;
        this.midY = faceQuad ? this.computeMid(1) : 0.0F;
        this.midZ = faceQuad ? this.computeMid(2) : 0.0F;
    }

    private float computeMid(int axis)
    {
        if (this.vertexData == null || this.vertexData.length < 4 * 7)
        {
            return 0.0F;
        }

        float f = 0.0F;

        for (int i = 0; i < 4; ++i)
        {
            f += Float.intBitsToFloat(this.vertexData[i * 7 + axis]);
        }

        return f / 4.0F;
    }

    public TextureAtlasSprite getSprite()
    {
        return this.sprite;
    }

    public int[] getVertexData()
    {
        return this.vertexData;
    }

    public int[] getVertexDataWithNormals()
    {
        return this.vertexDataWithNormals == null ? this.vertexData : this.vertexDataWithNormals;
    }

    public boolean hasTintIndex()
    {
        return this.tintIndex != -1;
    }

    public int getTintIndex()
    {
        return this.tintIndex;
    }

    public EnumFacing getFace()
    {
        return this.face;
    }

    /* 1.8 helpers used by the Eaglercraft/OptiFine code */

    public boolean isFaceQuad()
    {
        return this.faceQuad;
    }

    public boolean isFullQuad()
    {
        return this.faceQuad;
    }

    public float getMidX()
    {
        return this.midX;
    }

    public float getMidY()
    {
        return this.midY;
    }

    public float getMidZ()
    {
        return this.midZ;
    }
}
