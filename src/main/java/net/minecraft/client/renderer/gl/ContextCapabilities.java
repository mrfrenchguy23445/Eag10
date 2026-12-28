package net.minecraft.client.renderer.gl;

/**
 * Eaglercraft: stands in for lwjgl's ContextCapabilities. The browser exposes a GL2/GLES2 era
 * feature set, so shader and FBO paths are reported as available and the desktop-only
 * extensions as unavailable.
 */
public class ContextCapabilities
{
    public final boolean OpenGL11 = true;
    public final boolean OpenGL12 = true;
    public final boolean OpenGL13 = true;
    public final boolean OpenGL14 = true;
    public final boolean OpenGL15 = false;
    public final boolean OpenGL20 = true;
    public final boolean OpenGL21 = false;
    public final boolean OpenGL30 = false;
    public final boolean OpenGL31 = false;
    public final boolean OpenGL32 = false;
    public final boolean OpenGL33 = false;

    public final boolean GL_NV_fog_distance = false;
    public final boolean GL_NV_fog_distance_supported = false;

    public final boolean GL_ARB_texture_env_combine = false;
    public final boolean GL_ARB_shader_objects = false;
    public final boolean GL_ARB_vertex_shader = false;
    public final boolean GL_ARB_fragment_shader = false;
    public final boolean GL_ARB_framebuffer_object = false;
    public final boolean GL_ARB_vertex_buffer_object = false;
    public final boolean GL_ARB_multitexture = false;
    public final boolean GL_ARB_occlusion_query = false;
    public final boolean GL_EXT_framebuffer_object = false;
    public final boolean GL_EXT_blend_func_separate = false;
    public final boolean GL_EXT_texture_filter_anisotropic = false;
    public final boolean GL_EXT_framebuffer_blit = false;
    public final boolean GL_EXT_framebuffer_multisample = false;
    public final boolean GL_EXT_packed_depth_stencil = false;
    public final boolean GL_EXT_texture_array = false;
    public final boolean GL_EXT_texture_lod_bias = false;
    public final boolean GL_EXT_texture_compression_s3tc = false;

    public final boolean OpenGL12_available = true;
    public final boolean OpenGL14_available = true;
    public final boolean OpenGL20_available = true;

    public final int glGetError = 0;
}
