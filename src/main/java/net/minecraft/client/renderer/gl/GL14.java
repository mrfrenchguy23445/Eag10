package net.minecraft.client.renderer.gl;

import net.lax1dude.eaglercraft.v1_8.opengl.EaglercraftGPU;

/** Eaglercraft: GL14 blend constants used by the 1.10 renderer. */
public class GL14
{
    public static final int GL_FUNC_ADD = 0x8006;
    public static final int GL_FUNC_SUBTRACT = 0x800A;
    public static final int GL_FUNC_REVERSE_SUBTRACT = 0x800B;
    public static final int GL_TEXTURE_LOD_BIAS = 0x8501;
    public static final int GL_FOG_START = 0x8452;

    public static void glBlendEquation(int mode)
    {
        EaglercraftGPU.glBlendEquation(mode);
    }
}
