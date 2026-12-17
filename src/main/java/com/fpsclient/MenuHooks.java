package com.fpsclient;

import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Swaps the vanilla title screen for the clean ARFA one. */
public class MenuHooks {
    @SubscribeEvent
    public void onOpen(GuiOpenEvent e) {
        if (e.gui instanceof GuiMainMenu) {
            e.gui = new AbdoMainMenu();
        } else if (e.gui instanceof GuiIngameMenu) {
            e.gui = new AbdoPauseMenu();
        }
    }
}
