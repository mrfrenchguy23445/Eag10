package net.minecraft.client.renderer.gl;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.opengl.EaglercraftGPU;
import net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums;

/**
 * Eaglercraft: a small stand-in for lwjgl's GL11. Only the immediate mode and state entry points
 * that the 1.10 renderer still uses are provided, everything is forwarded to eagler's GL
 * implementation instead of a native driver.
 */
public class GL11
{
    // --- enums -----------------------------------------------------------------------------
    public static final int GL_ALPHA_SCALE = RealOpenGLEnums.GL_ALPHA_SCALE;
    public static final int GL_AMBIENT = RealOpenGLEnums.GL_AMBIENT;
    public static final int GL_BACK = RealOpenGLEnums.GL_BACK;
    public static final int GL_DIFFUSE = RealOpenGLEnums.GL_DIFFUSE;
    public static final int GL_EXP = RealOpenGLEnums.GL_EXP;
    public static final int GL_FILL = RealOpenGLEnums.GL_FILL;
    public static final int GL_FOG_COLOR = RealOpenGLEnums.GL_FOG_COLOR;
    public static final int GL_FOG_DENSITY = RealOpenGLEnums.GL_FOG_DENSITY;
    public static final int GL_FOG_END = RealOpenGLEnums.GL_FOG_END;
    public static final int GL_FOG_MODE = RealOpenGLEnums.GL_FOG_MODE;
    public static final int GL_FOG_START = RealOpenGLEnums.GL_FOG_START;
    public static final int GL_FRONT = RealOpenGLEnums.GL_FRONT;
    public static final int GL_LIGHT0 = RealOpenGLEnums.GL_LIGHT0;
    public static final int GL_LIGHT_MODEL_AMBIENT = RealOpenGLEnums.GL_LIGHT_MODEL_AMBIENT;
    public static final int GL_LINEAR = RealOpenGLEnums.GL_LINEAR;
    public static final int GL_MODULATE = RealOpenGLEnums.GL_MODULATE;
    public static final int GL_NEAREST_MIPMAP_LINEAR = RealOpenGLEnums.GL_NEAREST_MIPMAP_LINEAR;
    public static final int GL_POSITION = RealOpenGLEnums.GL_POSITION;
    public static final int GL_REPEAT = RealOpenGLEnums.GL_REPEAT;
    public static final int GL_SPECULAR = RealOpenGLEnums.GL_SPECULAR;
    public static final int GL_SRC_ALPHA = RealOpenGLEnums.GL_SRC_ALPHA;
    public static final int GL_SRC_COLOR = RealOpenGLEnums.GL_SRC_COLOR;
    public static final int GL_TEXTURE = RealOpenGLEnums.GL_TEXTURE;
    public static final int GL_TEXTURE_2D = RealOpenGLEnums.GL_TEXTURE_2D;
    public static final int GL_TEXTURE_ENV = RealOpenGLEnums.GL_TEXTURE_ENV;
    public static final int GL_TEXTURE_ENV_COLOR = RealOpenGLEnums.GL_TEXTURE_ENV_COLOR;
    public static final int GL_TEXTURE_ENV_MODE = RealOpenGLEnums.GL_TEXTURE_ENV_MODE;
    public static final int GL_TEXTURE_GEN_MODE = RealOpenGLEnums.GL_TEXTURE_GEN_MODE;
    public static final int GL_TEXTURE_MAG_FILTER = RealOpenGLEnums.GL_TEXTURE_MAG_FILTER;
    public static final int GL_TEXTURE_MIN_FILTER = RealOpenGLEnums.GL_TEXTURE_MIN_FILTER;
    public static final int GL_TEXTURE_WRAP_S = RealOpenGLEnums.GL_TEXTURE_WRAP_S;
    public static final int GL_TEXTURE_WRAP_T = RealOpenGLEnums.GL_TEXTURE_WRAP_T;

    // --- immediate mode ---------------------------------------------------------------------
    private static final int IMMEDIATE_STRIDE = 20;
    private static net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer immediateBuffer;
    private static int immediateMode;
    private static int immediateCount;
    private static float immediateU;
    private static float immediateV;

    public static void glBegin(int mode)
    {
        immediateMode = mode;
        immediateCount = 0;

        if (immediateBuffer == null || immediateBuffer.capacity() < 64 * IMMEDIATE_STRIDE)
        {
            immediateBuffer = EagRuntime.allocateByteBuffer(4096);
        }

        immediateBuffer.clear();
    }

    public static void glTexCoord2f(float u, float v)
    {
        immediateU = u;
        immediateV = v;
    }

    public static void glNormal3f(float x, float y, float z)
    {
    }

    public static void glVertex3f(float x, float y, float z)
    {
        int needed = (immediateCount + 1) * IMMEDIATE_STRIDE;

        if (immediateBuffer.capacity() < needed)
        {
            net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer buf =
                    EagRuntime.allocateByteBuffer(Math.max(needed, immediateBuffer.capacity() * 2));
            int used = immediateCount * IMMEDIATE_STRIDE;
            immediateBuffer.position(0).limit(used);
            buf.put(immediateBuffer);
            immediateBuffer = buf;
        }

        immediateBuffer.putFloat(x);
        immediateBuffer.putFloat(y);
        immediateBuffer.putFloat(z);
        immediateBuffer.putFloat(immediateU);
        immediateBuffer.putFloat(immediateV);
        ++immediateCount;
    }

    public static void glVertex2f(float x, float y)
    {
        glVertex3f(x, y, 0.0F);
    }

    public static void glEnd()
    {
        if (immediateCount > 0 && immediateBuffer != null)
        {
            immediateBuffer.flip();
            EaglercraftGPU.renderBuffer(immediateBuffer, EaglercraftGPU.ATTRIB_TEXTURE, immediateMode, immediateCount);
            immediateBuffer.clear();
        }

        immediateCount = 0;
    }

    public static void glEnableClientState(int cap)
    {
    }

    public static void glDisableClientState(int cap)
    {
    }

    public static void glVertexPointer(int size, int type, int stride, long pointerBufferOffset)
    {
    }

    public static void glVertexPointer(int size, int type, int stride, java.nio.ByteBuffer pointer)
    {
    }

    public static void glVertexPointer(int size, int stride, java.nio.FloatBuffer pointer)
    {
    }

    public static void glTexCoordPointer(int size, int type, int stride, long pointerBufferOffset)
    {
    }

    public static void glTexCoordPointer(int size, int type, int stride, java.nio.ByteBuffer pointer)
    {
    }

    public static void glTexCoordPointer(int size, int stride, java.nio.FloatBuffer pointer)
    {
    }

    public static void glNormalPointer(int type, int stride, long pointerBufferOffset)
    {
    }

    public static void glNormalPointer(int type, int stride, java.nio.ByteBuffer pointer)
    {
    }

    public static void glNormalPointer(int stride, java.nio.ByteBuffer pointer)
    {
    }

    public static void glColorPointer(int size, int type, int stride, long pointerBufferOffset)
    {
    }

    public static void glColorPointer(int size, int type, int stride, java.nio.ByteBuffer pointer)
    {
    }

    public static void glColorPointer(int size, boolean normalized, int stride, java.nio.ByteBuffer pointer)
    {
    }

    public static void glDrawArrays(int mode, int first, int count)
    {
    }

    // --- lists ------------------------------------------------------------------------------
    public static void glNewList(int list, int mode)
    {
        EaglercraftGPU.glNewList(list, mode);
    }

    public static void glEndList()
    {
        EaglercraftGPU.glEndList();
    }

    public static int glGenLists(int range)
    {
        return EaglercraftGPU.glGenLists(range);
    }

    public static void glDeleteLists(int list, int range)
    {
        EaglercraftGPU.glDeleteLists(list, range);
    }

    public static void glCallList(int list)
    {
        EaglercraftGPU.glCallList(list);
    }

    // --- textures ---------------------------------------------------------------------------
    public static int glGenTextures()
    {
        return net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.generateTexture();
    }

    public static void glDeleteTextures(int texture)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.deleteTexture(texture);
    }

    public static void glBindTexture(int target, int texture)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.bindTexture(texture);
    }

    public static void glTexParameteri(int target, int param, int value)
    {
        EaglercraftGPU.glTexParameteri(target, param, value);
    }

    public static void glTexParameterf(int target, int param, float value)
    {
        // GL_TEXTURE_LOD_BIAS is a desktop-only texture parameter; WebGL rejects it
        // with GL_INVALID_ENUM. Vanilla only sets it to 0, so ignoring it is safe.
        if (param == GL14.GL_TEXTURE_LOD_BIAS)
        {
            return;
        }

        EaglercraftGPU.glTexParameterf(target, param, value);
    }

    private static net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer toEaglerBuffer(java.nio.ByteBuffer pixels)
    {
        if (pixels == null)
        {
            return null;
        }

        int len = pixels.remaining();
        net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer buf = EagRuntime.allocateByteBuffer(len);
        byte[] tmp = new byte[len];
        int pos = pixels.position();
        pixels.get(tmp);
        pixels.position(pos);
        buf.put(tmp);
        buf.flip();
        return buf;
    }

    public static void glTexImage2D(int target, int level, int internalFormat, int width, int height, int border, int format, int type, java.nio.ByteBuffer pixels)
    {
        net.lax1dude.eaglercraft.v1_8.internal.buffer.ByteBuffer buf = toEaglerBuffer(pixels);
        try
        {
            EaglercraftGPU.glTexImage2D(target, level, internalFormat, width, height, border, format, type, buf);
        }
        finally
        {
            if (buf != null)
            {
                EagRuntime.freeByteBuffer(buf);
            }
        }
    }

    public static void glTexImage2D(int target, int level, int internalFormat, int width, int height, int border, int format, int type, java.nio.IntBuffer pixels)
    {
        net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer buf = toEaglerIntBuffer(pixels);
        try
        {
            EaglercraftGPU.glTexImage2D(target, level, internalFormat, width, height, border, format, type, buf);
        }
        finally
        {
            if (buf != null)
            {
                EagRuntime.freeIntBuffer(buf);
            }
        }
    }

    private static net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer toEaglerIntBuffer(java.nio.IntBuffer pixels)
    {
        if (pixels == null)
        {
            return null;
        }

        int[] arr = toIntArray(pixels);
        net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer buf = EagRuntime.allocateIntBuffer(arr.length);
        buf.put(arr);
        buf.flip();
        return buf;
    }

    private static int[] toIntArray(java.nio.IntBuffer pixels)
    {
        if (pixels == null)
        {
            return null;
        }

        int[] arr = new int[pixels.remaining()];
        int pos = pixels.position();
        pixels.get(arr);
        pixels.position(pos);
        return arr;
    }

    public static void glTexSubImage2D(int target, int level, int xOffset, int yOffset, int width, int height, int format, int type, java.nio.ByteBuffer pixels)
    {
        // Eaglercraft: byte-typed sub image uploads go through TextureUtil instead
    }

    public static void glTexSubImage2D(int target, int level, int xOffset, int yOffset, int width, int height, int format, int type, java.nio.IntBuffer pixels)
    {
        net.lax1dude.eaglercraft.v1_8.internal.buffer.IntBuffer buf = toEaglerIntBuffer(pixels);
        try
        {
            EaglercraftGPU.glTexSubImage2D(target, level, xOffset, yOffset, width, height, format, type, buf);
        }
        finally
        {
            if (buf != null)
            {
                EagRuntime.freeIntBuffer(buf);
            }
        }
    }

    public static void glCopyTexSubImage2D(int target, int level, int xOffset, int yOffset, int x, int y, int width, int height)
    {
        EaglercraftGPU.glCopyTexSubImage2D(target, level, xOffset, yOffset, x, y, width, height);
    }

    public static void glGetTexImage(int target, int level, int format, int type, java.nio.IntBuffer pixels)
    {
    }

    public static int glGetTexLevelParameteri(int target, int level, int pname)
    {
        return 0;
    }

    public static void glPixelStorei(int pname, int param)
    {
    }

    public static void glTexEnv(int target, int pname, java.nio.FloatBuffer params)
    {
    }

    public static void glTexEnvf(int target, int pname, float param)
    {
    }

    public static void glTexEnvi(int target, int pname, int param)
    {
    }

    public static void glTexGen(int coord, int pname, java.nio.FloatBuffer params)
    {
    }

    public static void glTexGeni(int coord, int pname, int param)
    {
    }

    public static void glLight(int light, int pname, java.nio.FloatBuffer params)
    {
    }

    public static void glLightModel(int pname, java.nio.FloatBuffer params)
    {
    }

    public static void glColorMaterial(int face, int mode)
    {
    }

    // --- state ------------------------------------------------------------------------------
    public static void glEnable(int cap)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager states = null;

        if (cap == RealOpenGLEnums.GL_BLEND)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableBlend();
        }
        else if (cap == RealOpenGLEnums.GL_ALPHA_TEST)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableAlpha();
        }
        else if (cap == RealOpenGLEnums.GL_CULL_FACE)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableCull();
        }
        else if (cap == RealOpenGLEnums.GL_DEPTH_TEST)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableDepth();
        }
        else if (cap == RealOpenGLEnums.GL_TEXTURE_2D)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableTexture2D();
        }
        else if (cap == RealOpenGLEnums.GL_LIGHTING)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableLighting();
        }
        else if (cap == RealOpenGLEnums.GL_FOG)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableFog();
        }
        else if (cap == RealOpenGLEnums.GL_COLOR_MATERIAL)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableColorMaterial();
        }
        else if (cap == RealOpenGLEnums.GL_POLYGON_OFFSET_FILL)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enablePolygonOffset();
        }
        else if (cap == RealOpenGLEnums.GL_COLOR_LOGIC_OP)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableColorLogic();
        }
        else if (cap == RealOpenGLEnums.GL_RESCALE_NORMAL)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableRescaleNormal();
        }
        else if (cap == RealOpenGLEnums.GL_TEXTURE_GEN_S || cap == RealOpenGLEnums.GL_TEXTURE_GEN_T)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.enableTexGen();
        }
    }

    public static void glDisable(int cap)
    {
        if (cap == RealOpenGLEnums.GL_BLEND)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableBlend();
        }
        else if (cap == RealOpenGLEnums.GL_ALPHA_TEST)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableAlpha();
        }
        else if (cap == RealOpenGLEnums.GL_CULL_FACE)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableCull();
        }
        else if (cap == RealOpenGLEnums.GL_DEPTH_TEST)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableDepth();
        }
        else if (cap == RealOpenGLEnums.GL_TEXTURE_2D)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableTexture2D();
        }
        else if (cap == RealOpenGLEnums.GL_LIGHTING)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableLighting();
        }
        else if (cap == RealOpenGLEnums.GL_FOG)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableFog();
        }
        else if (cap == RealOpenGLEnums.GL_COLOR_MATERIAL)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableColorMaterial();
        }
        else if (cap == RealOpenGLEnums.GL_POLYGON_OFFSET_FILL)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disablePolygonOffset();
        }
        else if (cap == RealOpenGLEnums.GL_COLOR_LOGIC_OP)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableColorLogic();
        }
        else if (cap == RealOpenGLEnums.GL_RESCALE_NORMAL)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableRescaleNormal();
        }
        else if (cap == RealOpenGLEnums.GL_TEXTURE_GEN_S || cap == RealOpenGLEnums.GL_TEXTURE_GEN_T)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.disableTexGen();
        }
    }

    public static void glAlphaFunc(int func, float ref)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.alphaFunc(func, ref);
    }

    public static void glBlendFunc(int srcFactor, int dstFactor)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.blendFunc(srcFactor, dstFactor);
    }

    public static void glColorMask(boolean red, boolean green, boolean blue, boolean alpha)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.colorMask(red, green, blue, alpha);
    }

    public static void glColorLogicOp(int opcode)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.colorLogicOp(opcode);
    }

    public static void glCullFace(int mode)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.cullFace(mode);
    }

    public static void glDepthFunc(int func)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.depthFunc(func);
    }

    public static void glDepthMask(boolean flag)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.depthMask(flag);
    }

    public static void glClear(int mask)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.clear(mask);
    }

    public static void glClearColor(float red, float green, float blue, float alpha)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.clearColor(red, green, blue, alpha);
    }

    public static void glClearDepth(float depth)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.clearDepth(depth);
    }

    public static void glClearDepth(double depth)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.clearDepth((float)depth);
    }

    public static void glColor4f(float red, float green, float blue, float alpha)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.color(red, green, blue, alpha);
    }

    public static void glFog(int pname, java.nio.FloatBuffer param)
    {
        // Eaglercraft: the fog colour is a shader uniform set by the render pipeline
    }

    public static void glFogf(int pname, float param)
    {
        if (pname == RealOpenGLEnums.GL_FOG_DENSITY)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.setFogDensity(param);
        }
        else if (pname == RealOpenGLEnums.GL_FOG_START)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.setFogStart(param);
        }
        else if (pname == RealOpenGLEnums.GL_FOG_END)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.setFogEnd(param);
        }
    }

    public static void glFogi(int pname, int param)
    {
        if (pname == RealOpenGLEnums.GL_FOG_MODE)
        {
            net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.setFog(param);
        }
    }

    public static void glLineWidth(float width)
    {
        EaglercraftGPU.glLineWidth(width);
    }

    public static void glLogicOp(int opcode)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.colorLogicOp(opcode);
    }

    public static void glPolygonMode(int face, int mode)
    {
    }

    public static void glPolygonOffset(float factor, float units)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.doPolygonOffset(factor, units);
    }

    public static void glShadeModel(int mode)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.shadeModel(mode);
    }

    public static void glViewport(int x, int y, int width, int height)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.viewport(x, y, width, height);
    }

    public static void glPushAttrib()
    {
    }

    public static void glPushAttrib(int mask)
    {
    }

    public static void glPopAttrib()
    {
    }

    // --- matrices ---------------------------------------------------------------------------
    public static void glMatrixMode(int mode)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.matrixMode(mode);
    }

    public static void glLoadIdentity()
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.loadIdentity();
    }

    public static void glPushMatrix()
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.pushMatrix();
    }

    public static void glPopMatrix()
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.popMatrix();
    }

    public static void glMultMatrix(java.nio.FloatBuffer matrix)
    {
        float[] f = new float[16];
        int pos = matrix.position();

        for (int i = 0; i < 16; ++i)
        {
            f[i] = matrix.get(pos + i);
        }

        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.multMatrix(f);
    }

    public static void glOrtho(double left, double right, double bottom, double top, double zNear, double zFar)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.ortho(left, right, bottom, top, zNear, zFar);
    }

    public static void glRotatef(float angle, float x, float y, float z)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.rotate(angle, x, y, z);
    }

    public static void glScalef(float x, float y, float z)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.scale(x, y, z);
    }

    public static void glScaled(double x, double y, double z)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.scale(x, y, z);
    }

    public static void glTranslatef(float x, float y, float z)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.translate(x, y, z);
    }

    public static void glTranslated(double x, double y, double z)
    {
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.translate(x, y, z);
    }

    // --- queries ----------------------------------------------------------------------------
    public static int glGetError()
    {
        return EaglercraftGPU.glGetError();
    }

    public static String glGetString(int param)
    {
        return EaglercraftGPU.glGetString(param);
    }

    public static int glGetInteger(int param)
    {
        return EaglercraftGPU.glGetInteger(param);
    }

    public static void glGetInteger(int param, int[] values)
    {
        EaglercraftGPU.glGetInteger(param, values);
    }

    public static void glGetFloat(int param, java.nio.FloatBuffer values)
    {
        float[] f = new float[values.remaining()];
        net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager.getFloat(param, f);
        values.put(f);
    }

    public static void glReadPixels(int x, int y, int width, int height, int format, int type, java.nio.ByteBuffer pixels)
    {
        EaglercraftGPU.glReadPixels(x, y, width, height, format, type, toEaglerBuffer(pixels));
    }

    public static void glReadPixels(int x, int y, int width, int height, int format, int type, java.nio.IntBuffer pixels)
    {
        // Eaglercraft: integer readback is not used by the browser renderer
    }

    public static void glGetInteger(int param, java.nio.IntBuffer values)
    {
        int[] arr = new int[values.remaining()];
        EaglercraftGPU.glGetInteger(param, arr);
        values.put(arr);
    }
}
