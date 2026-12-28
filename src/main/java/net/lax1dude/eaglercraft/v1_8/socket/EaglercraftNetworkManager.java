/*
 * Copyright (c) 2022-2025 lax1dude. All Rights Reserved.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT,
 * INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT
 * NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
 * WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * 
 */

package net.lax1dude.eaglercraft.v1_8.socket;

import net.minecraft.util.EaglerCrypto;

import java.io.IOException;

import net.lax1dude.eaglercraft.v1_8.internal.EnumEaglerConnectionState;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import net.lax1dude.eaglercraft.v1_8.netty.Unpooled;
import net.lax1dude.eaglercraft.v1_8.socket.protocol.handshake.ServerCapabilities;
import net.lax1dude.eaglercraft.v1_8.socket.protocol.message.InjectedMessageController;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.lax1dude.eaglercraft.v1_8.socket.protocol.GamePluginMessageProtocol;
import net.lax1dude.eaglercraft.v1_8.socket.protocol.pkt.GameMessagePacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.ITextComponent;

public abstract class EaglercraftNetworkManager {
	
	protected final String address;
	protected INetHandler nethandler = null;
	protected EnumConnectionState packetState = EnumConnectionState.HANDSHAKING;
	protected final PacketBuffer temporaryBuffer;
	protected int debugPacketCounter = 0;
	
	protected String pluginBrand = null;
	protected String pluginVersion = null;
	protected InjectedMessageController injectedController = null;

	protected ServerCapabilities serverCapabilities = null;
	
	public static final Logger logger = LogManager.getLogger("NetworkManager");

	public EaglercraftNetworkManager(String address) {
		this.address = address;
		this.temporaryBuffer = new PacketBuffer(Unpooled.buffer(0x1FFFF));
	}

	public void setPluginInfo(String pluginBrand, String pluginVersion, ServerCapabilities serverCapabilities) {
		this.pluginBrand = pluginBrand;
		this.pluginVersion = pluginVersion;
		this.serverCapabilities = serverCapabilities;
	}

	public void setLANInfo(int protocolVer) {
		this.pluginBrand = "integrated";
		this.pluginVersion = "v" + protocolVer;
		this.serverCapabilities = ServerCapabilities.getLAN();
	}
	
	public String getPluginBrand() {
		return pluginBrand;
	}
	
	public String getPluginVersion() {
		return pluginVersion;
	}
	
	public ServerCapabilities getServerCapabilities() {
		return serverCapabilities;
	}

	public void setInjectedMessageController(InjectedMessageController controller) {
		injectedController = controller;
	}

	protected GamePluginMessageProtocol eaglerProtocol = GamePluginMessageProtocol.V3;

	public GamePluginMessageProtocol getEaglerMessageProtocol() {
		return eaglerProtocol;
	}

	public void setEaglerMessageProtocol(GamePluginMessageProtocol protocol) {
		eaglerProtocol = protocol;
	}

	public void sendEaglerMessage(GameMessagePacket pkt) {
		if (injectedController != null) {
			injectedController.sendPacket(pkt);
		} else {
			throw new IllegalStateException("Eaglercraft message sent before the message controller was installed!");
		}
	}

	protected void flushEaglerMessages() {
		if (injectedController != null) {
			try {
				injectedController.flush();
			} catch (Throwable t) {
				logger.error("Failed to flush Eagler message queue!");
				logger.error(t);
			}
		}
	}
	

	public abstract void connect();
	
	public abstract EnumEaglerConnectionState getConnectStatus();
	
	public java.net.SocketAddress getRemoteAddress() {
		return null;
	}

	public String getAddress() {
		return address;
	}
	
	public abstract void closeChannel(ITextComponent reason);
	
	public void setConnectionState(EnumConnectionState state) {
		packetState = state;
	}
	
	public abstract void processReceivedPackets() throws IOException;

	public abstract void sendPacket(Packet pkt);
	
	public void setNetHandler(INetHandler nethandler) {
		this.nethandler = nethandler;
	}
	
	public boolean isLocalChannel() {
		return false;
	}
	
	public boolean isChannelOpen() {
		return getConnectStatus() == EnumEaglerConnectionState.CONNECTED;
	}

	public boolean getIsencrypted() {
		return false;
	}

	/** 1.8 name used by vanilla callers. */
	public boolean isEncrypted() {
		return getIsencrypted();
	}

	public void setCompressionTreshold(int compressionTreshold) {
		throw new CompressionNotSupportedException();
	}

	public void setCompressionThreshold(int threshold) {
		this.setCompressionTreshold(threshold);
	}

	/** Eaglercraft transports are already encrypted at the transport layer. */
	public void enableEncryption(EaglerCrypto.SecretKey key) {
	}

	public void disableAutoRead() {
	}

	/**
	 * Legacy 1.8 direct-connect entry points. The real game connects through the
	 * handshaker, these exist so old call sites keep compiling.
	 */
	public static EaglercraftNetworkManager createNetworkManagerAndConnect(String address, int port, boolean useNativeTransport) {
		return new net.lax1dude.eaglercraft.v1_8.sp.server.socket.IntegratedServerPlayerNetworkManager(address + ":" + port);
	}

	public static EaglercraftNetworkManager provideLocalClient(java.net.SocketAddress address) {
		return new net.lax1dude.eaglercraft.v1_8.sp.server.socket.IntegratedServerPlayerNetworkManager(String.valueOf(address));
	}

	public abstract boolean checkDisconnected();
	
	protected boolean clientDisconnected = false;
	
	protected void doClientDisconnect(ITextComponent msg) {
		if(!clientDisconnected) {
			clientDisconnected = true;
			if(nethandler != null) {
				this.nethandler.onDisconnect(msg);
			}
		}
	}

	public abstract void injectRawFrame(byte[] data);

}