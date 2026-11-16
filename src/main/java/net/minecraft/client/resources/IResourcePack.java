package net.minecraft.client.resources;

import net.lax1dude.eaglercraft.v1_8.opengl.ImageData;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.MetadataSerializer;
import net.minecraft.util.ResourceLocation;

public interface IResourcePack
{
    InputStream getInputStream(ResourceLocation location) throws IOException;

    /**
     * Eaglercraft: index of the files inside this pack, used by the OptiFine scanners.
     */
    default net.lax1dude.eaglercraft.v1_8.minecraft.ResourceIndex getEaglerFileIndex()
    {
        return net.lax1dude.eaglercraft.v1_8.minecraft.ResourceIndex.EMPTY;
    }

    boolean resourceExists(ResourceLocation location);

    Set<String> getResourceDomains();

    <T extends IMetadataSection> T getPackMetadata(MetadataSerializer metadataSerializer, String metadataSectionName) throws IOException;

    ImageData getPackImage() throws IOException;

    String getPackName();
}
