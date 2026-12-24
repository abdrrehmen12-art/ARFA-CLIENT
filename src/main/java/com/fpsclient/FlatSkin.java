package com.fpsclient;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Gives the vanilla screens (world list, server list, options ...) the same dark, flat look
 * as the ARFA menus. Buttons are painted over after the screen has drawn; nothing is replaced,
 * so every vanilla screen keeps working exactly as before.
 */
public class FlatSkin {
    private List<?> buttons;
    private GuiScreen forGui;

    private static boolean skip(GuiScreen g) {
        return g == null || g instanceof AbdoMainMenu || g instanceof AbdoPauseMenu || g instanceof SettingsGui
                || g instanceof HudEditorGui || g instanceof EmoteGui || g instanceof GuiContainer
                || g instanceof GuiChat;
    }

    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (skip(e.gui)) return;
        buttons = e.buttonList;
        forGui = e.gui;
    }

    @SubscribeEvent
    public void onBackground(GuiScreenEvent.BackgroundDrawnEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (skip(e.gui) || mc.theWorld != null) return;
        // only on the dirt background (no world loaded): paint over it with the ARFA dark gradient
        Gui.drawRect(0, 0, e.gui.width, e.gui.height / 2, 0xFF0A0A0F);
        Gui.drawRect(0, e.gui.height / 2, e.gui.width, e.gui.height, 0xFF12101A);
    }

    @SubscribeEvent
    public void onDrawPost(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (skip(e.gui) || buttons == null || e.gui != forGui) return;
        FontRenderer fr = Minecraft.getMinecraft().fontRendererObj;
        for (Object o : buttons) {
            if (!(o instanceof GuiButton) || o instanceof GuiOptionSlider) continue;
            GuiButton b = (GuiButton) o;
            if (!b.visible || b.width < 20) continue;
            boolean over = e.mouseX >= b.xPosition && e.mouseY >= b.yPosition
                    && e.mouseX < b.xPosition + b.width && e.mouseY < b.yPosition + b.height;
            int edge = !b.enabled ? 0xFF2A2A34 : (over ? 0xFFFFFFFF : 0xFF3A3A48);
            int fill = !b.enabled ? 0xFF121218 : (over ? 0xFF262633 : 0xFF171720);
            int text = !b.enabled ? 0xFF6A6A78 : 0xFFFFFFFF;
            Ui.rrect(b.xPosition, b.yPosition, b.xPosition + b.width, b.yPosition + b.height, 3, edge);
            Ui.rrect(b.xPosition + 1, b.yPosition + 1, b.xPosition + b.width - 1, b.yPosition + b.height - 1, 3, fill);
            fr.drawString(b.displayString,
                    b.xPosition + (b.width - fr.getStringWidth(b.displayString)) / 2,
                    b.yPosition + (b.height - 8) / 2, text);
        }
    }
}
