package net.minecraft.network;

import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import net.minecraft.server.MinecraftServer;

/**
 * Eaglercraft: the legacy ping handler is a netty inbound handler in vanilla. The browser
 * server does not accept sockets, so this keeps only the ping response constants.
 */
public class LegacyPingHandler
{
    private static final Logger LOGGER = LogManager.getLogger();
    private final NetworkSystem networkSystem;

    public LegacyPingHandler(NetworkSystem networkSystemIn)
    {
        this.networkSystem = networkSystemIn;
    }

    public MinecraftServer getServer()
    {
        return this.networkSystem.getServer();
    }

    public static String createLegacyPingResponse(MinecraftServer server)
    {
        String s = "\u00a71\u0000" + 127 + "\u0000" + server.getMinecraftVersion() + "\u0000" + server.getMOTD() + "\u0000" + server.getCurrentPlayerCount() + "\u0000" + server.getMaxPlayers();
        LOGGER.debug("Legacy ping response: {}", new Object[] {s});
        return s;
    }
}
