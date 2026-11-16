package net.minecraft.world.storage.loot;

import com.google.common.base.Charsets;
import com.google.common.io.Resources;
import eag.shaded.gson.Gson;
import eag.shaded.gson.GsonBuilder;
import eag.shaded.gson.JsonParseException;
import java.io.IOException;
import net.lax1dude.eaglercraft.v1_8.internal.vfs2.VFile2;
import java.net.URL;
import javax.annotation.Nullable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.conditions.LootConditionManager;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.LootFunctionManager;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class LootTableManager
{
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON_INSTANCE = (new GsonBuilder()).registerTypeAdapter(RandomValueRange.class, new RandomValueRange.Serializer()).registerTypeAdapter(LootPool.class, new LootPool.Serializer()).registerTypeAdapter(LootTable.class, new LootTable.Serializer()).registerTypeHierarchyAdapter(LootEntry.class, new LootEntry.Serializer()).registerTypeHierarchyAdapter(LootFunction.class, new LootFunctionManager.Serializer()).registerTypeHierarchyAdapter(LootCondition.class, new LootConditionManager.Serializer()).registerTypeHierarchyAdapter(LootContext.EntityTarget.class, new LootContext.EntityTarget.Serializer()).create();
    private final java.util.Map<ResourceLocation, LootTable> registeredLootTables = new java.util.HashMap<ResourceLocation, LootTable>();
    private final LootTableManager.Loader lootTableLoader = new LootTableManager.Loader();
    private final VFile2 baseFolder;

    public LootTableManager(VFile2 folder)
    {
        this.baseFolder = folder;
        this.reloadLootTables();
    }

    public LootTable getLootTableFromLocation(ResourceLocation ressources)
    {
        LootTable loottable = this.registeredLootTables.get(ressources);

        if (loottable == null)
        {
            try
            {
                loottable = this.lootTableLoader.load(ressources);
            }
            catch (Exception exception)
            {
                throw new RuntimeException(exception);
            }

            this.registeredLootTables.put(ressources, loottable);
        }

        return loottable;
    }

    public void reloadLootTables()
    {
        this.registeredLootTables.clear();

        for (ResourceLocation resourcelocation : LootTableList.getAll())
        {
            this.getLootTableFromLocation(resourcelocation);
        }
    }

    class Loader
    {
        private Loader()
        {
        }

        public LootTable load(ResourceLocation p_load_1_) throws Exception
        {
            if (p_load_1_.getResourcePath().contains("."))
            {
                LootTableManager.LOGGER.debug("Invalid loot table name \'{}\' (can\'t contain periods)", new Object[] {p_load_1_});
                return LootTable.EMPTY_LOOT_TABLE;
            }
            else
            {
                LootTable loottable = this.loadLootTable(p_load_1_);

                if (loottable == null)
                {
                    loottable = this.loadBuiltinLootTable(p_load_1_);
                }

                if (loottable == null)
                {
                    loottable = LootTable.EMPTY_LOOT_TABLE;
                    LootTableManager.LOGGER.warn("Couldn\'t find resource table {}", new Object[] {p_load_1_});
                }

                return loottable;
            }
        }

        @Nullable
        private LootTable loadLootTable(ResourceLocation resource)
        {
            VFile2 file1 = new VFile2(new VFile2(LootTableManager.this.baseFolder, resource.getResourceDomain()), resource.getResourcePath() + ".json");

            if (file1.exists())
            {
                String s;

                try
                {
                    s = file1.getAllChars();
                }
                catch (Exception ioexception)
                {
                    LootTableManager.LOGGER.warn("Couldn\'t load loot table {} from {}", new Object[] {resource, file1, ioexception});
                    return LootTable.EMPTY_LOOT_TABLE;
                }

                try
                {
                    return (LootTable)LootTableManager.GSON_INSTANCE.fromJson(s, LootTable.class);
                }
                catch (JsonParseException jsonparseexception)
                {
                    LootTableManager.LOGGER.error("Couldn\'t load loot table {} from {}", new Object[] {resource, file1, jsonparseexception});
                    return LootTable.EMPTY_LOOT_TABLE;
                }
            }
            else
            {
                return null;
            }
        }

        @Nullable
        private LootTable loadBuiltinLootTable(ResourceLocation resource)
        {
            URL url = LootTableManager.class.getResource("/assets/" + resource.getResourceDomain() + "/loot_tables/" + resource.getResourcePath() + ".json");

            if (url != null)
            {
                String s;

                try
                {
                    s = Resources.toString(url, Charsets.UTF_8);
                }
                catch (IOException ioexception)
                {
                    LootTableManager.LOGGER.warn("Couldn\'t load loot table {} from {}", new Object[] {resource, url, ioexception});
                    return LootTable.EMPTY_LOOT_TABLE;
                }

                try
                {
                    return (LootTable)LootTableManager.GSON_INSTANCE.fromJson(s, LootTable.class);
                }
                catch (JsonParseException jsonparseexception)
                {
                    LootTableManager.LOGGER.error("Couldn\'t load loot table {} from {}", new Object[] {resource, url, jsonparseexception});
                    return LootTable.EMPTY_LOOT_TABLE;
                }
            }
            else
            {
                return null;
            }
        }
    }
}
