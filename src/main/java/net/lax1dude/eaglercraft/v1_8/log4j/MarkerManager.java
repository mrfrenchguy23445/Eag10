package net.lax1dude.eaglercraft.v1_8.log4j;

/**
 * Eaglercraft: minimal MarkerManager for code ported from log4j2.
 */
public class MarkerManager
{
    public static Marker getMarker(String name)
    {
        return new Marker(name, null);
    }

    public static Marker getMarker(String name, Marker parent)
    {
        return new Marker(name, parent);
    }
}
