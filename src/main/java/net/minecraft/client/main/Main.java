package net.minecraft.client.main;

import com.mojang.authlib.properties.PropertyMap;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;

/**
 * Eaglercraft: browser entry point. The desktop option parser, proxy and shutdown hook
 * cannot be linked for the browser targets, so the configuration is built directly.
 */
public class Main
{
    /** Eaglercraft: entry point used by the browser client launcher. */
    public static void appMain()
    {
        main(new String[0]);
    }

    public static void main(String[] p_main_0_)
    {
        File file1 = new File(".");
        PropertyMap propertymap = new PropertyMap();
        PropertyMap propertymap1 = new PropertyMap();
        Session session = new Session("Player" + Minecraft.getSystemTime() % 1000L, "Player", "0", "legacy");
        GameConfiguration gameconfiguration = new GameConfiguration(
            new GameConfiguration.UserInformation(session, propertymap, propertymap1),
            new GameConfiguration.DisplayInformation(854, 480, false, false),
            new GameConfiguration.FolderInformation(file1, new File(file1, "resourcepacks/"), new File(file1, "assets/"), "1.10"),
            new GameConfiguration.GameInformation(false, "1.10", "release"),
            new GameConfiguration.ServerInformation((String)null, 25565));
        (new Minecraft(gameconfiguration)).run();
    }
}
