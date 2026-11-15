"""Mechanical 1.8 -> 1.10 class renames for Eaglercraft glue + OptiFine sources."""
import os, re

ROOT = 'src/main/java'
TARGETS = ('net/lax1dude/', 'net/optifine/', 'net/minecraft/network/')

RENAMES = [
    ('net.minecraft.util.MathHelper', 'net.minecraft.util.math.MathHelper'),
    ('net.minecraft.util.BlockPos', 'net.minecraft.util.math.BlockPos'),
    ('net.minecraft.util.AxisAlignedBB', 'net.minecraft.util.math.AxisAlignedBB'),
    ('net.minecraft.util.Vec3', 'net.minecraft.util.math.Vec3d'),
    ('net.minecraft.util.MovingObjectPosition', 'net.minecraft.util.math.RayTraceResult'),
    ('net.minecraft.util.EnumWorldBlockLayer', 'net.minecraft.util.BlockRenderLayer'),
    ('net.minecraft.util.ChatComponentScore', 'net.minecraft.util.text.TextComponentScore'),
    ('net.minecraft.util.ChatComponentSelector', 'net.minecraft.util.text.TextComponentSelector'),
    ('net.minecraft.util.ChatComponentStyle', 'net.minecraft.util.text.TextComponentBase'),
    ('net.minecraft.util.ChatComponentText', 'net.minecraft.util.text.TextComponentString'),
    ('net.minecraft.util.ChatComponentTranslation', 'net.minecraft.util.text.TextComponentTranslation'),
    ('net.minecraft.util.ChatStyle', 'net.minecraft.util.text.Style'),
    ('net.minecraft.util.IChatComponent', 'net.minecraft.util.text.ITextComponent'),
    ('net.minecraft.util.EnumChatFormatting', 'net.minecraft.util.text.TextFormatting'),
    ('net.minecraft.event.HoverEvent', 'net.minecraft.util.text.event.HoverEvent'),
    ('net.minecraft.event.ClickEvent', 'net.minecraft.util.text.event.ClickEvent'),
    ('net.minecraft.client.particle.EntityFX', 'net.minecraft.client.particle.Particle'),
    ('net.minecraft.client.particle.EffectRenderer', 'net.minecraft.client.particle.ParticleManager'),
    ('net.minecraft.client.audio.SoundCategory', 'net.minecraft.util.SoundCategory'),
    ('net.minecraft.client.audio.SoundEventAccessorComposite', 'net.minecraft.client.audio.SoundEventAccessor'),
    ('net.minecraft.world.biome.BiomeGenBase', 'net.minecraft.world.biome.Biome'),
    ('net.minecraft.world.ChunkCoordIntPair', 'net.minecraft.util.math.ChunkPos'),
    ('net.minecraft.world.WorldSettings.GameType', 'net.minecraft.world.GameType'),
    ('net.minecraft.client.renderer.entity.RenderItem', 'net.minecraft.client.renderer.RenderItem'),
    ('net.minecraft.server.management.ServerConfigurationManager', 'net.minecraft.server.management.PlayerList'),
    ('net.minecraft.network.login.client.C00PacketLoginStart', 'net.minecraft.network.login.client.CPacketLoginStart'),
    ('net.minecraft.network.login.server.S00PacketDisconnect', 'net.minecraft.network.login.server.SPacketDisconnect'),
    ('net.minecraft.network.login.server.S01PacketEncryptionRequest', 'net.minecraft.network.login.server.SPacketEncryptionRequest'),
    ('net.minecraft.network.login.server.S02PacketLoginSuccess', 'net.minecraft.network.login.server.SPacketLoginSuccess'),
    ('net.minecraft.network.login.server.S03PacketEnableCompression', 'net.minecraft.network.login.server.SPacketEnableCompression'),
    ('net.minecraft.network.play.client.C17PacketCustomPayload', 'net.minecraft.network.play.client.CPacketCustomPayload'),
]

PREFIX_RENAMES = [
    ('net.minecraft.client.resources.model.', 'net.minecraft.client.renderer.block.model.'),
]


def simple(name):
    return name.rsplit('.', 1)[1]


def main():
    changed = 0
    for dirpath, _, files in os.walk(ROOT):
        for f in files:
            if not f.endswith('.java'):
                continue
            path = os.path.join(dirpath, f)
            rel = os.path.relpath(path, ROOT).replace(os.sep, '/')
            if not rel.startswith(TARGETS):
                continue
            txt = open(path, encoding='utf-8', errors='replace').read()
            orig = txt
            for old, new in PREFIX_RENAMES:
                txt = txt.replace('import ' + old, 'import ' + new)
                txt = txt.replace(' ' + old, ' ' + new)
            for old, new in RENAMES:
                if old not in txt:
                    continue
                had_import = ('import %s;' % old) in txt
                txt = txt.replace(old, new)
                if had_import:
                    txt = re.sub(r'\b%s\b' % re.escape(simple(old)), simple(new), txt)
            if txt != orig:
                open(path, 'w', encoding='utf-8', newline='').write(txt)
                changed += 1
    print('rewrote', changed, 'files')


if __name__ == '__main__':
    main()
