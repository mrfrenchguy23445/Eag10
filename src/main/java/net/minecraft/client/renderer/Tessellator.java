package net.minecraft.client.renderer;

import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;
import net.lax1dude.eaglercraft.v1_8.opengl.WorldVertexBufferUploader;

public class Tessellator
{
    private final VertexBuffer worldRenderer;
    private final WorldVertexBufferUploader vboUploader = new WorldVertexBufferUploader();

    /** Eaglercraft renderer used by the glue code (HUD, notifications, touch GUI, ...). */
    private final WorldRenderer eaglerRenderer = new WorldRenderer(2097152);

    /** The static instance of the Tessellator. */
    private static final Tessellator INSTANCE = new Tessellator(2097152);

    public static Tessellator getInstance()
    {
        return INSTANCE;
    }

    public Tessellator(int bufferSize)
    {
        this.worldRenderer = new VertexBuffer(bufferSize);
    }

    /**
     * Draws the data set up in this tessellator and resets the state to prepare for new drawing.
     */
    public void draw()
    {
        this.worldRenderer.finishDrawing();
        this.vboUploader.draw(this.worldRenderer);
        net.lax1dude.eaglercraft.v1_8.opengl.WorldVertexBufferUploader.func_181679_a(this.eaglerRenderer);
    }

    public VertexBuffer getBuffer()
    {
        return this.worldRenderer;
    }

    /** 1.8 Eaglercraft rendering path. */
    public WorldRenderer getWorldRenderer()
    {
        return this.eaglerRenderer;
    }

    /** Eaglercraft: upload the pending vertices into a compiled display list. */
    public void uploadDisplayList(int displayList)
    {
        WorldVertexBufferUploader.uploadDisplayList(displayList, this.eaglerRenderer);
    }
}
