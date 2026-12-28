package net.minecraft.client.renderer;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import net.lax1dude.eaglercraft.v1_8.opengl.GlStateManager;

/**
 * Eaglercraft: browser-safe stand-in for the vanilla LWJGL-based OpenGlHelper.
 * Shader/FBO/VBO entry points are kept so the 1.10 renderer still compiles, but they
 * are disabled in favour of Eaglercraft's fixed-function pipeline.
 */
public class OpenGlHelper
{
    public static boolean nvidia;
    public static boolean ati;
    public static int GL_FRAMEBUFFER = 36160;
    public static int GL_RENDERBUFFER = 36161;
    public static int GL_COLOR_ATTACHMENT0 = 36064;
    public static int GL_DEPTH_ATTACHMENT = 36096;
    public static int GL_FRAMEBUFFER_COMPLETE = 36053;
    public static int GL_FB_INCOMPLETE_ATTACHMENT = 36054;
    public static int GL_FB_INCOMPLETE_MISS_ATTACH = 36055;
    public static int GL_FB_INCOMPLETE_DRAW_BUFFER = 36059;
    public static int GL_FB_INCOMPLETE_READ_BUFFER = 36060;
    public static boolean framebufferSupported;
    public static int GL_LINK_STATUS = 35714;
    public static int GL_COMPILE_STATUS = 35713;
    public static int GL_VERTEX_SHADER = 35633;
    public static int GL_FRAGMENT_SHADER = 35632;
    public static int defaultTexUnit = 33984;
    public static int lightmapTexUnit = 33985;
    public static int GL_TEXTURE2 = 33986;
    public static int GL_COMBINE = 34160;
    public static int GL_INTERPOLATE = 34165;
    public static int GL_PRIMARY_COLOR = 34167;
    public static int GL_CONSTANT = 34166;
    public static int GL_PREVIOUS = 34168;
    public static int GL_COMBINE_RGB = 34161;
    public static int GL_SOURCE0_RGB = 34176;
    public static int GL_SOURCE1_RGB = 34177;
    public static int GL_SOURCE2_RGB = 34178;
    public static int GL_OPERAND0_RGB = 34192;
    public static int GL_OPERAND1_RGB = 34193;
    public static int GL_OPERAND2_RGB = 34194;
    public static int GL_COMBINE_ALPHA = 34162;
    public static int GL_SOURCE0_ALPHA = 34184;
    public static int GL_SOURCE1_ALPHA = 34185;
    public static int GL_SOURCE2_ALPHA = 34186;
    public static int GL_OPERAND0_ALPHA = 34200;
    public static int GL_OPERAND1_ALPHA = 34201;
    public static int GL_OPERAND2_ALPHA = 34202;
    public static boolean extBlendFuncSeparate;
    public static boolean openGL21;
    public static boolean shadersSupported;
    public static boolean vboSupported;
    public static boolean vboSupportedAti;
    public static int GL_ARRAY_BUFFER = 34962;
    public static int GL_STATIC_DRAW = 35044;

    public static void initializeTextures()
    {
    }

    public static boolean areShadersSupported()
    {
        return false;
    }

    public static String getLogText()
    {
        return "EaglercraftX";
    }

    public static int glGetProgrami(int program, int pname)
    {
        return 0;
    }

    public static void glAttachShader(int program, int shaderIn)
    {
    }

    public static void glDeleteShader(int shaderIn)
    {
    }

    public static int glCreateShader(int type)
    {
        return 0;
    }

    public static void glShaderSource(int shaderIn, ByteBuffer string)
    {
    }

    public static void glCompileShader(int shaderIn)
    {
    }

    public static int glGetShaderi(int shaderIn, int pname)
    {
        return 0;
    }

    public static String glGetShaderInfoLog(int shaderIn, int maxLength)
    {
        return "";
    }

    public static String glGetProgramInfoLog(int program, int maxLength)
    {
        return "";
    }

    public static void glUseProgram(int program)
    {
    }

    public static int glCreateProgram()
    {
        return 0;
    }

    public static void glDeleteProgram(int program)
    {
    }

    public static void glLinkProgram(int program)
    {
    }

    public static int glGetUniformLocation(int programObj, CharSequence name)
    {
        return 0;
    }

    public static void glUniform1(int location, IntBuffer values)
    {
    }

    public static void glUniform1i(int location, int v0)
    {
    }

    public static void glUniform1(int location, FloatBuffer values)
    {
    }

    public static void glUniform2(int location, IntBuffer values)
    {
    }

    public static void glUniform2(int location, FloatBuffer values)
    {
    }

    public static void glUniform3(int location, IntBuffer values)
    {
    }

    public static void glUniform3(int location, FloatBuffer values)
    {
    }

    public static void glUniform4(int location, IntBuffer values)
    {
    }

    public static void glUniform4(int location, FloatBuffer values)
    {
    }

    public static void glUniformMatrix2(int location, boolean transpose, FloatBuffer matrices)
    {
    }

    public static void glUniformMatrix3(int location, boolean transpose, FloatBuffer matrices)
    {
    }

    public static void glUniformMatrix4(int location, boolean transpose, FloatBuffer matrices)
    {
    }

    public static int glGetAttribLocation(int program, CharSequence name)
    {
        return 0;
    }

    public static int glGenBuffers()
    {
        return 0;
    }

    public static void glBindBuffer(int target, int buffer)
    {
    }

    public static void glBufferData(int target, ByteBuffer data, int usage)
    {
    }

    public static void glDeleteBuffers(int buffer)
    {
    }

    public static boolean useVbo()
    {
        return false;
    }

    public static void glBindFramebuffer(int target, int framebufferIn)
    {
    }

    public static void glBindRenderbuffer(int target, int renderbuffer)
    {
    }

    public static void glDeleteRenderbuffers(int renderbuffer)
    {
    }

    public static void glDeleteFramebuffers(int framebufferIn)
    {
    }

    public static int glGenFramebuffers()
    {
        return 0;
    }

    public static int glGenRenderbuffers()
    {
        return 0;
    }

    public static void glRenderbufferStorage(int target, int internalFormat, int width, int height)
    {
    }

    public static void glFramebufferRenderbuffer(int target, int attachment, int renderBufferTarget, int renderBuffer)
    {
    }

    public static int glCheckFramebufferStatus(int target)
    {
        return GL_FRAMEBUFFER_COMPLETE;
    }

    public static void glFramebufferTexture2D(int target, int attachment, int textarget, int texture, int level)
    {
    }

    public static void setActiveTexture(int texture)
    {
        GlStateManager.setActiveTexture(texture);
    }

    public static void setClientActiveTexture(int texture)
    {
    }

    public static void setLightmapTextureCoords(int target, float u, float v)
    {
        GlStateManager.setActiveTexture(lightmapTexUnit);
        GlStateManager.texCoords2D(u, v);
        GlStateManager.setActiveTexture(defaultTexUnit);
    }

    public static void glBlendFunc(int sFactorRGB, int dFactorRGB, int sfactorAlpha, int dfactorAlpha)
    {
        GlStateManager.blendFunc(sFactorRGB, dFactorRGB);
    }

    public static boolean isFramebufferEnabled()
    {
        return false;
    }

    public static String getCpu()
    {
        return "EaglercraftX";
    }

    public static void renderDirections(int p_188785_0_)
    {
    }

    public static void openFile(File fileIn)
    {
    }
}
