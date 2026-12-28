package net.minecraft.client.renderer.gl;

/** Eaglercraft: stands in for lwjgl's glu Project helper. */
public class Project
{
    public static void gluPerspective(float fovy, float aspect, float zNear, float zFar)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.gluPerspective(fovy, aspect, zNear, zFar);
    }
}
