package net.minecraft.client.renderer.texture;

import java.io.Closeable;
import java.io.IOException;
import java.util.List;
import net.lax1dude.eaglercraft.v1_8.opengl.ImageData;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.io.IOUtils;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class LayeredColorMaskTexture extends AbstractTexture
{
    /** Access to the Logger, for all your logging needs. */
    private static final Logger LOG = LogManager.getLogger();

    /** The location of the texture. */
    private final ResourceLocation textureLocation;
    private final List<String> listTextures;
    private final List<EnumDyeColor> listDyeColors;

    public LayeredColorMaskTexture(ResourceLocation textureLocationIn, List<String> p_i46101_2_, List<EnumDyeColor> p_i46101_3_)
    {
        this.textureLocation = textureLocationIn;
        this.listTextures = p_i46101_2_;
        this.listDyeColors = p_i46101_3_;
    }

    public void loadTexture(IResourceManager resourceManager) throws IOException
    {
        this.deleteGlTexture();
        IResource iresource = null;
        ImageData base = null;

        try
        {
            iresource = resourceManager.getResource(this.textureLocation);
            ImageData source = TextureUtil.readImageData(iresource.getInputStream());
            base = new ImageData(source.width, source.height, true);

            for (int j = 0; j < 17 && j < this.listTextures.size() && j < this.listDyeColors.size(); ++j)
            {
                IResource iresource1 = null;

                try
                {
                    String s = (String)this.listTextures.get(j);
                    MapColor mapcolor = ((EnumDyeColor)this.listDyeColors.get(j)).getMapColor();

                    if (s != null)
                    {
                        iresource1 = resourceManager.getResource(new ResourceLocation(s));
                        ImageData mask = TextureUtil.readImageData(iresource1.getInputStream());

                        if (mask.width == source.width && mask.height == source.height)
                        {
                            for (int k = 0; k < mask.height; ++k)
                            {
                                for (int l = 0; l < mask.width; ++l)
                                {
                                    int i1 = mask.pixels[k * mask.width + l];

                                    if ((i1 & -16777216) != 0)
                                    {
                                        int j1 = (i1 & 16711680) << 8 & -16777216;
                                        int k1 = source.pixels[k * source.width + l];
                                        int l1 = MathHelper.multiplyColor(k1, mapcolor.colorValue) & 16777215;
                                        base.pixels[k * base.width + l] = j1 | l1;
                                    }
                                }
                            }
                        }
                    }
                }
                finally
                {
                    IOUtils.closeQuietly((Closeable)iresource1);
                }
            }
        }
        catch (IOException ioexception)
        {
            LOG.error((String)"Couldn\'t load layered image", (Throwable)ioexception);
            return;
        }
        finally
        {
            IOUtils.closeQuietly((Closeable)iresource);
        }

        if (base != null)
        {
            TextureUtil.uploadTextureImage(this.getGlTextureId(), base);
        }
    }
}
