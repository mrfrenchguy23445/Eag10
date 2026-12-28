package net.minecraft.client.renderer;

import net.lax1dude.eaglercraft.v1_8.opengl.WorldRenderer;

public class Tessellator
{
    private final VertexBuffer worldRenderer;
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
        // The 1.10 code base builds its vertices into the vanilla VertexBuffer, while the
        // Eaglercraft glue code (font renderer, notifications, cloud renderer, ...) builds
        // into the eagler WorldRenderer. Flush whichever buffer actually has vertices.
        if (this.worldRenderer.getVertexCount() > 0 || this.worldRenderer.isDrawing())
        {
            EaglerVertexBufferBridge.draw(this.worldRenderer);
        }

        if (this.eaglerRenderer.getVertexCount() > 0 || this.eaglerRenderer.isDrawing())
        {
            if (this.eaglerRenderer.isDrawing())
            {
                this.eaglerRenderer.finishDrawing();
            }

            if (this.eaglerRenderer.getVertexCount() > 0)
            {
                net.lax1dude.eaglercraft.v1_8.opengl.WorldVertexBufferUploader.func_181679_a(this.eaglerRenderer);
            }
        }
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
        net.lax1dude.eaglercraft.v1_8.opengl.WorldVertexBufferUploader.uploadDisplayList(displayList, this.eaglerRenderer);
    }
}
