package net.minecraft.client.renderer;

import java.nio.ByteBuffer;

import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.opengl.EaglercraftGPU;

/**
 * Eaglercraft: bridges the 1.10 vertex layout used by {@link VertexBuffer} into the
 * interleaved layout expected by the browser renderer.
 *
 * The vanilla renderer builds vertices with a java.nio.ByteBuffer into an arbitrary
 * element order, while eagler's FixedFunctionPipeline expects one of its fixed
 * {@link net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat} layouts. Every vanilla
 * draw call (GUI, panorama, font, chunks, ...) is repacked into a scratch buffer here
 * before being handed to {@link EaglercraftGPU#renderBuffer}.
 */
public final class EaglerVertexBufferBridge
{
    /** Scratch buffer reused between draws to avoid per-frame allocations. */
    private static net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer bridgeBuffer;

    private EaglerVertexBufferBridge()
    {
    }

    public static void draw(VertexBuffer vertexBufferIn)
    {
        if (vertexBufferIn == null)
        {
            return;
        }

        if (vertexBufferIn.isDrawing())
        {
            vertexBufferIn.finishDrawing();
        }

        int count = vertexBufferIn.getVertexCount();

        if (count > 0)
        {
            VertexFormat format = vertexBufferIn.getVertexFormat();
            net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat eaglerFormat = toEaglerFormat(format);

            int srcStride = format.getNextOffset();
            int dstStride = eaglerFormat.attribStride;

            int srcPosition = -1;
            int srcColor = -1;
            int srcTexture = -1;
            int srcNormal = -1;
            int srcLightmap = -1;

            for (int i = 0; i < format.getElementCount(); ++i)
            {
                VertexFormatElement element = format.getElement(i);
                int offset = format.getOffset(i);

                switch (element.getUsage())
                {
                    case POSITION:
                        srcPosition = offset;
                        break;

                    case COLOR:
                        srcColor = offset;
                        break;

                    case NORMAL:
                        srcNormal = offset;
                        break;

                    case UV:
                        if (element.getIndex() == 0)
                        {
                            srcTexture = offset;
                        }
                        else if (element.getIndex() == 1)
                        {
                            srcLightmap = offset;
                        }

                        break;

                    default:
                        break;
                }
            }

            int needed = count * dstStride;

            if (bridgeBuffer == null || bridgeBuffer.capacity() < needed)
            {
                if (bridgeBuffer != null)
                {
                    EagRuntime.freeByteBuffer(bridgeBuffer);
                }

                bridgeBuffer = EagRuntime.allocateByteBuffer(Math.max(needed, 16384));
            }

            bridgeBuffer.clear();
            ByteBuffer src = vertexBufferIn.getByteBuffer();

            for (int v = 0; v < count; ++v)
            {
                int s = v * srcStride;
                int d = v * dstStride;

                if (eaglerFormat.attribPositionEnabled && srcPosition >= 0)
                {
                    bridgeBuffer.putInt(d + eaglerFormat.attribPositionOffset, src.getInt(s + srcPosition));
                    bridgeBuffer.putInt(d + eaglerFormat.attribPositionOffset + 4, src.getInt(s + srcPosition + 4));
                    bridgeBuffer.putInt(d + eaglerFormat.attribPositionOffset + 8, src.getInt(s + srcPosition + 8));
                }

                if (eaglerFormat.attribColorEnabled && srcColor >= 0)
                {
                    bridgeBuffer.putInt(d + eaglerFormat.attribColorOffset, src.getInt(s + srcColor));
                }

                if (eaglerFormat.attribTextureEnabled && srcTexture >= 0)
                {
                    bridgeBuffer.putInt(d + eaglerFormat.attribTextureOffset, src.getInt(s + srcTexture));
                    bridgeBuffer.putInt(d + eaglerFormat.attribTextureOffset + 4, src.getInt(s + srcTexture + 4));
                }

                if (eaglerFormat.attribNormalEnabled && srcNormal >= 0)
                {
                    bridgeBuffer.put(d + eaglerFormat.attribNormalOffset, src.get(s + srcNormal));
                    bridgeBuffer.put(d + eaglerFormat.attribNormalOffset + 1, src.get(s + srcNormal + 1));
                    bridgeBuffer.put(d + eaglerFormat.attribNormalOffset + 2, src.get(s + srcNormal + 2));
                    bridgeBuffer.put(d + eaglerFormat.attribNormalOffset + 3, (byte) 0);
                }

                if (eaglerFormat.attribLightmapEnabled && srcLightmap >= 0)
                {
                    bridgeBuffer.putInt(d + eaglerFormat.attribLightmapOffset, src.getInt(s + srcLightmap));
                }
            }

            bridgeBuffer.position(0).limit(needed);
            EaglercraftGPU.renderBuffer(bridgeBuffer, eaglerFormat.eaglercraftAttribBits, vertexBufferIn.getDrawMode(), count);
        }

        vertexBufferIn.reset();
    }

    private static net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat toEaglerFormat(VertexFormat format)
    {
        boolean color = false;
        boolean texture = false;
        boolean normal = false;
        boolean lightmap = false;

        for (int i = 0; i < format.getElementCount(); ++i)
        {
            VertexFormatElement element = format.getElement(i);

            switch (element.getUsage())
            {
                case COLOR:
                    color = true;
                    break;

                case NORMAL:
                    normal = true;
                    break;

                case UV:
                    if (element.getIndex() == 0)
                    {
                        texture = true;
                    }
                    else if (element.getIndex() == 1)
                    {
                        lightmap = true;
                    }

                    break;

                default:
                    break;
            }
        }

        if (!color && !texture && !normal && !lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION;
        }
        else if (color && !texture && !normal && !lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_COLOR;
        }
        else if (!color && texture && !normal && !lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX;
        }
        else if (!color && !texture && normal && !lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_NORMAL;
        }
        else if (color && texture && !normal && !lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_COLOR;
        }
        else if (!color && texture && normal && !lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_NORMAL;
        }
        else if (color && texture && !normal && lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.BLOCK;
        }
        else if (color && texture && normal && !lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_COLOR_NORMAL;
        }
        else if (!color && texture && !normal && lightmap)
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_LMAP_COLOR;
        }
        else if (color && texture && normal && lightmap)
        {
            // Vanilla's ENTITY format carries all four attributes; BLOCK_SHADERS is the
            // eagler layout with the same slots (position, color, texture, normal, lightmap).
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.BLOCK_SHADERS;
        }
        else
        {
            return net.lax1dude.eaglercraft.v1_8.opengl.VertexFormat.POSITION_TEX_COLOR;
        }
    }
}
