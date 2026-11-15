package net.minecraft.client.renderer.block.model;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

public interface IBakedModel
{
    List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand);

    /* 1.8 accessors used by the Eaglercraft/OptiFine code */
    default List<BakedQuad> getFaceQuads(EnumFacing side)
    {
        return this.getQuads((IBlockState)null, side, 0L);
    }

    default List<BakedQuad> getGeneralQuads()
    {
        return this.getQuads((IBlockState)null, (EnumFacing)null, 0L);
    }

    boolean isAmbientOcclusion();

    boolean isGui3d();

    boolean isBuiltInRenderer();

    TextureAtlasSprite getParticleTexture();

    ItemCameraTransforms getItemCameraTransforms();

    ItemOverrideList getOverrides();
}
