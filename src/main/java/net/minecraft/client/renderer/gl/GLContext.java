package net.minecraft.client.renderer.gl;

/** Eaglercraft: stands in for lwjgl's GLContext. */
public class GLContext
{
    private static final ContextCapabilities CAPABILITIES = new ContextCapabilities();

    public static ContextCapabilities getCapabilities()
    {
        return CAPABILITIES;
    }

    public static boolean isCurrent()
    {
        return true;
    }

    public static void setCurrent(GLContext context)
    {
    }

    public static void useDebugMessageCallback(boolean enabled)
    {
    }
}
