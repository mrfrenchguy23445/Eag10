package net.minecraft.client.gui;

import java.io.IOException;
import net.minecraft.client.resources.I18n;

/**
 * 1.8 world rename screen, kept for the Eaglercraft glue.
 */
public class GuiRenameWorld extends GuiScreen
{
    private final GuiScreen parentScreen;
    private final String worldName;
    private final boolean backup;
    private GuiTextField nameField;

    public GuiRenameWorld(GuiScreen parentScreenIn, String worldNameIn, boolean backupIn)
    {
        this.parentScreen = parentScreenIn;
        this.worldName = worldNameIn;
        this.backup = backupIn;
    }

    public void initGui()
    {
        this.buttonList.clear();
        this.nameField = new GuiTextField(0, this.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
        this.nameField.setText(this.worldName);
        this.nameField.setFocused(true);
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 96, I18n.format("selectWorld.renameButton")));
        this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 120, I18n.format("gui.cancel")));
    }

    protected void actionPerformed(GuiButton button) throws IOException
    {
        if (button.id == 0)
        {
            String s = this.nameField.getText().trim();

            if (!s.isEmpty() && !s.equals(this.worldName))
            {
                this.mc.getSaveLoader().renameWorld(this.worldName, s);
            }

            this.mc.displayGuiScreen(this.parentScreen);
        }
        else if (button.id == 1)
        {
            this.mc.displayGuiScreen(this.parentScreen);
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks)
    {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, I18n.format(this.backup ? "selectWorld.backupName" : "selectWorld.renameTitle"), this.width / 2, 20, 16777215);
        this.drawString(this.fontRendererObj, I18n.format("selectWorld.enterName"), this.width / 2 - 100, 47, 10526880);
        this.nameField.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    protected void keyTyped(char typedChar, int keyCode) throws IOException
    {
        this.nameField.textboxKeyTyped(typedChar, keyCode);

        if (keyCode == 28)
        {
            this.actionPerformed(this.buttonList.get(0));
        }
        else
        {
            super.keyTyped(typedChar, keyCode);
        }
    }

    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException
    {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.nameField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    public void updateScreen()
    {
        this.nameField.updateCursorCounter();
    }
}
