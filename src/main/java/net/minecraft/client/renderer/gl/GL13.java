package net.minecraft.client.renderer.gl;

import net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums;

/** Eaglercraft: GL13 texture combine constants used by the 1.10 renderer. */
public class GL13
{
    public static final int GL_COMBINE_ALPHA = RealOpenGLEnums.GL_COMBINE_ALPHA;
    public static final int GL_COMBINE_RGB = RealOpenGLEnums.GL_COMBINE_RGB;
    public static final int GL_CONSTANT = RealOpenGLEnums.GL_CONSTANT;
    public static final int GL_OPERAND0_ALPHA = RealOpenGLEnums.GL_OPERAND0_ALPHA;
    public static final int GL_OPERAND0_RGB = RealOpenGLEnums.GL_OPERAND0_RGB;
    public static final int GL_OPERAND1_ALPHA = RealOpenGLEnums.GL_OPERAND1_ALPHA;
    public static final int GL_OPERAND1_RGB = RealOpenGLEnums.GL_OPERAND1_RGB;
    public static final int GL_OPERAND2_ALPHA = RealOpenGLEnums.GL_OPERAND2_ALPHA;
    public static final int GL_OPERAND2_RGB = RealOpenGLEnums.GL_OPERAND2_RGB;
    public static final int GL_PREVIOUS = RealOpenGLEnums.GL_PREVIOUS;
    public static final int GL_RGB_SCALE = RealOpenGLEnums.GL_RGB_SCALE;
    public static final int GL_SOURCE0_ALPHA = RealOpenGLEnums.GL_SOURCE0_ALPHA;
    public static final int GL_SOURCE0_RGB = RealOpenGLEnums.GL_SOURCE0_RGB;
    public static final int GL_SOURCE1_ALPHA = RealOpenGLEnums.GL_SOURCE1_ALPHA;
    public static final int GL_SOURCE1_RGB = RealOpenGLEnums.GL_SOURCE1_RGB;
    public static final int GL_SOURCE2_ALPHA = RealOpenGLEnums.GL_SOURCE2_ALPHA;
    public static final int GL_SOURCE2_RGB = RealOpenGLEnums.GL_SOURCE2_RGB;
    public static final int GL_TEXTURE0 = RealOpenGLEnums.GL_TEXTURE0;
    public static final int GL_TEXTURE1 = RealOpenGLEnums.GL_TEXTURE1;

    public static void glActiveTexture(int texture)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.setActiveTexture(texture);
    }
}
