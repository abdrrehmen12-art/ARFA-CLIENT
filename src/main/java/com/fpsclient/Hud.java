package com.fpsclient;

import java.util.ArrayDeque;
import java.util.Deque;

import org.lwjgl.input.Mouse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** HUD elements: FPS, CPS, keystrokes, sprint status. Positions come from Settings. */
public class Hud {
    public static final int FPS = 0, CPS = 1, KEYS = 2, SPRINT = 3, COORDS = 4, PING = 5, ARMOR = 6, CLOCK = 7, POTIONS = 8,
            DIRECTION = 9, SPEED = 10, DAYS = 11, SERVER = 12, REACH = 13, COUNT = 14;
    public static final String[] NAMES = {"FPS", "CPS", "Keystrokes", "Sprint", "Coordinates", "Ping", "Armor", "Clock", "Potions",
            "Direction", "Speed", "Day Counter", "Server", "Reach"};

    private static final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private static final Deque<Long> rightClicks = new ArrayDeque<Long>();

    private static int cps(Deque<Long> clicks) {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.pollFirst();
        return clicks.size();
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (!e.buttonstate) return;
        long now = System.currentTimeMillis();
        if (e.button == 0) leftClicks.addLast(now);
        else if (e.button == 1) rightClicks.addLast(now);
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;
        for (int i = 0; i < COUNT; i++) {
            if (enabled(i)) drawAt(mc, i);
        }
    }

    public static boolean enabled(int id) {
        switch (id) {
            case FPS: return Settings.showFps;
            case CPS: return Settings.showCps;
            case KEYS: return Settings.keystrokes;
            case COORDS: return Settings.showCoords;
            case PING: return Settings.showPing;
            case ARMOR: return Settings.armorHud;
            case CLOCK: return Settings.showClock;
            case POTIONS: return Settings.showPotions;
            case DIRECTION: return Settings.showDirection;
            case SPEED: return Settings.showSpeed;
            case DAYS: return Settings.showDays;
            case SERVER: return Settings.showServer;
            case REACH: return Settings.showReach;
            default: return Settings.toggleSprint;
        }
    }

    private static String text(int id) {
        switch (id) {
            case FPS: return "FPS: " + Minecraft.getDebugFPS();
            case CPS: return "CPS: " + cps(leftClicks) + " | " + cps(rightClicks);
            case COORDS: {
                EntityPlayer p = Minecraft.getMinecraft().thePlayer;
                if (p == null) return "XYZ: 0 0 0";
                return "XYZ: " + (int) Math.floor(p.posX) + " " + (int) Math.floor(p.posY) + " "
                        + (int) Math.floor(p.posZ) + "  " + p.getHorizontalFacing().getName().substring(0, 1).toUpperCase();
            }
            case CLOCK: return new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date());
            case PING: {
                Minecraft m = Minecraft.getMinecraft();
                int ping = 0;
                if (m.thePlayer != null && m.getNetHandler() != null) {
                    NetworkPlayerInfo info = m.getNetHandler().getPlayerInfo(m.thePlayer.getUniqueID());
                    if (info != null) ping = info.getResponseTime();
                }
                return ping > 0 ? "Ping: " + ping + " ms" : "Ping: --";
            }
            case DIRECTION: {
                EntityPlayer p = Minecraft.getMinecraft().thePlayer;
                if (p == null) return "Facing: --";
                float yaw = ((p.rotationYaw % 360F) + 360F) % 360F;
                String[] dir = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
                return "Facing: " + dir[((int) ((yaw + 22.5F) / 45F)) % 8];
            }
            case SPEED: {
                EntityPlayer p = Minecraft.getMinecraft().thePlayer;
                if (p == null) return "Speed: 0.0 b/s";
                double dx = p.posX - p.prevPosX, dz = p.posZ - p.prevPosZ;
                return String.format("Speed: %.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20.0D);
            }
            case DAYS: {
                Minecraft m = Minecraft.getMinecraft();
                long t = m.theWorld == null ? 0L : m.theWorld.getTotalWorldTime();
                return "Day: " + (t / 24000L + 1L);
            }
            case SERVER: {
                Minecraft m = Minecraft.getMinecraft();
                return m.getCurrentServerData() != null ? m.getCurrentServerData().serverIP : "Singleplayer";
            }
            case REACH: return Reach.text();
            default: return "[Sprinting (Toggled)]";
        }
    }

    /** Unscaled size of an element, used by the HUD editor for hit-testing. */
    public static int width(Minecraft mc, int id) {
        if (id == ARMOR) return 20;
        if (id == POTIONS) return 110;
        return id == KEYS ? 70 : mc.fontRendererObj.getStringWidth(text(id)) + 10;
    }

    public static int height(int id) {
        if (id == POTIONS) return Math.max(13, potionLines() * 11 + 4);
        return id == KEYS ? 88 : (id == ARMOR ? 72 : 13);
    }

    /** Draw an element at its saved position and scale. */
    public static void drawAt(Minecraft mc, int id) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) Settings.x[id], (float) Settings.y[id], 0F);
        GlStateManager.scale(Settings.scale[id], Settings.scale[id], 1F);
        draw(mc, id);
        GlStateManager.popMatrix();
    }

    /** Draw an element with its top-left corner at the current origin. */
    public static void draw(Minecraft mc, int id) {
        FontRenderer fr = mc.fontRendererObj;
        if (id == KEYS) {
            drawKeystrokes(mc, fr);
        } else if (id == ARMOR) {
            drawArmor(mc, fr);
        } else if (id == POTIONS) {
            drawPotions(mc, fr);
        } else {
            String t = text(id);
            Ui.rrect(0, 0, fr.getStringWidth(t) + 10, 13, 4, 0x70000000);
            fr.drawString(t, 5, 3, 0xFFFFFF);
        }
    }

    private static int potionLines() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return 1;
        int n = mc.thePlayer.getActivePotionEffects().size();
        return n == 0 ? 1 : n;
    }

    private static void drawPotions(Minecraft mc, FontRenderer fr) {
        if (mc.thePlayer == null) return;
        java.util.Collection<PotionEffect> fx = mc.thePlayer.getActivePotionEffects();
        int lines = fx.isEmpty() ? 1 : fx.size();
        Ui.rrect(0, 0, 110, lines * 11 + 4, 4, 0x70000000);
        if (fx.isEmpty()) {
            fr.drawString("No effects", 5, 4, 0x9A9AAE);
            return;
        }
        int row = 0;
        for (PotionEffect pe : fx) {
            Potion p = Potion.potionTypes[pe.getPotionID()];
            if (p == null) continue;
            String name = I18n.format(p.getName());
            if (pe.getAmplifier() > 0) name += " " + (pe.getAmplifier() + 1);
            String time = Potion.getDurationString(pe);
            int col = p.isBadEffect() ? 0xFF8888 : 0xFFFFFF;
            fr.drawString(fr.trimStringToWidth(name, 66), 5, 4 + row * 11, col);
            fr.drawString(time, 105 - fr.getStringWidth(time), 4 + row * 11, 0xC9A6FF);
            row++;
        }
    }

    private static void drawArmor(Minecraft mc, FontRenderer fr) {
        if (mc.thePlayer == null) return;
        Ui.rrect(0, 0, 20, 72, 4, 0x70000000);
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.thePlayer.inventory.armorInventory[3 - i]; // helmet first
            if (st == null) continue;
            mc.getRenderItem().renderItemAndEffectIntoGUI(st, 2, 2 + i * 17);
            mc.getRenderItem().renderItemOverlays(fr, st, 2, 2 + i * 17);
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
    }

    private static void drawKeystrokes(Minecraft mc, FontRenderer fr) {
        GameSettings gs = mc.gameSettings;
        final int s = 22, gap = 2;
        int l = cps(leftClicks), r = cps(rightClicks);

        key(fr, s + gap, 0, s, s, "W", gs.keyBindForward.isKeyDown());
        key(fr, 0, s + gap, s, s, "A", gs.keyBindLeft.isKeyDown());
        key(fr, s + gap, s + gap, s, s, "S", gs.keyBindBack.isKeyDown());
        key(fr, 2 * (s + gap), s + gap, s, s, "D", gs.keyBindRight.isKeyDown());

        int my = 2 * (s + gap);
        int bw = (3 * s + 2 * gap - gap) / 2;
        mouseKey(fr, 0, my, bw, 26, "LMB", l, Mouse.isButtonDown(0));
        mouseKey(fr, bw + gap, my, bw, 26, "RMB", r, Mouse.isButtonDown(1));

        int sy = my + 26 + gap;
        boolean jump = gs.keyBindJump.isKeyDown();
        key(fr, 0, sy, 3 * s + 2 * gap, 12, "", jump);
        Gui.drawRect(14, sy + 5, 3 * s + 2 * gap - 14, sy + 7, jump ? 0xFF000000 : 0xFFFFFFFF);
    }

    private static void key(FontRenderer fr, int x, int y, int w, int h, String label, boolean pressed) {
        Ui.rrect(x, y, x + w, y + h, 3, pressed ? 0x99FFFFFF : 0x70000000);
        if (!label.isEmpty()) {
            fr.drawString(label, x + (w - fr.getStringWidth(label)) / 2, y + (h - 8) / 2,
                    pressed ? 0x000000 : 0xFFFFFF);
        }
    }

    private static void mouseKey(FontRenderer fr, int x, int y, int w, int h, String label, int cps, boolean pressed) {
        Ui.rrect(x, y, x + w, y + h, 3, pressed ? 0x99FFFFFF : 0x70000000);
        int main = pressed ? 0x000000 : 0xFFFFFF;
        int sub = pressed ? 0x444444 : 0xAAAAAA;
        fr.drawString(label, x + (w - fr.getStringWidth(label)) / 2, y + 4, main);
        String c = cps + " CPS";
        fr.drawString(c, x + (w - fr.getStringWidth(c)) / 2, y + 15, sub);
    }
}
