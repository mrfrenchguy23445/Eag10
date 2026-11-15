package net.minecraft.world.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.GameType;

/**
 * 1.8 class: one row of the singleplayer world list.
 */
public class SaveFormatComparator implements Comparable < SaveFormatComparator >
{
    private final String fileName;
    private final String displayName;
    private final long lastTimePlayed;
    private final long sizeOnDisk;
    private final GameType gameType;
    private final boolean requiresConversion;
    private final boolean hardcore;
    private final boolean cheatsEnabled;
    private final NBTTagCompound additionalData;

    public SaveFormatComparator(String fileNameIn, String displayNameIn, long lastTimePlayedIn, long sizeOnDiskIn,
            GameType gameTypeIn, boolean requiresConversionIn, boolean hardcoreIn, boolean cheatsEnabledIn)
    {
        this(fileNameIn, displayNameIn, lastTimePlayedIn, sizeOnDiskIn, gameTypeIn, requiresConversionIn, hardcoreIn,
                cheatsEnabledIn, (NBTTagCompound)null);
    }

    public SaveFormatComparator(String fileNameIn, String displayNameIn, long lastTimePlayedIn, long sizeOnDiskIn,
            GameType gameTypeIn, boolean requiresConversionIn, boolean hardcoreIn, boolean cheatsEnabledIn,
            NBTTagCompound additionalDataIn)
    {
        this.fileName = fileNameIn;
        this.displayName = displayNameIn;
        this.lastTimePlayed = lastTimePlayedIn;
        this.sizeOnDisk = sizeOnDiskIn;
        this.gameType = gameTypeIn;
        this.requiresConversion = requiresConversionIn;
        this.hardcore = hardcoreIn;
        this.cheatsEnabled = cheatsEnabledIn;
        this.additionalData = additionalDataIn;
    }

    public String getFileName()
    {
        return this.fileName;
    }

    public String getDisplayName()
    {
        return this.displayName;
    }

    public long getSizeOnDisk()
    {
        return this.sizeOnDisk;
    }

    public boolean requiresConversion()
    {
        return this.requiresConversion;
    }

    public long getLastTimePlayed()
    {
        return this.lastTimePlayed;
    }

    public int compareTo(SaveFormatComparator other)
    {
        if (this.lastTimePlayed < other.lastTimePlayed)
        {
            return 1;
        }
        else if (this.lastTimePlayed > other.lastTimePlayed)
        {
            return -1;
        }
        else
        {
            return this.fileName.compareTo(other.fileName);
        }
    }

    public GameType getEnumGameType()
    {
        return this.gameType;
    }

    public boolean isHardcoreModeEnabled()
    {
        return this.hardcore;
    }

    public boolean getCheatsEnabled()
    {
        return this.cheatsEnabled;
    }

    public NBTTagCompound getAdditionalData()
    {
        return this.additionalData;
    }
}
