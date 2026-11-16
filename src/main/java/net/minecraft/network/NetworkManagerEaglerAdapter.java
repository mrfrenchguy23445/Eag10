package net.minecraft.network;

import net.minecraft.util.EaglerCrypto;

import java.io.IOException;
import java.net.SocketAddress;

import net.lax1dude.eaglercraft.v1_8.internal.EnumEaglerConnectionState;
import net.lax1dude.eaglercraft.v1_8.socket.EaglercraftNetworkManager;
import net.minecraft.util.text.ITextComponent;

/**
 * Eaglercraft: presents a vanilla netty {@link NetworkManager} through the
 * {@link EaglercraftNetworkManager} API so login handlers can accept both.
 */
public class NetworkManagerEaglerAdapter extends EaglercraftNetworkManager
{
    private final NetworkManager delegate;

    public NetworkManagerEaglerAdapter(NetworkManager delegate)
    {
        super(String.valueOf(delegate.getRemoteAddress()));
        this.delegate = delegate;
    }

    public NetworkManager getDelegate()
    {
        return this.delegate;
    }

    public void connect()
    {
    }

    public EnumEaglerConnectionState getConnectStatus()
    {
        return this.delegate.isChannelOpen() ? EnumEaglerConnectionState.CONNECTED : EnumEaglerConnectionState.CLOSED;
    }

    public void closeChannel(ITextComponent reason)
    {
        this.delegate.closeChannel(reason);
    }

    public void processReceivedPackets() throws IOException
    {
        this.delegate.processReceivedPackets();
    }

    public void sendPacket(Packet pkt)
    {
        this.delegate.sendPacket(pkt);
    }

    public boolean checkDisconnected()
    {
        return !this.delegate.isChannelOpen();
    }

    public void injectRawFrame(byte[] data)
    {
    }

    public SocketAddress getRemoteAddress()
    {
        return this.delegate.getRemoteAddress();
    }

    public boolean isLocalChannel()
    {
        return this.delegate.isLocalChannel();
    }

    public void setCompressionThreshold(int threshold)
    {
        this.delegate.setCompressionThreshold(threshold);
    }

    public void enableEncryption(EaglerCrypto.SecretKey key)
    {
        this.delegate.enableEncryption(key);
    }
}
