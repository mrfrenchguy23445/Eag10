package net.minecraft.client.multiplayer;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.lax1dude.eaglercraft.v1_8.internal.IWebSocketClient;
import net.lax1dude.eaglercraft.v1_8.internal.PlatformNetworking;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import net.lax1dude.eaglercraft.v1_8.profile.EaglerProfile;
import net.lax1dude.eaglercraft.v1_8.socket.AddressResolver;
import net.lax1dude.eaglercraft.v1_8.socket.RateLimitTracker;
import net.lax1dude.eaglercraft.v1_8.socket.protocol.handshake.HandshakerHandler;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

public class GuiConnecting extends GuiScreen
{
    private static final Logger LOGGER = LogManager.getLogger();
    private IWebSocketClient webSocket;
    private HandshakerHandler handshaker;
    private boolean cancel;
    private final GuiScreen previousGuiScreen;

    /** 1.8 accessors used by the Eaglercraft handshaker. */
    public static Minecraft getMC(GuiConnecting parent)
    {
        return parent.mc;
    }

    public static GuiScreen getPrevScreen(GuiConnecting parent)
    {
        return parent.previousGuiScreen;
    }

    public GuiConnecting(GuiScreen parent, Minecraft mcIn, ServerData serverDataIn)
    {
        this.mc = mcIn;
        this.previousGuiScreen = parent;
        String addr = serverDataIn.serverIP;
        mcIn.loadWorld((WorldClient)null);
        mcIn.setServerData(serverDataIn);
        if (addr != null && (addr.toLowerCase().startsWith("ws://") || addr.toLowerCase().startsWith("wss://")))
        {
            this.connect(addr, null, false);
        }
        else
        {
            ServerAddress serveraddress = ServerAddress.fromString(addr);
            this.connect(serveraddress.getIP() + ":" + serveraddress.getPort(), null, false);
        }
    }

    public GuiConnecting(GuiScreen parent, Minecraft mcIn, String hostName, int port)
    {
        this.mc = mcIn;
        this.previousGuiScreen = parent;
        mcIn.loadWorld((WorldClient)null);
        this.connect(hostName + ":" + port, null, false);
    }

    /** Eaglercraft: retry a failed connection with the relay password supplied. */
    public GuiConnecting(GuiConnecting retry, String password, boolean allowPlaintext)
    {
        this.mc = retry.mc;
        this.previousGuiScreen = retry.previousGuiScreen;
        this.mc.loadWorld((WorldClient)null);
        ServerData serverdata = this.mc.getCurrentServerData();

        if (serverdata != null)
        {
            this.connect(serverdata.serverIP, password, allowPlaintext);
        }
        else
        {
            this.mc.displayGuiScreen(new GuiDisconnected(this.previousGuiScreen, "connect.failed", new TextComponentTranslation("disconnect.genericReason", new Object[] {"No server to reconnect to"})));
        }
    }

    /** Eaglercraft: connect to a server uri after the relay password screen. */
    public GuiConnecting(GuiScreen parent, String uri, String password, boolean allowPlaintext)
    {
        this(parent, Minecraft.getMinecraft(), uri, password, allowPlaintext);
    }

    public GuiConnecting(String uri, String password, boolean allowPlaintext)
    {
        this(Minecraft.getMinecraft().currentScreen, Minecraft.getMinecraft(), uri, password, allowPlaintext);
    }

    public GuiConnecting(GuiScreen parent, Minecraft mcIn, String uri, String password, boolean allowPlaintext)
    {
        this.mc = mcIn;
        this.previousGuiScreen = parent;
        mcIn.loadWorld((WorldClient)null);
        this.connect(uri, password, allowPlaintext);
    }

    private void connect(final String addr, final String password, final boolean allowPlaintext)
    {
        LOGGER.info("Connecting to {}", addr);
        try
        {
            if (this.cancel)
            {
                return;
            }

            String uri = AddressResolver.resolveURI(addr);
            if (RateLimitTracker.isLockedOut(uri))
            {
                LOGGER.error("Server locked this client out due to excessive connection attempts");
                this.mc.displayGuiScreen(GuiDisconnected.createRateLimitKick(this.previousGuiScreen));
                return;
            }
            if (RateLimitTracker.isProbablyLockedOut(uri))
            {
                LOGGER.warn("Server ratelimit lockout has been extrapolated, this check is speculative");
            }

            this.webSocket = PlatformNetworking.openWebSocket(uri);
            if (this.webSocket == null)
            {
                throw new IOException("Could not open websocket to " + uri);
            }

            this.handshaker = new HandshakerHandler(this, this.webSocket, EaglerProfile.getName(), password, allowPlaintext, false, null);
        }
        catch (Exception exception)
        {
            if (this.cancel)
            {
                return;
            }

            LOGGER.error("Couldn't connect to server", exception);
            String s = exception.toString();
            this.mc.displayGuiScreen(new GuiDisconnected(this.previousGuiScreen, "connect.failed", new TextComponentTranslation("disconnect.genericReason", new Object[] {s})));
        }
    }

    /**
     * Called from the main game loop to update the screen.
     */
    public void updateScreen()
    {
        if (this.handshaker != null)
        {
            this.handshaker.tick();
        }
        else if (this.webSocket != null && this.webSocket.isClosed())
        {
            this.cancel = true;
            this.mc.displayGuiScreen(new GuiDisconnected(this.previousGuiScreen, "connect.failed", new TextComponentTranslation("disconnect.genericReason", new Object[] {"Connection closed"})));
        }
    }

    /**
     * Fired when a key is typed (except F11 which toggles full screen). This is the equivalent of
     * KeyListener.keyTyped(KeyEvent e). Args : character (character on the key), keyCode (lwjgl Keyboard key code)
     */
    protected void keyTyped(char typedChar, int keyCode) throws IOException
    {
    }

    /**
     * Adds the buttons (and other controls) to the screen in question. Called when the GUI is displayed and when the
     * window resizes, the buttonList is cleared beforehand.
     */
    public void initGui()
    {
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.format("gui.cancel", new Object[0])));
    }

    /**
     * Called by the controls from the buttonList when activated. (Mouse pressed for buttons)
     */
    protected void actionPerformed(GuiButton button) throws IOException
    {
        if (button.id == 0)
        {
            this.cancel = true;

            if (this.webSocket != null)
            {
                this.webSocket.close();
            }

            this.mc.displayGuiScreen(this.previousGuiScreen);
        }
    }

    /**
     * Draws the screen and all the components in it.
     */
    public void drawScreen(int mouseX, int mouseY, float partialTicks)
    {
        this.drawDefaultBackground();

        if (this.handshaker == null)
        {
            this.drawCenteredString(this.fontRendererObj, I18n.format("connect.connecting", new Object[0]), this.width / 2, this.height / 2 - 50, 16777215);
        }
        else
        {
            this.drawCenteredString(this.fontRendererObj, I18n.format("connect.authorizing", new Object[0]), this.width / 2, this.height / 2 - 50, 16777215);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
