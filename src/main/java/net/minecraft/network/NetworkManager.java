package net.minecraft.network;

import java.io.IOException;
import java.net.SocketAddress;
import java.util.Queue;
import javax.annotation.Nullable;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import net.lax1dude.eaglercraft.v1_8.socket.EaglercraftNetworkManager;
import net.minecraft.util.EaglerCrypto;
import net.minecraft.util.text.ITextComponent;

/**
 * Eaglercraft: the vanilla netty channel implementation cannot be linked for the browser
 * targets, so this class is a thin netty-free facade over the Eaglercraft connection.
 */
public class NetworkManager
{
    private static final Logger LOGGER = LogManager.getLogger();
    private final EnumPacketDirection direction;
    private final boolean localChannel;

    @Nullable
    private EaglercraftNetworkManager delegate;

    private INetHandler netHandler;
    private EnumConnectionState connectionState = EnumConnectionState.HANDSHAKING;
    private ITextComponent exitMessage;
    private boolean encrypted;
    private boolean channelOpen = true;
    private int compressionThreshold;
    private int debugPacketCounter;

    public NetworkManager(EnumPacketDirection packetDirection)
    {
        this(packetDirection, false);
    }

    public NetworkManager(EnumPacketDirection packetDirection, boolean localChannelIn)
    {
        this.direction = packetDirection;
        this.localChannel = localChannelIn;
    }

    public void setDelegate(@Nullable EaglercraftNetworkManager delegate)
    {
        this.delegate = delegate;
    }

    @Nullable
    public EaglercraftNetworkManager getDelegate()
    {
        return this.delegate;
    }

    public EnumPacketDirection getDirection()
    {
        return this.direction;
    }

    public void setConnectionState(EnumConnectionState newState)
    {
        this.connectionState = newState;

        if (this.delegate != null)
        {
            this.delegate.setConnectionState(newState);
        }
    }

    public EnumConnectionState getConnectionState()
    {
        return this.connectionState;
    }

    public void setNetHandler(INetHandler handler)
    {
        this.netHandler = handler;

        if (this.delegate != null)
        {
            this.delegate.setNetHandler(handler);
        }
    }

    public INetHandler getNetHandler()
    {
        return this.netHandler;
    }

    public void sendPacket(Packet<?> packetIn)
    {
        if (this.delegate != null)
        {
            this.delegate.sendPacket(packetIn);
        }
        else
        {
            LOGGER.debug("Discarding packet {} (no connection)", new Object[] {packetIn.getClass().getSimpleName()});
        }
    }

    public void sendPacket(Packet<?> packetIn, io.netty.util.concurrent.GenericFutureListener<?> listener, io.netty.util.concurrent.GenericFutureListener<?>... listeners)
    {
        this.sendPacket(packetIn);
    }

    public void processReceivedPackets()
    {
        if (this.delegate != null)
        {
            try
            {
                this.delegate.processReceivedPackets();
            }
            catch (IOException ioexception)
            {
                LOGGER.error("Failed to read packets", (Throwable)ioexception);
                this.closeChannel(null);
            }
        }
    }

    public SocketAddress getRemoteAddress()
    {
        return this.delegate != null ? this.delegate.getRemoteAddress() : null;
    }

    public void closeChannel(@Nullable ITextComponent message)
    {
        this.exitMessage = message;
        this.channelOpen = false;

        if (this.delegate != null)
        {
            this.delegate.closeChannel(message);
        }
    }

    public boolean isLocalChannel()
    {
        return this.delegate != null ? this.delegate.isLocalChannel() : this.localChannel;
    }

    public void enableEncryption(EaglerCrypto.SecretKey key)
    {
        this.encrypted = true;

        if (this.delegate != null)
        {
            this.delegate.enableEncryption(key);
        }
    }

    public boolean isEncrypted()
    {
        return this.encrypted;
    }

    public boolean isChannelOpen()
    {
        return this.delegate != null ? this.delegate.isChannelOpen() : this.channelOpen;
    }

    public boolean hasNoChannel()
    {
        return this.delegate == null && !this.channelOpen;
    }

    @Nullable
    public ITextComponent getExitMessage()
    {
        return this.exitMessage;
    }

    public void disableAutoRead()
    {
    }

    public void setCompressionThreshold(int threshold)
    {
        this.compressionThreshold = threshold;

        if (this.delegate != null)
        {
            this.delegate.setCompressionThreshold(threshold);
        }
    }

    public int getCompressionThreshold()
    {
        return this.compressionThreshold;
    }

    public boolean checkDisconnected()
    {
        return !this.isChannelOpen();
    }

    public Queue<Packet<?>> getReceivedPackets()
    {
        return null;
    }

    public static NetworkManager createNetworkManagerAndConnect(java.net.InetAddress address, int serverPort, boolean useNativeTransport)
    {
        throw new UnsupportedOperationException("eag uses eagnw-manager");
    }

    public static NetworkManager provideLocalClient(SocketAddress address)
    {
        throw new UnsupportedOperationException("eag uses eagnw-manager");
    }
}
