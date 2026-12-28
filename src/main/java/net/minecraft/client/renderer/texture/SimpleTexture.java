package net.minecraft.client.renderer.texture;

import net.lax1dude.eaglercraft.v1_8.opengl.ImageData;

import java.io.Closeable;
import java.io.IOException;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class SimpleTexture extends AbstractTexture
{
    private static final Logger LOG = LogManager.getLogger();
    protected final ResourceLocation textureLocation;

    public SimpleTexture(ResourceLocation textureResourceLocation)
    {
        this.textureLocation = textureResourceLocation;
    }

    public void loadTexture(IResourceManager resourceManager) throws IOException
    {
        this.deleteGlTexture();
        IResource iresource = null;

        try
        {
            iresource = resourceManager.getResource(this.textureLocation);
            ImageData bufferedimage = TextureUtil.readImageData(iresource.getInputStream());
            boolean flag = false;
            boolean flag1 = false;

            if (iresource.hasMetadata())
            {
                try
                {
                    TextureMetadataSection texturemetadatasection = (TextureMetadataSection)iresource.getMetadata("texture");

                    if (texturemetadatasection != null)
                    {
                        flag = texturemetadatasection.getTextureBlur();
                        flag1 = texturemetadatasection.getTextureClamp();
                    }
                }
                catch (RuntimeException runtimeexception)
                {
                    LOG.warn("Failed reading metadata of: {}", new Object[] {this.textureLocation, runtimeexception});
                }
            }

            int p0 = bufferedimage != null && bufferedimage.pixels.length > 0 ? bufferedimage.pixels[0] : 0;
            int pm = bufferedimage != null && bufferedimage.pixels.length > 0 ? bufferedimage.pixels[bufferedimage.pixels.length / 2] : 0;
            LOG.info("[SkinDiag] SimpleTexture {} size={}x{} p0={} pmid={}",
                    new Object[] { this.textureLocation,
                            Integer.valueOf(bufferedimage != null ? bufferedimage.width : -1),
                            Integer.valueOf(bufferedimage != null ? bufferedimage.height : -1),
                            Integer.toHexString(p0), Integer.toHexString(pm) });
            TextureUtil.uploadTextureImageAllocate(this.getGlTextureId(), bufferedimage, flag, flag1);
        }
        finally
        {
            IOUtils.closeQuietly((Closeable)iresource);
        }
    }
}
