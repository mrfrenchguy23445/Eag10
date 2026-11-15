package net.minecraft.util;

public enum BlockRenderLayer
{
    SOLID("Solid"),
    CUTOUT_MIPPED("Mipped Cutout"),
    CUTOUT("Cutout"),
    TRANSLUCENT("Translucent");

    private final String layerName;

    private BlockRenderLayer(String layerNameIn)
    {
        this.layerName = layerNameIn;
    }

    public String toString()
    {
        return this.layerName;
    }

    /** 1.8 values array used by the Eaglercraft/OptiFine code. */
    public static final BlockRenderLayer[] _VALUES = values();

    /** OptiFine's realistic water layer: rendered in the translucent pass. */
    public static final BlockRenderLayer REALISTIC_WATER = TRANSLUCENT;
}
