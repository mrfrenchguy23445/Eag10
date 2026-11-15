package net.minecraft.util;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Set;

public enum SoundCategory
{
    MASTER("master"),
    MUSIC("music"),
    RECORDS("record"),
    WEATHER("weather"),
    BLOCKS("block"),
    HOSTILE("hostile"),
    NEUTRAL("neutral"),
    PLAYERS("player"),
    AMBIENT("ambient"),
    VOICE("voice");

    private static final Map<String, SoundCategory> SOUND_CATEGORIES = Maps.<String, SoundCategory>newHashMap();
    private final String name;

    private SoundCategory(String nameIn)
    {
        this.name = nameIn;
    }

    public String getName()
    {
        return this.name;
    }

    /** 1.8 category id used by the Eaglercraft sound engine. */
    public int getCategoryId()
    {
        return this.ordinal();
    }

    /* 1.8 category names used by the Eaglercraft code */
    public static final SoundCategory MOBS = HOSTILE;
    public static final SoundCategory ANIMALS = NEUTRAL;

    public static SoundCategory getByName(String categoryName)
    {
        return (SoundCategory)SOUND_CATEGORIES.get(categoryName);
    }

    public static Set<String> getSoundCategoryNames()
    {
        return SOUND_CATEGORIES.keySet();
    }

    static {
        for (SoundCategory soundcategory : values())
        {
            if (SOUND_CATEGORIES.containsKey(soundcategory.getName()))
            {
                throw new Error("Clash in Sound Category name pools! Cannot insert " + soundcategory);
            }

            SOUND_CATEGORIES.put(soundcategory.getName(), soundcategory);
        }
    }
}
