package net.minecraft.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.lax1dude.eaglercraft.v1_8.Mouse;

/**
 * Eaglercraft: credits screen, ported from the 1.14 workspace CreditsScreen.
 * Shows this port's credits followed by /assets/eagler/CREDITS.txt in a
 * scrolling popup.
 */
public class GuiScreenCredits extends GuiScreen
{
    private static final int WSPEED = 300;
    private static final int HSPEED = 220;
    private static final int LINE_HEIGHT = 10;
    private static final int TEXT_PAD_X = 14;
    private static final int TEXT_PAD_TOP = 6;

    private static final String PORT_CREDITS =
        "Eaglercraft 1.10 port (unofficial)\n"
        + " ~~~~~~~~~~~~~~~~~~~~~~~\n"
        + "\n"
        + " This port was NOT made by lax1dude.\n"
        + "  - Unofficial community port of Minecraft 1.10 onto the EaglercraftX 1.8 runtime\n"
        + "  - Do not report bugs in this port to lax1dude\n"
        + "\n"
        + " Port:\n"
        + "  - Ported Minecraft 1.10 to EaglercraftX\n"
        + "  - Optimized the client\n"
        + "  - Fixed 1.10 bugs\n"
        + "\n"
        + " French:\n"
        + "  - Port minecraft 1.10\n"
        + "  - Optimize\n"
        + "  - bug fix\n"
        + "\n"
        + " %%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%\n"
        + "\n";

    private final GuiScreen parent;
    private final List<String> wrappedLines = new ArrayList<String>();
    private float scrollOffset;
    private int maxScroll;

    private int popupX;
    private int popupY;
    private int textLeft;
    private int textTop;
    private int textRight;
    private int textBottom;

    public GuiScreenCredits(GuiScreen parentIn)
    {
        this.parent = parentIn;
    }

    public void initGui()
    {
        this.buttonList.clear();

        this.popupX = (this.width - WSPEED) / 2;
        this.popupY = Math.max(15, Math.min((this.height - HSPEED) / 2, this.height - HSPEED - 15));

        this.textLeft = this.popupX + TEXT_PAD_X;
        this.textTop = this.popupY + 34;
        this.textRight = this.popupX + WSPEED - TEXT_PAD_X - 6;
        this.textBottom = this.popupY + HSPEED - 8;

        this.buttonList.add(new GuiButton(0, this.popupX + WSPEED - 22, this.popupY + 6, 18, 18, "X"));

        this.loadCredits();
    }

    private void loadCredits()
    {
        this.wrappedLines.clear();

        StringBuilder builder = new StringBuilder(PORT_CREDITS);
        String creditsText = null;

        try
        {
            creditsText = EagRuntime.getResourceString("/assets/eagler/CREDITS.txt");
        }
        catch (Throwable throwable)
        {
            creditsText = null;
        }

        if (creditsText != null && !creditsText.isEmpty())
        {
            builder.append(creditsText.replace("\r\n", "\n").replace('\r', '\n'));
        }
        else
        {
            builder.append("CREDITS.txt could not be loaded from the assets.\n");
        }

        String[] lines = builder.toString().split("\n");
        int availWidth = this.textRight - this.textLeft;

        for (int i = 0; i < lines.length; ++i)
        {
            String line = lines[i];

            if (line.trim().isEmpty())
            {
                this.wrappedLines.add("");
                continue;
            }

            if (isDivider(line))
            {
                this.wrappedLines.add(line.trim());
                continue;
            }

            this.wrappedLines.addAll(this.fontRendererObj.listFormattedStringToWidth(line, availWidth));
        }

        int totalHeight = this.wrappedLines.size() * LINE_HEIGHT;
        int visibleHeight = this.textBottom - this.textTop;
        this.maxScroll = Math.max(0, totalHeight - visibleHeight);
        this.scrollOffset = Math.max(0.0F, Math.min(this.scrollOffset, (float)this.maxScroll));
    }

    private static boolean isDivider(String line)
    {
        String t = line.trim();

        if (t.length() < 3)
        {
            return false;
        }

        for (int i = 0; i < t.length(); ++i)
        {
            char c = t.charAt(i);

            if (c != '~' && c != '%' && c != '#' && c != '=' && c != '-')
            {
                return false;
            }
        }

        return true;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks)
    {
        this.drawDefaultBackground();

        drawRect(0, 0, this.width, this.height, -2004317440);
        drawRect(this.popupX, this.popupY, this.popupX + WSPEED, this.popupY + HSPEED, -16777200);
        drawRect(this.popupX, this.popupY, this.popupX + WSPEED, this.popupY + 1, 1442840575);
        drawRect(this.popupX, this.popupY + HSPEED - 1, this.popupX + WSPEED, this.popupY + HSPEED, 1426063360);
        drawRect(this.popupX, this.popupY, this.popupX + 1, this.popupY + HSPEED, 872415231);
        drawRect(this.popupX + WSPEED - 1, this.popupY, this.popupX + WSPEED, this.popupY + HSPEED, 855638016);

        this.drawCenteredString(this.fontRendererObj, "Credits", this.popupX + WSPEED / 2, this.popupY + 12, 16777215);
        drawRect(this.textLeft, this.popupY + 26, this.textRight, this.popupY + 27, 872415231);

        int drawY = this.textTop + TEXT_PAD_TOP - (int)this.scrollOffset;

        for (int i = 0; i < this.wrappedLines.size(); ++i)
        {
            int y = drawY + i * LINE_HEIGHT;

            if (y + LINE_HEIGHT < this.textTop || y > this.textBottom)
            {
                continue;
            }

            String line = this.wrappedLines.get(i);

            if (line.isEmpty())
            {
                continue;
            }

            if (isDivider(line) && line.indexOf(' ') == -1 && line.indexOf(':') == -1)
            {
                int divY = y + LINE_HEIGHT / 2;
                int color = 0x55AAAAAA;
                drawRect(this.textLeft, divY, this.textRight, divY + 1, color);
                continue;
            }

            this.drawString(this.fontRendererObj, line, this.textLeft, y, getLineColor(line));
        }

        if (this.maxScroll > 0)
        {
            int sbX = this.popupX + WSPEED - 8;
            int sbH = this.textBottom - this.textTop;

            drawRect(sbX, this.textTop, sbX + 2, this.textTop + sbH, 872415231);

            float progress = this.scrollOffset / (float)this.maxScroll;
            int thumbH = Math.max(20, sbH * sbH / (sbH + this.wrappedLines.size() * LINE_HEIGHT));
            int thumbY = this.textTop + (int)((float)(sbH - thumbH) * progress);
            drawRect(sbX, thumbY, sbX + 2, thumbY + thumbH, 0xAAFFFFFF);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private static int getLineColor(String line)
    {
        String t = line.trim();

        if (t.startsWith("Project Name:") || t.startsWith("Project Author:") || t.startsWith("Project URL:")
                || t.startsWith("Used For:") || t.startsWith("Copyright"))
        {
            return 0xFFAA00;
        }

        if (t.endsWith(":") && t.indexOf(' ') > 0 && t.length() < 50)
        {
            return 0x55FF55;
        }

        if (t.startsWith("http://") || t.startsWith("https://"))
        {
            return 0x55AAFF;
        }

        return 0xAAAAAA;
    }

    protected void actionPerformed(GuiButton button)
    {
        if (button.id == 0)
        {
            this.mc.displayGuiScreen(this.parent);
        }
    }

    public void handleMouseInput() throws java.io.IOException
    {
        super.handleMouseInput();
        int i = Mouse.getEventDWheel();

        if (i != 0 && this.maxScroll > 0)
        {
            if (i > 0)
            {
                i = 1;
            }
            else if (i < 0)
            {
                i = -1;
            }

            this.scrollOffset = Math.max(0.0F, Math.min(this.scrollOffset - (float)i * 18.0F, (float)this.maxScroll));
        }
    }

    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)
    {
        try
        {
            super.mouseClicked(mouseX, mouseY, mouseButton);
        }
        catch (java.io.IOException ex)
        {
            throw new RuntimeException(ex);
        }

        if (mouseButton == 0 && this.maxScroll > 0)
        {
            int sbX = this.popupX + WSPEED - 8;

            if (mouseX >= sbX - 4 && mouseX <= sbX + 6 && mouseY >= this.textTop && mouseY <= this.textBottom)
            {
                float progress = (float)(mouseY - this.textTop) / (float)(this.textBottom - this.textTop);
                this.scrollOffset = Math.max(0.0F, Math.min(progress * (float)this.maxScroll, (float)this.maxScroll));
            }
        }
    }

    public boolean doesGuiPauseGame()
    {
        return false;
    }
}
