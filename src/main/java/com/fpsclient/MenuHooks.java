package com.fpsclient;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Title / pause screens. By default the vanilla screens are kept and an "ARFA Mods" button is added
 * to the title screen, the way Replay Mod adds its button. Turn on "ARFA Menus" in the mod menu to
 * swap in the full ARFA screens instead.
 */
public class MenuHooks {
    private static final int BUTTON_ID = 7314;

    @SubscribeEvent
    public void onOpen(GuiOpenEvent e) {
        if (!Settings.customMenus) return;
        if (e.gui instanceof GuiMainMenu) {
            e.gui = new AbdoMainMenu();
        } else if (e.gui instanceof GuiIngameMenu) {
            e.gui = new AbdoPauseMenu();
        }
    }

    @SuppressWarnings("unchecked")
    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (!(e.gui instanceof GuiMainMenu)) return;
        List<GuiButton> list = e.buttonList;
        // take the place of the Realms button (id 14), or sit just under Multiplayer
        GuiButton realms = null, multi = null;
        for (GuiButton b : list) {
            if (b.id == 14) realms = b;
            else if (b.id == 2) multi = b;
        }
        GuiButton mine;
        if (realms != null) {
            mine = new GuiButton(BUTTON_ID, realms.xPosition, realms.yPosition, realms.width, realms.height, "ARFA Mods");
            list.remove(realms);
        } else if (multi != null) {
            mine = new GuiButton(BUTTON_ID, multi.xPosition, multi.yPosition + 24, multi.width, multi.height, "ARFA Mods");
        } else {
            mine = new GuiButton(BUTTON_ID, e.gui.width / 2 - 100, e.gui.height / 4 + 96, 200, 20, "ARFA Mods");
        }
        list.add(mine);
    }

    @SubscribeEvent
    public void onClick(GuiScreenEvent.ActionPerformedEvent.Post e) {
        if (e.gui instanceof GuiMainMenu && e.button != null && e.button.id == BUTTON_ID) {
            Minecraft.getMinecraft().displayGuiScreen(new SettingsGui());
        }
    }
}
