package net.minecraft.client.renderer.gl;

/** Eaglercraft: stands in for lwjgl's BufferUtils, using ordinary java.nio buffers. */
public class BufferUtils
{
    public static java.nio.FloatBuffer createFloatBuffer(int size)
    {
        return java.nio.FloatBuffer.allocate(size);
    }

    public static java.nio.IntBuffer createIntBuffer(int size)
    {
        return java.nio.IntBuffer.allocate(size);
    }

    public static java.nio.ByteBuffer createByteBuffer(int size)
    {
        return java.nio.ByteBuffer.allocateDirect(size);
    }
}
