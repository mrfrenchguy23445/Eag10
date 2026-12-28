package net.minecraft.client.network;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.google.common.collect.Lists;

import net.lax1dude.eaglercraft.v1_8.internal.IServerQuery;
import net.lax1dude.eaglercraft.v1_8.internal.QueryResponse;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import net.lax1dude.eaglercraft.v1_8.socket.AddressResolver;
import net.lax1dude.eaglercraft.v1_8.socket.ServerQueryDispatch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.text.TextFormatting;

public class ServerPinger
{
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<PendingQuery> pendingQueries = Collections.<PendingQuery>synchronizedList(Lists.<PendingQuery>newArrayList());

    private static class PendingQuery {
        final ServerData server;
        final IServerQuery query;
        final long start;
        boolean hasPing;

        PendingQuery(ServerData server, IServerQuery query) {
            this.server = server;
            this.query = query;
            this.start = Minecraft.getSystemTime();
        }
    }

    public void ping(final ServerData server)
    {
        server.serverMOTD = "Pinging...";
        server.pingToServer = -1L;
        server.playerList = null;

        try {
            String uri = AddressResolver.resolveURI(server.serverIP);
            IServerQuery query = ServerQueryDispatch.sendServerQuery(uri, "motd");
            if (query == null) {
                server.serverMOTD = TextFormatting.DARK_RED + "Can't connect to server.";
                server.populationInfo = "";
                return;
            }
            this.pendingQueries.add(new PendingQuery(server, query));
        } catch (Throwable t) {
            LOGGER.error("Could not ping {}: {}", server.serverIP, t.toString());
            server.serverMOTD = TextFormatting.DARK_RED + "Can't connect to server.";
            server.populationInfo = "";
        }
    }

    public void pingPendingNetworks()
    {
        synchronized (this.pendingQueries)
        {
            Iterator<PendingQuery> iterator = this.pendingQueries.iterator();
            while (iterator.hasNext())
            {
                PendingQuery pending = iterator.next();
                IServerQuery query = pending.query;
                ServerData server = pending.server;
                try {
                    query.update();

                    if (query.responsesAvailable() > 0) {
                        QueryResponse resp = query.getResponse();
                        pending.hasPing = true;
                        server.pingToServer = resp.ping > 0 ? resp.ping : (Minecraft.getSystemTime() - pending.start);

                        JSONObject data = resp.isResponseJSON() ? resp.getResponseJSON() : null;
                        String motd = null;
                        int online = -1;
                        int max = -1;

                        if (data != null) {
                            motd = readMotd(data);
                            online = readInt(data, "online", readInt(data, "players", -1));
                            max = readInt(data, "max", -1);
                            server.playerList = readPlayerList(data);
                        }

                        if (motd == null) {
                            motd = resp.serverName;
                        }
                        server.serverMOTD = motd == null ? "" : motd;
                        server.gameVersion = resp.serverVersion != null ? resp.serverVersion : "Eaglercraft";
                        server.version = 210;

                        if (online >= 0 && max >= 0) {
                            server.populationInfo = TextFormatting.GRAY + "" + online + "" + TextFormatting.DARK_GRAY + "/" + TextFormatting.GRAY + max;
                        } else {
                            server.populationInfo = "";
                        }

                        query.close();
                        iterator.remove();
                        continue;
                    }

                    if (!query.isOpen()) {
                        if (!pending.hasPing) {
                            server.serverMOTD = TextFormatting.DARK_RED + "Can't connect to server.";
                            server.populationInfo = "";
                        }
                        query.close();
                        iterator.remove();
                        continue;
                    }

                    if (Minecraft.getSystemTime() - pending.start > 10000L) {
                        if (!pending.hasPing) {
                            server.serverMOTD = TextFormatting.DARK_RED + "Can't connect to server.";
                            server.populationInfo = "";
                        }
                        query.close();
                        iterator.remove();
                    }
                } catch (Throwable t) {
                    LOGGER.error("Error pinging {}: {}", server.serverIP, t.toString());
                    server.serverMOTD = TextFormatting.DARK_RED + "Can't connect to server.";
                    server.populationInfo = "";
                    try { query.close(); } catch (Throwable t2) {}
                    iterator.remove();
                }
            }
        }
    }

    private static String readMotd(JSONObject data) {
        Object motd = data.opt("motd");
        if (motd instanceof JSONArray) {
            JSONArray arr = (JSONArray) motd;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < arr.length(); ++i) {
                if (i > 0) sb.append("\n");
                sb.append(String.valueOf(arr.get(i)));
            }
            return sb.toString();
        }
        if (motd instanceof String) {
            return (String) motd;
        }
        String s = data.optString("motd", null);
        return s;
    }

    private static int readInt(JSONObject data, String key, int def) {
        if (!data.has(key)) return def;
        try {
            return data.getInt(key);
        } catch (Throwable t) {
            return def;
        }
    }

    private static String readPlayerList(JSONObject data) {
        Object o = data.opt("player_list");
        if (!(o instanceof JSONArray)) o = data.opt("players_list");
        if (!(o instanceof JSONArray)) o = data.opt("onlinePlayers");
        if (o instanceof JSONArray) {
            JSONArray arr = (JSONArray) o;
            StringBuilder sb = new StringBuilder();
            for (int i = 0, n = Math.min(arr.length(), 12); i < n; ++i) {
                if (sb.length() > 0) sb.append("\n");
                Object v = arr.get(i);
                if (v instanceof JSONObject) {
                    sb.append(((JSONObject) v).optString("name", "?"));
                } else {
                    sb.append(String.valueOf(v));
                }
            }
            if (arr.length() > 12) {
                sb.append("\n... and ").append(arr.length() - 12).append(" more ...");
            }
            return sb.toString();
        }
        return null;
    }

    public void clearPendingNetworks()
    {
        synchronized (this.pendingQueries)
        {
            Iterator<PendingQuery> iterator = this.pendingQueries.iterator();
            while (iterator.hasNext())
            {
                PendingQuery pending = iterator.next();
                try {
                    pending.query.close();
                } catch (Throwable t) {
                }
                iterator.remove();
            }
        }
    }
}
