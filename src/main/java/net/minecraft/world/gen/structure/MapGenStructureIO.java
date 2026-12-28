package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class MapGenStructureIO
{
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map < String, Class <? extends StructureStart >> startNameToClassMap = Maps. < String, Class <? extends StructureStart >> newHashMap();
    private static final Map < Class <? extends StructureStart > , String > startClassToNameMap = Maps. < Class <? extends StructureStart > , String > newHashMap();
    private static final Map < String, Class <? extends StructureComponent >> componentNameToClassMap = Maps. < String, Class <? extends StructureComponent >> newHashMap();
    private static final Map < Class <? extends StructureComponent > , String > componentClassToNameMap = Maps. < Class <? extends StructureComponent > , String > newHashMap();

    private static void registerStructure(Class <? extends StructureStart > startClass, String structureName)
    {
        startNameToClassMap.put(structureName, startClass);
        startClassToNameMap.put(startClass, structureName);
    }

    static void registerStructureComponent(Class <? extends StructureComponent > componentClass, String componentName)
    {
        componentNameToClassMap.put(componentName, componentClass);
        componentClassToNameMap.put(componentClass, componentName);
    }

    public static String getStructureStartName(StructureStart start)
    {
        return (String)startClassToNameMap.get(start.getClass());
    }

    public static String getStructureComponentName(StructureComponent component)
    {
        return (String)componentClassToNameMap.get(component.getClass());
    }

    private static StructureStart createStructureStart(Class<? extends StructureStart> clazz)
    {

        return null;
    }

    private static StructureComponent createStructureComponent(Class<? extends StructureComponent> clazz)
    {
        if (clazz == ComponentScatteredFeaturePieces.DesertPyramid.class)
        {
            return new ComponentScatteredFeaturePieces.DesertPyramid();
        }
        if (clazz == ComponentScatteredFeaturePieces.JunglePyramid.class)
        {
            return new ComponentScatteredFeaturePieces.JunglePyramid();
        }
        if (clazz == ComponentScatteredFeaturePieces.SwampHut.class)
        {
            return new ComponentScatteredFeaturePieces.SwampHut();
        }
        if (clazz == ComponentScatteredFeaturePieces.Igloo.class)
        {
            return new ComponentScatteredFeaturePieces.Igloo();
        }
        if (clazz == StructureEndCityPieces.CityTemplate.class)
        {
            return new StructureEndCityPieces.CityTemplate();
        }
        if (clazz == StructureMineshaftPieces.Corridor.class)
        {
            return new StructureMineshaftPieces.Corridor();
        }
        if (clazz == StructureMineshaftPieces.Cross.class)
        {
            return new StructureMineshaftPieces.Cross();
        }
        if (clazz == StructureMineshaftPieces.Room.class)
        {
            return new StructureMineshaftPieces.Room();
        }
        if (clazz == StructureMineshaftPieces.Stairs.class)
        {
            return new StructureMineshaftPieces.Stairs();
        }
        if (clazz == StructureNetherBridgePieces.Crossing3.class)
        {
            return new StructureNetherBridgePieces.Crossing3();
        }
        if (clazz == StructureNetherBridgePieces.End.class)
        {
            return new StructureNetherBridgePieces.End();
        }
        if (clazz == StructureNetherBridgePieces.Straight.class)
        {
            return new StructureNetherBridgePieces.Straight();
        }
        if (clazz == StructureNetherBridgePieces.Corridor3.class)
        {
            return new StructureNetherBridgePieces.Corridor3();
        }
        if (clazz == StructureNetherBridgePieces.Corridor4.class)
        {
            return new StructureNetherBridgePieces.Corridor4();
        }
        if (clazz == StructureNetherBridgePieces.Entrance.class)
        {
            return new StructureNetherBridgePieces.Entrance();
        }
        if (clazz == StructureNetherBridgePieces.Crossing2.class)
        {
            return new StructureNetherBridgePieces.Crossing2();
        }
        if (clazz == StructureNetherBridgePieces.Corridor.class)
        {
            return new StructureNetherBridgePieces.Corridor();
        }
        if (clazz == StructureNetherBridgePieces.Corridor5.class)
        {
            return new StructureNetherBridgePieces.Corridor5();
        }
        if (clazz == StructureNetherBridgePieces.Corridor2.class)
        {
            return new StructureNetherBridgePieces.Corridor2();
        }
        if (clazz == StructureNetherBridgePieces.NetherStalkRoom.class)
        {
            return new StructureNetherBridgePieces.NetherStalkRoom();
        }
        if (clazz == StructureNetherBridgePieces.Throne.class)
        {
            return new StructureNetherBridgePieces.Throne();
        }
        if (clazz == StructureNetherBridgePieces.Crossing.class)
        {
            return new StructureNetherBridgePieces.Crossing();
        }
        if (clazz == StructureNetherBridgePieces.Stairs.class)
        {
            return new StructureNetherBridgePieces.Stairs();
        }
        if (clazz == StructureNetherBridgePieces.Start.class)
        {
            return new StructureNetherBridgePieces.Start();
        }
        if (clazz == StructureOceanMonumentPieces.MonumentBuilding.class)
        {
            return new StructureOceanMonumentPieces.MonumentBuilding();
        }
        if (clazz == StructureOceanMonumentPieces.MonumentCoreRoom.class)
        {
            return new StructureOceanMonumentPieces.MonumentCoreRoom();
        }
        if (clazz == StructureOceanMonumentPieces.DoubleXRoom.class)
        {
            return new StructureOceanMonumentPieces.DoubleXRoom();
        }
        if (clazz == StructureOceanMonumentPieces.DoubleXYRoom.class)
        {
            return new StructureOceanMonumentPieces.DoubleXYRoom();
        }
        if (clazz == StructureOceanMonumentPieces.DoubleYRoom.class)
        {
            return new StructureOceanMonumentPieces.DoubleYRoom();
        }
        if (clazz == StructureOceanMonumentPieces.DoubleYZRoom.class)
        {
            return new StructureOceanMonumentPieces.DoubleYZRoom();
        }
        if (clazz == StructureOceanMonumentPieces.DoubleZRoom.class)
        {
            return new StructureOceanMonumentPieces.DoubleZRoom();
        }
        if (clazz == StructureOceanMonumentPieces.EntryRoom.class)
        {
            return new StructureOceanMonumentPieces.EntryRoom();
        }
        if (clazz == StructureOceanMonumentPieces.Penthouse.class)
        {
            return new StructureOceanMonumentPieces.Penthouse();
        }
        if (clazz == StructureOceanMonumentPieces.SimpleRoom.class)
        {
            return new StructureOceanMonumentPieces.SimpleRoom();
        }
        if (clazz == StructureOceanMonumentPieces.SimpleTopRoom.class)
        {
            return new StructureOceanMonumentPieces.SimpleTopRoom();
        }
        if (clazz == StructureStrongholdPieces.ChestCorridor.class)
        {
            return new StructureStrongholdPieces.ChestCorridor();
        }
        if (clazz == StructureStrongholdPieces.Corridor.class)
        {
            return new StructureStrongholdPieces.Corridor();
        }
        if (clazz == StructureStrongholdPieces.Crossing.class)
        {
            return new StructureStrongholdPieces.Crossing();
        }
        if (clazz == StructureStrongholdPieces.LeftTurn.class)
        {
            return new StructureStrongholdPieces.LeftTurn();
        }
        if (clazz == StructureStrongholdPieces.Library.class)
        {
            return new StructureStrongholdPieces.Library();
        }
        if (clazz == StructureStrongholdPieces.PortalRoom.class)
        {
            return new StructureStrongholdPieces.PortalRoom();
        }
        if (clazz == StructureStrongholdPieces.Prison.class)
        {
            return new StructureStrongholdPieces.Prison();
        }
        if (clazz == StructureStrongholdPieces.RightTurn.class)
        {
            return new StructureStrongholdPieces.RightTurn();
        }
        if (clazz == StructureStrongholdPieces.RoomCrossing.class)
        {
            return new StructureStrongholdPieces.RoomCrossing();
        }
        if (clazz == StructureStrongholdPieces.Stairs.class)
        {
            return new StructureStrongholdPieces.Stairs();
        }
        if (clazz == StructureStrongholdPieces.Stairs2.class)
        {
            return new StructureStrongholdPieces.Stairs2();
        }
        if (clazz == StructureStrongholdPieces.Straight.class)
        {
            return new StructureStrongholdPieces.Straight();
        }
        if (clazz == StructureStrongholdPieces.StairsStraight.class)
        {
            return new StructureStrongholdPieces.StairsStraight();
        }
        if (clazz == StructureVillagePieces.House1.class)
        {
            return new StructureVillagePieces.House1();
        }
        if (clazz == StructureVillagePieces.Field1.class)
        {
            return new StructureVillagePieces.Field1();
        }
        if (clazz == StructureVillagePieces.Field2.class)
        {
            return new StructureVillagePieces.Field2();
        }
        if (clazz == StructureVillagePieces.Torch.class)
        {
            return new StructureVillagePieces.Torch();
        }
        if (clazz == StructureVillagePieces.Hall.class)
        {
            return new StructureVillagePieces.Hall();
        }
        if (clazz == StructureVillagePieces.House4Garden.class)
        {
            return new StructureVillagePieces.House4Garden();
        }
        if (clazz == StructureVillagePieces.WoodHut.class)
        {
            return new StructureVillagePieces.WoodHut();
        }
        if (clazz == StructureVillagePieces.Church.class)
        {
            return new StructureVillagePieces.Church();
        }
        if (clazz == StructureVillagePieces.House2.class)
        {
            return new StructureVillagePieces.House2();
        }
        if (clazz == StructureVillagePieces.Start.class)
        {
            return new StructureVillagePieces.Start();
        }
        if (clazz == StructureVillagePieces.Path.class)
        {
            return new StructureVillagePieces.Path();
        }
        if (clazz == StructureVillagePieces.House3.class)
        {
            return new StructureVillagePieces.House3();
        }
        if (clazz == StructureVillagePieces.Well.class)
        {
            return new StructureVillagePieces.Well();
        }

        return null;
    }

    @Nullable
    public static StructureStart getStructureStart(NBTTagCompound tagCompound, World worldIn)
    {
        StructureStart structurestart = null;

        try
        {
            Class <? extends StructureStart > oclass = (Class)startNameToClassMap.get(tagCompound.getString("id"));

            if (oclass != null)
            {
                structurestart = createStructureStart(oclass);
            }
        }
        catch (Exception exception)
        {
            LOGGER.warn("Failed Start with id {}", new Object[] {tagCompound.getString("id")});
            exception.printStackTrace();
        }

        if (structurestart != null)
        {
            structurestart.readStructureComponentsFromNBT(worldIn, tagCompound);
        }
        else
        {
            LOGGER.warn("Skipping Structure with id {}", new Object[] {tagCompound.getString("id")});
        }

        return structurestart;
    }

    public static StructureComponent getStructureComponent(NBTTagCompound tagCompound, World worldIn)
    {
        StructureComponent structurecomponent = null;

        try
        {
            Class <? extends StructureComponent > oclass = (Class)componentNameToClassMap.get(tagCompound.getString("id"));

            if (oclass != null)
            {
                structurecomponent = createStructureComponent(oclass);
            }
        }
        catch (Exception exception)
        {
            LOGGER.warn("Failed Piece with id {}", new Object[] {tagCompound.getString("id")});
            exception.printStackTrace();
        }

        if (structurecomponent != null)
        {
            structurecomponent.readStructureBaseNBT(worldIn, tagCompound);
        }
        else
        {
            LOGGER.warn("Skipping Piece with id {}", new Object[] {tagCompound.getString("id")});
        }

        return structurecomponent;
    }

    static
    {
        registerStructure(StructureMineshaftStart.class, "Mineshaft");
        registerStructure(MapGenVillage.Start.class, "Village");
        registerStructure(MapGenNetherBridge.Start.class, "Fortress");
        registerStructure(MapGenStronghold.Start.class, "Stronghold");
        registerStructure(MapGenScatteredFeature.Start.class, "Temple");
        registerStructure(StructureOceanMonument.StartMonument.class, "Monument");
        registerStructure(MapGenEndCity.Start.class, "EndCity");
        StructureMineshaftPieces.registerStructurePieces();
        StructureVillagePieces.registerVillagePieces();
        StructureNetherBridgePieces.registerNetherFortressPieces();
        StructureStrongholdPieces.registerStrongholdPieces();
        ComponentScatteredFeaturePieces.registerScatteredFeaturePieces();
        StructureOceanMonumentPieces.registerOceanMonumentPieces();
        StructureEndCityPieces.registerPieces();
    }
}
