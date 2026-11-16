package net.minecraft.client.renderer;

import net.lax1dude.eaglercraft.v1_8.opengl.ImageData;

/**
 * Eaglercraft: the vanilla implementation relies on java.awt, this version works on ImageData.
 */
public class ImageBufferDownload implements IImageBuffer
{
    private int[] imageData;
    private int imageWidth;
    private int imageHeight;

    public ImageData parseUserSkin(ImageData image)
    {
        if (image == null)
        {
            return null;
        }
        else
        {
            this.imageWidth = 64;
            this.imageHeight = 64;
            ImageData dst = new ImageData(this.imageWidth, this.imageHeight, true);
            blit(image, dst, 0, 0, 64, 64, 0, 0, image.width, image.height);
            boolean flag = image.height == 32;

            if (flag)
            {
                fill(dst, 0, 32, 64, 64);
                blit(dst, dst, 24, 48, 20, 52, 4, 16, 8, 20);
                blit(dst, dst, 28, 48, 24, 52, 8, 16, 12, 20);
                blit(dst, dst, 20, 52, 16, 64, 8, 20, 12, 32);
                blit(dst, dst, 24, 52, 20, 64, 4, 20, 8, 32);
                blit(dst, dst, 28, 52, 24, 64, 0, 20, 4, 32);
                blit(dst, dst, 32, 52, 28, 64, 12, 20, 16, 32);
                blit(dst, dst, 40, 48, 36, 52, 44, 16, 48, 20);
                blit(dst, dst, 44, 48, 40, 52, 48, 16, 52, 20);
                blit(dst, dst, 36, 52, 32, 64, 48, 20, 52, 32);
                blit(dst, dst, 40, 52, 36, 64, 44, 20, 48, 32);
                blit(dst, dst, 44, 52, 40, 64, 40, 20, 44, 32);
                blit(dst, dst, 48, 52, 44, 64, 52, 20, 56, 32);
            }

            this.imageData = dst.pixels;
            this.setAreaOpaque(0, 0, 32, 16);

            if (flag)
            {
                this.func_189559_a(32, 0, 64, 32);
            }

            this.setAreaOpaque(0, 16, 64, 32);
            this.setAreaOpaque(16, 48, 48, 64);
            return dst;
        }
    }

    public void skinAvailable()
    {
    }

    /**
     * Nearest neighbour copy, the equivalent of Graphics.drawImage with a source and destination rectangle
     */
    private static void blit(ImageData src, ImageData dst, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2)
    {
        int dw = dx2 - dx1;
        int dh = dy2 - dy1;
        int sw = sx2 - sx1;
        int sh = sy2 - sy1;

        if (dw <= 0 || dh <= 0 || sw <= 0 || sh <= 0)
        {
            return;
        }

        for (int y = 0; y < dh; ++y)
        {
            int sy = sy1 + y * sh / dh;

            if (sy < 0 || sy >= src.height)
            {
                continue;
            }

            for (int x = 0; x < dw; ++x)
            {
                int sx = sx1 + x * sw / dw;
                int dx = dx1 + x;
                int dy = dy1 + y;

                if (sx >= 0 && sx < src.width && dx >= 0 && dx < dst.width && dy >= 0 && dy < dst.height)
                {
                    dst.pixels[dy * dst.width + dx] = src.pixels[sy * src.width + sx];
                }
            }
        }
    }

    private static void fill(ImageData img, int x1, int y1, int x2, int y2)
    {
        for (int y = y1; y < y2; ++y)
        {
            for (int x = x1; x < x2; ++x)
            {
                img.pixels[y * img.width + x] = 0;
            }
        }
    }

    private void func_189559_a(int p_189559_1_, int p_189559_2_, int p_189559_3_, int p_189559_4_)
    {
        for (int i = p_189559_1_; i < p_189559_3_; ++i)
        {
            for (int j = p_189559_2_; j < p_189559_4_; ++j)
            {
                int k = this.imageData[i + j * this.imageWidth];

                if ((k >> 24 & 255) < 128)
                {
                    return;
                }
            }
        }

        for (int l = p_189559_1_; l < p_189559_3_; ++l)
        {
            for (int i1 = p_189559_2_; i1 < p_189559_4_; ++i1)
            {
                this.imageData[l + i1 * this.imageWidth] &= 16777215;
            }
        }
    }

    /**
     * Makes the given area of the image opaque
     */
    private void setAreaOpaque(int x, int y, int width, int height)
    {
        for (int i = x; i < width; ++i)
        {
            for (int j = y; j < height; ++j)
            {
                this.imageData[i + j * this.imageWidth] |= -16777216;
            }
        }
    }
}
