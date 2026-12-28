package net.minecraft.client.renderer;

import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import java.nio.ByteBuffer;
import java.util.List;

public class WorldVertexBufferUploader
{
    /**
     * Eaglercraft: client-array rendering is not available in the browser backend, so the
     * vanilla vertex buffer is repacked and handed to the eagler render pipeline instead.
     */
    public void draw(VertexBuffer vertexBufferIn)
    {
        EaglerVertexBufferBridge.draw(vertexBufferIn);
    }
}
