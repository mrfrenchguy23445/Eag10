package net.lax1dude.eaglercraft.v1_8.log4j;

/**
 * Eaglercraft: minimal Marker for code ported from log4j2.
 */
public class Marker
{
    public final String name;
    public final Marker parent;

    Marker(String name, Marker parent)
    {
        this.name = name;
        this.parent = parent;
    }

    public String getName()
    {
        return this.name;
    }

    public Marker getParent()
    {
        return this.parent;
    }

    public boolean isInstanceOf(Marker marker)
    {
        for (Marker marker1 = this; marker1 != null; marker1 = marker1.parent)
        {
            if (marker1 == marker || (marker1.name != null && marker1.name.equals(marker.name)))
            {
                return true;
            }
        }

        return false;
    }

    public String toString()
    {
        return this.name;
    }
}
