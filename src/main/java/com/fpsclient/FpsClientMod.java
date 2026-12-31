package com.fpsclient;

import java.io.File;

import org.lwjgl.input.Keyboard;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod(modid = FpsClientMod.MODID, name = "ARFA Client", version = "2.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class FpsClientMod {
    public static final String MODID = "fpsclient";

    public static KeyBinding keyEmotes;
    public static KeyBinding keySettings;
    public static KeyBinding keyToggleSprint;
    public static KeyBinding keyQuickEmote;
    public static KeyBinding keyFreeLook;
    public static KeyBinding keyZoom;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        org.lwjgl.opengl.Display.setTitle("ARFA CLIENT 2.0");
        Minecraft mc = Minecraft.getMinecraft();
        Settings.load(new File(mc.mcDataDir, "config/fpsclient.cfg"));
        ArfaNet.start();

        keyEmotes = new KeyBinding("Emote menu", Keyboard.KEY_B, "ARFA Client");
        keySettings = new KeyBinding("Client settings", Keyboard.KEY_RSHIFT, "ARFA Client");
        keyToggleSprint = new KeyBinding("Toggle sprint", Keyboard.KEY_NONE, "ARFA Client");
        keyQuickEmote = new KeyBinding("Quick emote (first emote)", Keyboard.KEY_X, "ARFA Client");
        keyFreeLook = new KeyBinding("Free look (hold)", Keyboard.KEY_LMENU, "ARFA Client");
        keyZoom = new KeyBinding("Zoom (hold)", Keyboard.KEY_C, "ARFA Client");
        ClientRegistry.registerKeyBinding(keyZoom);
        ClientRegistry.registerKeyBinding(keyFreeLook);
        ClientRegistry.registerKeyBinding(keyQuickEmote);
        ClientRegistry.registerKeyBinding(keyToggleSprint);
        ClientRegistry.registerKeyBinding(keyEmotes);
        ClientRegistry.registerKeyBinding(keySettings);

        MinecraftForge.EVENT_BUS.register(new Hud());
        MinecraftForge.EVENT_BUS.register(new Emotes());
        MinecraftForge.EVENT_BUS.register(new Crosshair());
        MinecraftForge.EVENT_BUS.register(new Reach());
        MinecraftForge.EVENT_BUS.register(new BlockOverlay());
        MinecraftForge.EVENT_BUS.register(new FlatSkin());
        MinecraftForge.EVENT_BUS.register(new Nametag());
        NoHurtCam noHurt = new NoHurtCam();
        MinecraftForge.EVENT_BUS.register(noHurt);
        FMLCommonHandler.instance().bus().register(noHurt);
        MinecraftForge.EVENT_BUS.register(new MenuHooks());
        MinecraftForge.EVENT_BUS.register(new OldAnimations());
        MinecraftForge.EVENT_BUS.register(new FreeLook());
        MinecraftForge.EVENT_BUS.register(new EntityCulling());
        MobileSupport mobile = new MobileSupport();
        MinecraftForge.EVENT_BUS.register(mobile);
        ClientCommandHandler.instance.registerCommand(mobile);
        FMLCommonHandler.instance().bus().register(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getMinecraft();

        if (e.phase == TickEvent.Phase.START) {
            // toggle sprint: hold the vanilla sprint key down for the player
            if (Settings.toggleSprint && mc.thePlayer != null && mc.currentScreen == null) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
            }
            Extras.sneakTick(mc);
            return;
        }

        Emotes.tick();
        MobileSupport.tick();
        FreeLook.update(mc);
        ArfaNet.tick(mc);
        Capes.tick(mc);
        Skins.tick(mc);
        Extras.tick(mc);

        if (keyToggleSprint.isPressed()) {
            Settings.toggleSprint = !Settings.toggleSprint;
            Settings.save();
            if (!Settings.toggleSprint) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
            }
        }

        if (mc.currentScreen != null) return;
        if (keySettings.isPressed()) {
            mc.displayGuiScreen(new SettingsGui());
        } else if (keyEmotes.isPressed() && mc.theWorld != null) {
            mc.displayGuiScreen(new EmoteGui());
        } else if (keyQuickEmote.isPressed() && mc.theWorld != null) {
            Emotes.start(Emotes.Emote.values()[0]);
        }
    }
}
