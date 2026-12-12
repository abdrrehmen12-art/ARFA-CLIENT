package com.fpsclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Touch-friendly ways to open the menus (for PojavLauncher and other
 * devices without a keyboard):
 *   - "ARFA Client" and "Emotes" buttons in the pause menu
 *   - /arfa and /arfa emotes chat commands
 */
public class MobileSupport extends CommandBase {

    private static final int BTN_SETTINGS = 9001;
    private static final int BTN_EMOTES = 9002;

    /** 0 = nothing, 1 = settings, 2 = emotes */
    private static int pending = 0;

    /** Called every client tick; opens a requested screen once chat has closed. */
    public static void tick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (pending == 0 || mc.currentScreen != null) return;
        if (pending == 1) mc.displayGuiScreen(new SettingsGui());
        else if (pending == 2) mc.displayGuiScreen(new EmoteGui());
        else if (pending == 3) mc.displayGuiScreen(new HudEditorGui());
        pending = 0;
    }

    // ---- pause menu buttons ----

    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (e.gui instanceof GuiIngameMenu) {
            e.buttonList.add(new GuiButton(BTN_SETTINGS, 4, 4, 100, 20, "ARFA Client"));
            e.buttonList.add(new GuiButton(BTN_EMOTES, 4, 28, 100, 20, "Emotes"));
        }
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Post e) {
        if (!(e.gui instanceof GuiIngameMenu)) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (e.button.id == BTN_SETTINGS) mc.displayGuiScreen(new SettingsGui());
        else if (e.button.id == BTN_EMOTES) mc.displayGuiScreen(new EmoteGui());
    }

    // ---- /arfa command ----

    @Override
    public String getCommandName() {
        return "arfa";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/arfa [emotes|hud|stop]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        String a = args.length > 0 ? args[0].toLowerCase() : "";
        if (a.equals("stop")) { Emotes.stop(); return; }
        pending = a.equals("emotes") ? 2 : a.equals("hud") ? 3 : 1;
        sender.addChatMessage(new ChatComponentText("Opening ARFA Client..."));
    }
}
