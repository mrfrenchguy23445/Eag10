package net.minecraft.network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import net.minecraft.server.MinecraftServer;

/**
 * Eaglercraft: the vanilla NetworkSystem opens netty sockets for a dedicated server, which the
 * browser cannot do. The integrated server is served by the Eaglercraft worker instead.
 */
public class NetworkSystem
{
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer mcServer;
    public volatile boolean isAlive;

    public NetworkSystem(MinecraftServer server)
    {
        this.mcServer = server;
        this.isAlive = true;
    }

    public void addLanEndpoint(InetAddress address, int port) throws IOException
    {
        LOGGER.warn("LAN endpoints are not available in the browser");
    }

    public SocketAddress addLocalEndpoint()
    {
        return null;
    }

    public void terminateEndpoints()
    {
        this.isAlive = false;
    }

    public void networkTick()
    {
    }

    public MinecraftServer getServer()
    {
        return this.mcServer;
    }
}
