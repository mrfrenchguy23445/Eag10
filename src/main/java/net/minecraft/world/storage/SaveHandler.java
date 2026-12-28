package net.minecraft.world.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import javax.annotation.Nullable;
import net.lax1dude.eaglercraft.v1_8.internal.vfs2.VFile2;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.FixTypes;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.structure.template.TemplateManager;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class SaveHandler implements ISaveHandler, IPlayerFileData
{
    private static final Logger LOGGER = LogManager.getLogger();

    /** The directory in which to save world data. */
    private final VFile2 worldDirectory;

    /** The directory in which to save player data. */
    private final VFile2 playersDirectory;
    private final VFile2 mapDataDir;

    /**
     * The time in milliseconds when this field was initialized. Stored in the session lock file.
     */
    private final long initializationTime = MinecraftServer.getCurrentTimeMillis();

    /** The directory name of the world */
    private final String saveDirectoryName;
    private final TemplateManager structureTemplateManager;
    protected final DataFixer dataFixer;

    public SaveHandler(VFile2 parentDir, String saveDirectoryNameIn)
    {
        this(parentDir, saveDirectoryNameIn, true, net.minecraft.util.datafix.DataFixesManager.createFixer());
    }

    public SaveHandler(VFile2 parentDir, String saveDirectoryNameIn, boolean storePlayerdata, DataFixer dataFixerIn)
    {
        this.dataFixer = dataFixerIn;
        this.worldDirectory = new VFile2(parentDir, saveDirectoryNameIn);
        this.playersDirectory = new VFile2(this.worldDirectory, "playerdata");
        this.mapDataDir = new VFile2(this.worldDirectory, "data");
        this.saveDirectoryName = saveDirectoryNameIn;

        if (storePlayerdata)
        {
            this.structureTemplateManager = new TemplateManager((new VFile2(this.worldDirectory, "structures")).getPath());
        }
        else
        {
            this.structureTemplateManager = null;
        }

        this.setSessionLock();
    }

    /**
     * Creates a session lock file for this process
     */
    private void setSessionLock()
    {
        /*
         * Browser VFS files are already byte-buffer backed. Write the lock
         * through VFile2's native byte API instead of the Java stream adapter:
         * this avoids depending on stream close/flush behavior in browser builds.
         * Keep the vanilla 8-byte, big-endian timestamp format.
         */
        VFile2 lockFile = new VFile2(this.worldDirectory, "session.lock");
        long value = this.initializationTime;
        byte[] lockBytes = new byte[8];

        for (int i = 7; i >= 0; --i)
        {
            lockBytes[i] = (byte)(value & 255L);
            value >>>= 8;
        }

        lockFile.setAllBytes(lockBytes);
    }

    /**
     * Gets the VFile2 object corresponding to the base directory of this world.
     */
    public VFile2 getWorldDirectory()
    {
        return this.worldDirectory;
    }

    /**
     * Checks the session lock to prevent save collisions
     */
    public void checkSessionLock() throws MinecraftException
    {
        VFile2 lockFile = new VFile2(this.worldDirectory, "session.lock");
        byte[] lockBytes = lockFile.getAllBytes();

        if (lockBytes == null || lockBytes.length != 8)
        {
            throw new MinecraftException("Failed to check session lock: missing or invalid browser VFS lock file");
        }

        long lockValue = 0L;

        for (int i = 0; i < 8; ++i)
        {
            lockValue = (lockValue << 8) | ((long)lockBytes[i] & 255L);
        }

        if (lockValue != this.initializationTime)
        {
            throw new MinecraftException("The save is being accessed from another location, aborting");
        }
    }

    /**
     * initializes and returns the chunk loader for the specified world provider
     */
    public IChunkLoader getChunkLoader(WorldProvider provider)
    {
        throw new RuntimeException("Old Chunk Storage is no longer supported.");
    }

    /**
     * Loads and returns the world info
     */
    public WorldInfo loadWorldInfo()
    {
        VFile2 file1 = new VFile2(this.worldDirectory, "level.dat");

        if (file1.exists())
        {
            WorldInfo worldinfo = SaveFormatOld.getWorldData(file1, this.dataFixer);

            if (worldinfo != null)
            {
                return worldinfo;
            }
        }

        file1 = new VFile2(this.worldDirectory, "level.dat_old");
        return file1.exists() ? SaveFormatOld.getWorldData(file1, this.dataFixer) : null;
    }

    /**
     * Saves the given World Info with the given NBTTagCompound as the Player.
     */
    public void saveWorldInfoWithPlayer(WorldInfo worldInformation, @Nullable NBTTagCompound tagCompound)
    {
        NBTTagCompound nbttagcompound = worldInformation.cloneNBTCompound(tagCompound);
        NBTTagCompound nbttagcompound1 = new NBTTagCompound();
        nbttagcompound1.setTag("Data", nbttagcompound);

        try
        {
            VFile2 file1 = new VFile2(this.worldDirectory, "level.dat_new");
            VFile2 file2 = new VFile2(this.worldDirectory, "level.dat_old");
            VFile2 file3 = new VFile2(this.worldDirectory, "level.dat");
            CompressedStreamTools.writeCompressed(nbttagcompound1, file1.getOutputStream());

            if (file2.exists())
            {
                file2.delete();
            }

            file3.renameTo(file2);

            if (file3.exists())
            {
                file3.delete();
            }

            file1.renameTo(file3);

            if (file1.exists())
            {
                file1.delete();
            }
        }
        catch (Exception exception)
        {
            exception.printStackTrace();
        }
    }

    /**
     * used to update level.dat from old format to MCRegion format
     */
    public void saveWorldInfo(WorldInfo worldInformation)
    {
        this.saveWorldInfoWithPlayer(worldInformation, (NBTTagCompound)null);
    }

    /**
     * Writes the player data to disk from the specified PlayerEntityMP.
     */
    public void writePlayerData(EntityPlayer player)
    {
        try
        {
            NBTTagCompound nbttagcompound = player.func_189511_e(new NBTTagCompound());
            VFile2 file1 = new VFile2(this.playersDirectory, player.func_189512_bd() + ".dat.tmp");
            VFile2 file2 = new VFile2(this.playersDirectory, player.func_189512_bd() + ".dat");
            CompressedStreamTools.writeCompressed(nbttagcompound, file1.getOutputStream());

            if (file2.exists())
            {
                file2.delete();
            }

            file1.renameTo(file2);
        }
        catch (Exception var5)
        {
            LOGGER.warn("Failed to save player data for {}", new Object[] {player.getName()});
        }
    }

    /**
     * Reads the player data from disk into the specified PlayerEntityMP.
     */
    public NBTTagCompound readPlayerData(EntityPlayer player)
    {
        NBTTagCompound nbttagcompound = null;

        try
        {
            VFile2 file1 = new VFile2(this.playersDirectory, player.func_189512_bd() + ".dat");

            if (file1.exists())
            {
                nbttagcompound = CompressedStreamTools.readCompressed(file1.getInputStream());
            }
        }
        catch (Exception var4)
        {
            LOGGER.warn("Failed to load player data for {}", new Object[] {player.getName()});
        }

        if (nbttagcompound != null)
        {
            player.readFromNBT(this.dataFixer.process(FixTypes.PLAYER, nbttagcompound));
        }

        return nbttagcompound;
    }

    public IPlayerFileData getPlayerNBTManager()
    {
        return this;
    }

    /**
     * Returns an array of usernames for which player.dat exists for.
     */
    public String[] getAvailablePlayerDat()
    {
        java.util.List<String> list = this.playersDirectory.listFilenames(false);
        java.util.ArrayList<String> arraylist = new java.util.ArrayList<String>();

        if (list != null)
        {
            for (int i = 0; i < list.size(); ++i)
            {
                String s = list.get(i);

                if (s.endsWith(".dat") && new VFile2(this.playersDirectory, s).exists())
                {
                    arraylist.add(s.substring(0, s.length() - 4));
                }
            }
        }

        return (String[])arraylist.toArray(new String[arraylist.size()]);
    }

    /**
     * Called to flush all changes to disk, waiting for them to complete.
     */
    public void flush()
    {
    }

    /**
     * Gets the file location of the given map
     */
    public VFile2 getMapFileFromName(String mapName)
    {
        return new VFile2(this.mapDataDir, mapName + ".dat");
    }

    public TemplateManager getStructureTemplateManager()
    {
        return this.structureTemplateManager;
    }
}
