package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import java.io.Closeable;
import java.io.IOException;
import java.util.List;
import net.lax1dude.eaglercraft.v1_8.opengl.ImageData;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class LayeredTexture extends AbstractTexture
{
    private static final Logger LOGGER = LogManager.getLogger();
    public final List<String> layeredTextureNames;

    public LayeredTexture(String... textureNames)
    {
        this.layeredTextureNames = Lists.newArrayList(textureNames);
    }

    public void loadTexture(IResourceManager resourceManager) throws IOException
    {
        this.deleteGlTexture();
        ImageData layered = null;

        for (String s : this.layeredTextureNames)
        {
            IResource iresource = null;

            try
            {
                if (s != null)
                {
                    iresource = resourceManager.getResource(new ResourceLocation(s));
                    ImageData layer = TextureUtil.readImageData(iresource.getInputStream());

                    if (layered == null)
                    {
                        layered = new ImageData(layer.width, layer.height, true);
                    }

                    layered.drawLayer(layer, 0, 0, layer.width, layer.height, 0, 0, layer.width, layer.height);
                }

                continue;
            }
            catch (IOException ioexception)
            {
                LOGGER.error((String)"Couldn\'t load layered image", (Throwable)ioexception);
            }
            finally
            {
                IOUtils.closeQuietly((Closeable)iresource);
            }

            return;
        }

        if (layered != null)
        {
            TextureUtil.uploadTextureImage(this.getGlTextureId(), layered);
        }
    }
}
