package net.minecraft.client.network;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.multiplayer.ThreadLanServerPing;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class LanServerDetector
{
    private static final AtomicInteger ATOMIC_COUNTER = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();

    public static class LanServerList
    {
        private final List<LanServerInfo> listOfLanServers = Lists.<LanServerInfo>newArrayList();
        boolean wasUpdated;

        public synchronized boolean getWasUpdated()
        {
            return this.wasUpdated;
        }

        public synchronized void setWasNotUpdated()
        {
            this.wasUpdated = false;
        }

        public synchronized List<LanServerInfo> getLanServers()
        {
            return Collections.<LanServerInfo>unmodifiableList(this.listOfLanServers);
        }

        public synchronized void addServer(String pingResponse)
        {
            String s = ThreadLanServerPing.getMotdFromPingResponse(pingResponse);
            String s1 = ThreadLanServerPing.getAdFromPingResponse(pingResponse);

            if (s1 != null)
            {
                // Eaglercraft: address comes from the ping response itself
                boolean flag = false;

                for (LanServerInfo lanserverinfo : this.listOfLanServers)
                {
                    if (lanserverinfo.getServerIpPort().equals(s1))
                    {
                        lanserverinfo.updateLastSeen();
                        flag = true;
                        break;
                    }
                }

                if (!flag)
                {
                    this.listOfLanServers.add(new LanServerInfo(s, s1));
                    this.wasUpdated = true;
                }
            }
        }
    }

    public static class ThreadLanServerFind extends Thread
    {
        private final LanServerDetector.LanServerList localServerList;

        public ThreadLanServerFind(LanServerDetector.LanServerList list) throws IOException
        {
            super("LanServerDetector");
            this.localServerList = list;
            this.setDaemon(true);
            // Eaglercraft: LAN discovery uses the Eaglercraft LAN protocol, not UDP multicast
        }

        public void run()
        {
        }
    }
}
