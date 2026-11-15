package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileInputStream;
import java.util.List;
import javax.annotation.Nullable;
import net.lax1dude.eaglercraft.v1_8.internal.vfs2.VFile2;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixesManager;
import net.minecraft.util.datafix.FixTypes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SaveFormatOld implements ISaveFormat
{
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * Reference to the VFile2 object representing the directory for the world saves
     */
    protected final VFile2 savesDirectory;
    protected final DataFixer dataFixer;

    public SaveFormatOld(VFile2 savesDirectoryIn, DataFixer dataFixerIn)
    {
        this.dataFixer = dataFixerIn;
        this.savesDirectory = savesDirectoryIn;
    }

    public SaveFormatOld(VFile2 savesDirectoryIn)
    {
        this(savesDirectoryIn, DataFixesManager.createFixer());
    }

    /**
     * Returns the name of the save format.
     */
    public String getName()
    {
        return "Old Format";
    }

    public List<WorldSummary> getSaveList() throws AnvilConverterException
    {
        List<WorldSummary> list = Lists.<WorldSummary>newArrayList();

        for (int i = 0; i < 5; ++i)
        {
            String s = "World" + (i + 1);
            WorldInfo worldinfo = this.getWorldInfo(s);

            if (worldinfo != null)
            {
                list.add(new WorldSummary(worldinfo, s, "", worldinfo.getSizeOnDisk(), false));
            }
        }

        return list;
    }

    public void flushCache()
    {
    }

    /**
     * Returns the world's WorldInfo object
     */
    public WorldInfo getWorldInfo(String saveName)
    {
        VFile2 file1 = new VFile2(this.savesDirectory, saveName);

        if (!file1.exists())
        {
            return null;
        }
        else
        {
            VFile2 file2 = new VFile2(file1, "level.dat");

            if (file2.exists())
            {
                WorldInfo worldinfo = getWorldData(file2, this.dataFixer);

                if (worldinfo != null)
                {
                    return worldinfo;
                }
            }

            file2 = new VFile2(file1, "level.dat_old");
            return file2.exists() ? getWorldData(file2, this.dataFixer) : null;
        }
    }

    @Nullable
    public static WorldInfo getWorldData(VFile2 fileIn, DataFixer dataFixerIn)
    {
        try
        {
            java.io.InputStream inputstream = fileIn.getInputStream();
            NBTTagCompound nbttagcompound;

            try
            {
                nbttagcompound = CompressedStreamTools.readCompressed(inputstream);
            }
            finally
            {
                inputstream.close();
            }

            NBTTagCompound nbttagcompound1 = nbttagcompound.getCompoundTag("Data");
            return new WorldInfo(dataFixerIn.process(FixTypes.LEVEL, nbttagcompound1));
        }
        catch (Exception exception)
        {
            LOGGER.error("Exception reading {}", new Object[] {fileIn, exception});
            return null;
        }
    }

    @Nullable
    public static WorldInfo getWorldData(File p_186353_0_, DataFixer dataFixerIn)
    {
        try
        {
            NBTTagCompound nbttagcompound = CompressedStreamTools.readCompressed(new FileInputStream(p_186353_0_));
            NBTTagCompound nbttagcompound1 = nbttagcompound.getCompoundTag("Data");
            return new WorldInfo(dataFixerIn.process(FixTypes.LEVEL, nbttagcompound1));
        }
        catch (Exception exception)
        {
            LOGGER.error("Exception reading {}", new Object[] {p_186353_0_, exception});
            return null;
        }
    }

    /**
     * Renames the world by storing the new name in level.dat. It does *not* rename the directory containing the world
     * data.
     */
    public void renameWorld(String dirName, String newName)
    {
        VFile2 file1 = new VFile2(this.savesDirectory, dirName);

        if (file1.exists())
        {
            VFile2 file2 = new VFile2(file1, "level.dat");

            if (file2.exists())
            {
                try
                {
                    java.io.InputStream inputstream = file2.getInputStream();
                    NBTTagCompound nbttagcompound;

                    try
                    {
                        nbttagcompound = CompressedStreamTools.readCompressed(inputstream);
                    }
                    finally
                    {
                        inputstream.close();
                    }

                    NBTTagCompound nbttagcompound1 = nbttagcompound.getCompoundTag("Data");
                    nbttagcompound1.setString("LevelName", newName);
                    CompressedStreamTools.writeCompressed(nbttagcompound, file2.getOutputStream());
                }
                catch (Exception exception)
                {
                    exception.printStackTrace();
                }
            }
        }
    }

    public boolean isNewLevelIdAcceptable(String saveName)
    {
        VFile2 file1 = new VFile2(this.savesDirectory, saveName);
        return !file1.exists();
    }

    /**
     * Deletes a world directory.
     */
    public boolean deleteWorldDirectory(String saveName)
    {
        VFile2 file1 = new VFile2(this.savesDirectory, saveName);

        if (!file1.exists())
        {
            return true;
        }
        else
        {
            LOGGER.info("Deleting level {}", new Object[] {saveName});

            for (int i = 1; i <= 5; ++i)
            {
                LOGGER.info("Attempt {}...", new Object[] {Integer.valueOf(i)});

                if (deleteFiles(file1.listFiles(true)))
                {
                    break;
                }

                LOGGER.warn("Unsuccessful in deleting contents.");

                if (i < 5)
                {
                    try
                    {
                        Thread.sleep(500L);
                    }
                    catch (InterruptedException var5)
                    {
                        ;
                    }
                }
            }

            return file1.delete();
        }
    }

    /**
     * Deletes a list of files and directories.
     */
    protected static boolean deleteFiles(List<VFile2> files)
    {
        if (files == null)
        {
            return true;
        }

        for (VFile2 file1 : files)
        {
            LOGGER.debug("Deleting {}", new Object[] {file1});

            if (!file1.delete())
            {
                LOGGER.warn("Couldn't delete file {}", new Object[] {file1});
                return false;
            }
        }

        return true;
    }

    /**
     * Deletes a list of files and directories.
     */
    protected static boolean deleteFiles(File[] files)
    {
        for (File file1 : files)
        {
            LOGGER.debug("Deleting {}", new Object[] {file1});

            if (file1.isDirectory() && !deleteFiles(file1.listFiles()))
            {
                LOGGER.warn("Couldn't delete directory {}", new Object[] {file1});
                return false;
            }

            if (!file1.delete())
            {
                LOGGER.warn("Couldn't delete file {}", new Object[] {file1});
                return false;
            }
        }

        return true;
    }

    /**
     * Returns back a loader for the specified save directory
     */
    public ISaveHandler getSaveLoader(String saveName, boolean storePlayerdata)
    {
        return new SaveHandler(this.savesDirectory, saveName, storePlayerdata, this.dataFixer);
    }

    public boolean isConvertible(String saveName)
    {
        return false;
    }

    /**
     * gets if the map is old chunk saving (true) or McRegion (false)
     */
    public boolean isOldMapFormat(String saveName)
    {
        return false;
    }

    /**
     * converts the map to mcRegion
     */
    public boolean convertMapFormat(String filename, IProgressUpdate progressCallback)
    {
        return false;
    }

    /**
     * Return whether the given world can be loaded.
     */
    public boolean canLoadWorld(String saveName)
    {
        VFile2 file1 = new VFile2(this.savesDirectory, saveName);
        return file1.exists();
    }

    public VFile2 getFile(String p_186352_1_, String p_186352_2_)
    {
        return new VFile2(new VFile2(this.savesDirectory, p_186352_1_), p_186352_2_);
    }
}
