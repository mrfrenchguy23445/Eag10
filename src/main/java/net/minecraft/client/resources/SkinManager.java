package net.minecraft.client.resources;

import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.network.ISessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

/**
 * Eaglercraft: skins are provided by the Eaglercraft profile system, so this manager only
 * tracks profile textures. The guava caches, thread pools and HTTP downloads of the vanilla
 * implementation cannot be linked for the browser targets.
 */
public class SkinManager
{
    private static final Map<GameProfile, Map<Type, MinecraftProfileTexture>> SKIN_CACHE = new HashMap<GameProfile, Map<Type, MinecraftProfileTexture>>();

    private final TextureManager textureManager;
    private final File skinCacheDir;
    private final ISessionService sessionService;

    public SkinManager(TextureManager textureManagerInstance, File skinCacheDirectory, ISessionService sessionService)
    {
        this.textureManager = textureManagerInstance;
        this.skinCacheDir = skinCacheDirectory;
        this.sessionService = sessionService;
    }

    /**
     * Used in the Skull renderer to fetch a skin.
     */
    public ResourceLocation loadSkin(MinecraftProfileTexture profileTexture, Type textureType)
    {
        return this.loadSkin(profileTexture, textureType, (SkinManager.SkinAvailableCallback)null);
    }

    /**
     * Eaglercraft: no remote skin download, the texture location is handed back immediately.
     */
    public ResourceLocation loadSkin(final MinecraftProfileTexture profileTexture, final Type textureType, @Nullable final SkinManager.SkinAvailableCallback skinAvailableCallback)
    {
        final ResourceLocation resourcelocation = new ResourceLocation("skins/" + profileTexture.getHash());

        if (skinAvailableCallback != null)
        {
            skinAvailableCallback.skinAvailable(textureType, resourcelocation, profileTexture);
        }

        return resourcelocation;
    }

    /**
     * Eaglercraft: runs inline, the browser has no worker threads for texture loading.
     */
    public void loadProfileTextures(final GameProfile profile, final SkinManager.SkinAvailableCallback skinAvailableCallback, final boolean requireSecure)
    {
        final Map<Type, MinecraftProfileTexture> map = Maps.<Type, MinecraftProfileTexture>newHashMap();

        try
        {
            map.putAll(this.sessionService.getTextures(profile, requireSecure));
        }
        catch (InsecureTextureException insecuretextureexception)
        {
            ;
        }

        if (map.isEmpty() && profile.getId() != null && profile.getId().equals(Minecraft.getMinecraft().getSession().getProfile().getId()))
        {
            profile.getProperties().clear();
            profile.getProperties().putAll(Minecraft.getMinecraft().getProfileProperties());

            try
            {
                map.putAll(this.sessionService.getTextures(profile, false));
            }
            catch (InsecureTextureException insecuretextureexception1)
            {
                ;
            }
        }

        SKIN_CACHE.put(profile, map);

        if (map.containsKey(Type.SKIN))
        {
            this.loadSkin((MinecraftProfileTexture)map.get(Type.SKIN), Type.SKIN, skinAvailableCallback);
        }

        if (map.containsKey(Type.CAPE))
        {
            this.loadSkin((MinecraftProfileTexture)map.get(Type.CAPE), Type.CAPE, skinAvailableCallback);
        }
    }

    public Map<Type, MinecraftProfileTexture> loadSkinFromCache(GameProfile profile)
    {
        Map<Type, MinecraftProfileTexture> map = SKIN_CACHE.get(profile);

        if (map == null)
        {
            map = Maps.<Type, MinecraftProfileTexture>newHashMap();

            try
            {
                map.putAll(this.sessionService.getTextures(profile, false));
            }
            catch (InsecureTextureException insecuretextureexception)
            {
                ;
            }

            SKIN_CACHE.put(profile, map);
        }

        return map;
    }

    public interface SkinAvailableCallback
    {
        void skinAvailable(Type typeIn, ResourceLocation location, MinecraftProfileTexture profileTexture);
    }
}
