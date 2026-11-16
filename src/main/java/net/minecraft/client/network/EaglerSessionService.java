package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import java.util.HashMap;
import java.util.Map;

/**
 * Eaglercraft: local session service, sessions are authenticated by the Eaglercraft client itself.
 */
public class EaglerSessionService implements ISessionService
{
    public GameProfile fillProfileProperties(GameProfile profile, boolean requireSecure)
    {
        return profile;
    }

    public void joinServer(GameProfile profile, String authenticationToken, String serverId)
    {
    }

    public Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> getTextures(GameProfile profile, boolean requireSecure)
    {
        return new HashMap<MinecraftProfileTexture.Type, MinecraftProfileTexture>();
    }

    public GameProfile hasJoinedServer(GameProfile profile, String serverId)
    {
        return profile;
    }
}
