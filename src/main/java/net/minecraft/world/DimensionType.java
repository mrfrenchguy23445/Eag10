package net.minecraft.world;

public enum DimensionType
{
    OVERWORLD(0, "Overworld", "", WorldProviderSurface.class),
    NETHER(-1, "Nether", "_nether", WorldProviderHell.class),
    THE_END(1, "The End", "_end", WorldProviderEnd.class);

    private final int id;
    private final String name;
    private final String suffix;
    private final Class <? extends WorldProvider > clazz;

    private DimensionType(int idIn, String nameIn, String suffixIn, Class <? extends WorldProvider > clazzIn)
    {
        this.id = idIn;
        this.name = nameIn;
        this.suffix = suffixIn;
        this.clazz = clazzIn;
    }

    public int getId()
    {
        return this.id;
    }

    public String getName()
    {
        return this.name;
    }

    public String getSuffix()
    {
        return this.suffix;
    }

    public WorldProvider createDimension()
    {
        switch (this)
        {
            case OVERWORLD:
                return new WorldProviderSurface();
            case NETHER:
                return new WorldProviderHell();
            case THE_END:
                return new WorldProviderEnd();
            default:
                throw new Error("Could not create new dimension: " + this.name);
        }
    }

    public static DimensionType getById(int id)
    {
        for (DimensionType dimensiontype : values())
        {
            if (dimensiontype.getId() == id)
            {
                return dimensiontype;
            }
        }

        throw new IllegalArgumentException("Invalid dimension id " + id);
    }
}
