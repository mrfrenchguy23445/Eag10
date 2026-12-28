package net.minecraft.client.renderer.gl;

/** Eaglercraft: stands in for lwjgl's glu utilities. */
public class GLU
{
    public static String gluErrorString(int errorCode)
    {
        return net.lax1dude.eaglercraft.v1_8.opengl.EaglercraftGPU.gluErrorString(errorCode);
    }

    public static void gluPerspective(float fovy, float aspect, float zNear, float zFar)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.gluPerspective(fovy, aspect, zNear, zFar);
    }

    public static void gluUnProject(float winX, float winY, float winZ, java.nio.FloatBuffer modelMatrix,
            java.nio.FloatBuffer projectionMatrix, java.nio.IntBuffer viewport, java.nio.FloatBuffer objectCoords)
    {
        float[] model = new float[16];
        float[] projection = new float[16];
        int[] vp = new int[4];
        float[] out = new float[3];

        int mpos = modelMatrix.position();
        int ppos = projectionMatrix.position();
        int vpos = viewport.position();
        int opos = objectCoords.position();

        if (mpos + 16 > modelMatrix.capacity()) mpos = Math.max(0, modelMatrix.capacity() - 16);
        if (ppos + 16 > projectionMatrix.capacity()) ppos = Math.max(0, projectionMatrix.capacity() - 16);
        if (vpos + 4 > viewport.capacity()) vpos = Math.max(0, viewport.capacity() - 4);
        if (opos + 3 > objectCoords.capacity()) opos = Math.max(0, objectCoords.capacity() - 3);

        for (int i = 0; i < 16; ++i)
        {
            model[i] = modelMatrix.get(mpos + i);
            projection[i] = projectionMatrix.get(ppos + i);
        }

        for (int i = 0; i < 4; ++i)
        {
            vp[i] = viewport.get(vpos + i);
        }

        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.gluUnProject(winX, winY, winZ, model, projection, vp, out);

        for (int i = 0; i < 3; ++i)
        {
            objectCoords.put(opos + i, out[i]);
        }
    }
}
