package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import java.util.Map;

/**
 * Eaglercraft: replacement for authlib's MinecraftSessionService. The authlib interface
 * embeds java.net.InetAddress (hasJoinedServer) and cannot be linked for the browser targets.
 */
public interface ISessionService
{
    GameProfile fillProfileProperties(GameProfile profile, boolean requireSecure);

    void joinServer(GameProfile profile, String authenticationToken, String serverId);

    Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> getTextures(GameProfile profile, boolean requireSecure);

    GameProfile hasJoinedServer(GameProfile profile, String serverId);
}
