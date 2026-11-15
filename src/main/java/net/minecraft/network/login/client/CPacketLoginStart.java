package net.minecraft.network.login.client;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginServer;

public class CPacketLoginStart implements Packet<INetHandlerLoginServer>
{
    private GameProfile profile;

    public CPacketLoginStart()
    {
    }

    public CPacketLoginStart(GameProfile profileIn)
    {
        this.profile = profileIn;
    }

    /* Eaglercraft additions: the integrated/LAN login carries the client's skin and
     * cape data, its handshake protocol data and the client brand UUID. */
    private byte[] skinPacket;
    private byte[] capePacket;
    private byte[] handshakeProtocolData;
    private net.lax1dude.eaglercraft.v1_8.EaglercraftUUID clientBrandUUID;

    public CPacketLoginStart(GameProfile profileIn, byte[] skinPacketIn, byte[] capePacketIn,
            byte[] handshakeProtocolDataIn, net.lax1dude.eaglercraft.v1_8.EaglercraftUUID clientBrandUUIDIn)
    {
        this.profile = profileIn;
        this.skinPacket = skinPacketIn;
        this.capePacket = capePacketIn;
        this.handshakeProtocolData = handshakeProtocolDataIn;
        this.clientBrandUUID = clientBrandUUIDIn;
    }

    public byte[] getSkinPacket()
    {
        return this.skinPacket;
    }

    public byte[] getCapePacket()
    {
        return this.capePacket;
    }

    public byte[] getHandshakeProtocolData()
    {
        return this.handshakeProtocolData;
    }

    public net.lax1dude.eaglercraft.v1_8.EaglercraftUUID getClientBrandUUID()
    {
        return this.clientBrandUUID;
    }

    /**
     * Reads the raw packet data from the data stream.
     */
    public void readPacketData(PacketBuffer buf) throws IOException
    {
        this.profile = new GameProfile((UUID)null, buf.readStringFromBuffer(16));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    public void writePacketData(PacketBuffer buf) throws IOException
    {
        buf.writeString(this.profile.getName());
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void processPacket(INetHandlerLoginServer handler)
    {
        handler.processLoginStart(this);
    }

    public GameProfile getProfile()
    {
        return this.profile;
    }
}
