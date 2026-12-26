package com.fpsclient;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.lwjgl.input.Mouse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

/**
 * Skin picker. Skins live in .minecraft/arfa/skins/ (any 64x64 or 64x32 png).
 * Add one by typing a Minecraft username (its public skin is downloaded) or by
 * dropping a png in that folder. Tap a card to wear it.
 */
public class SkinGui extends ArfaScreen {
    private static final int PW = 330, PH = 214, COLS = 3, CW = 98, CH = 34, GAP = 6;

    private static final Map<String, Object[]> previews = new HashMap<String, Object[]>(); // path -> {stamp, ResourceLocation}
    private static int previewId;
    private static volatile String status = "";
    private static volatile boolean busy = false;

    private File[] files = new File[0];
    private final float[] hov = new float[64];
    private float scroll;
    private String input = "";
    private boolean focus;
    private int pressX, pressY;
    private float scrollAtPress;
    private boolean pressing, dragged;

    private int px() { return vw / 2 - PW / 2; }
    private int py() { return VH / 2 - PH / 2; }
    private int gx() { return px() + 14; }
    private int gy() { return py() + 66; }
    private int gh() { return PH - 66 - 28; }
    private int cx(int i) { return gx() + (i % COLS) * (CW + GAP); }
    private int cy(int i) { return gy() + (i / COLS) * (CH + GAP) - (int) scroll; }
    private int rows() { return (files.length + COLS - 1) / COLS; }
    private int contentH() { return Math.max(0, rows() * (CH + GAP) - GAP); }
    private float maxScroll() { return Math.max(0F, contentH() - gh()); }

    private static File dir() {
        File d = new File(net.minecraft.client.Minecraft.getMinecraft().mcDataDir, "arfa/skins");
        d.mkdirs();
        return d;
    }

    @Override
    public void initGui() {
        refresh();
    }

    private void refresh() {
        File[] f = dir().listFiles();
        if (f == null) f = new File[0];
        java.util.List<File> ok = new java.util.ArrayList<File>();
        for (File x : f) if (x.isFile() && x.getName().toLowerCase().endsWith(".png")) ok.add(x);
        File[] arr = ok.toArray(new File[0]);
        Arrays.sort(arr);
        files = arr.length > 60 ? Arrays.copyOf(arr, 60) : arr;
    }

    private ResourceLocation preview(File f) {
        Object[] c = previews.get(f.getPath());
        long stamp = f.lastModified();
        if (c != null && (Long) c[0] == stamp) return (ResourceLocation) c[1];
        try {
            BufferedImage img = Skins.prepare(ImageIO.read(f));
            if (img == null) {
                previews.put(f.getPath(), new Object[] {stamp, null});
                return null;
            }
            ResourceLocation r = mc.getTextureManager().getDynamicTextureLocation("arfa_prev" + (previewId++), new DynamicTexture(img));
            previews.put(f.getPath(), new Object[] {stamp, r});
            return r;
        } catch (Throwable t) {
            previews.put(f.getPath(), new Object[] {stamp, null});
            return null;
        }
    }

    private static boolean slim(File f) { return f.getName().toLowerCase().endsWith("_slim.png"); }

    private static String label(File f) {
        String n = f.getName();
        n = n.substring(0, n.length() - 4);
        if (n.toLowerCase().endsWith("_slim")) n = n.substring(0, n.length() - 5);
        return n.length() > 11 ? n.substring(0, 10) + ".." : n;
    }

    private File selected() {
        for (File f : files) if (f.getName().equals(Settings.skinFile)) return f;
        return null;
    }

    // ---- drawing ----

    @Override
    protected void render(int mx, int my, float pt) {
        int x = px(), y = py();
        Ui.rrect(x, y, x + PW, y + PH, 8, 0xF0121218);
        Ui.logo(x + 12, y + 9, 18);
        Gfx.text("SKINS", x + 36, y + 18, 9F, 0xFFFFFFFF);

        // normal skin button (top right)
        boolean noneOn = !Settings.customSkin;
        int bx = x + PW - 14 - 84, by = y + 10;
        box(bx, by, 84, 17, Ui.hit(mx, my, bx, by, 84, 17) ? 1F : 0F, noneOn);
        Gfx.textC("MY NORMAL SKIN", bx + 42, by + 8.5F, 6.2F, noneOn ? 0xFFFFFFFF : 0xFFB0B0C0);

        // username box + add
        int ix = x + 14, iy = y + 34, iw = PW - 28 - 64;
        Ui.rrect(ix, iy, ix + iw, iy + 17, 4, focus ? 0xFFB04DFF : 0xFF2A2A36);
        Ui.rrect(ix + 1, iy + 1, ix + iw - 1, iy + 16, 4, 0xFF171720);
        boolean blink = focus && (System.currentTimeMillis() / 500) % 2 == 0;
        String shown = input.isEmpty() && !focus ? "Type a Minecraft username..." : input + (blink ? "|" : "");
        Gfx.text(shown, ix + 7, iy + 8.5F, 6.8F, input.isEmpty() ? 0xFF7A7A8A : 0xFFFFFFFF);
        int ax = ix + iw + 6;
        box(ax, iy, 58, 17, Ui.hit(mx, my, ax, iy, 58, 17) ? 1F : 0F, false);
        Gfx.textC(busy ? "..." : "ADD", ax + 29, iy + 8.5F, 6.8F, 0xFFFFFFFF);

        String st = status;
        if (!st.isEmpty()) Gfx.text(st, x + 14, y + 58, 6F, 0xFFC9A6FF);

        // skin cards
        scroll = Math.max(0F, Math.min(scroll, maxScroll()));
        clip(x, gy() - 1, PW, gh() + 2);
        for (int i = 0; i < files.length; i++) {
            int xx = cx(i), yy = cy(i);
            if (yy + CH < gy() - 2 || yy > gy() + gh() + 2) continue;
            boolean over = Ui.hit(mx, my, xx, yy, CW, CH) && my >= gy() && my < gy() + gh();
            hov[i] += ((over ? 1F : 0F) - hov[i]) * 0.3F;
            boolean on = Settings.customSkin && files[i].getName().equals(Settings.skinFile);
            box(xx, yy, CW, CH, hov[i], on);
            head(files[i], xx + 6, yy + 6, 22);
            Gfx.text(label(files[i]), xx + 34, yy + 13, 6.6F, on ? 0xFFFFFFFF : 0xFFD8D8E4);
            Gfx.text(slim(files[i]) ? "slim arms" : "normal arms", xx + 34, yy + 23, 5.2F, 0xFF8A8A9A);
        }
        unclip();
        if (files.length == 0) {
            Gfx.text("No skins yet. Type a username above and press ADD,", x + 14, gy() + 12, 6.4F, 0xFF8A8A9A);
            Gfx.text("or put .png files in .minecraft/arfa/skins", x + 14, gy() + 24, 6.4F, 0xFF8A8A9A);
        }

        // footer: arms toggle for the selected skin
        File sel = selected();
        int fy = y + PH - 24;
        if (sel != null) {
            int fx = x + 14;
            boolean over = Ui.hit(mx, my, fx, fy, 110, 17);
            box(fx, fy, 110, 17, over ? 1F : 0F, false);
            Gfx.textC("ARMS: " + (slim(sel) ? "SLIM" : "NORMAL") + " (TAP)", fx + 55, fy + 8.5F, 6F, 0xFFFFFFFF);
        }
        Gfx.textR("tap a skin to wear it", x + PW - 14, fy + 8.5F, 6F, 0x88FFFFFF);
    }

    private void head(File f, int x, int y, int s) {
        ResourceLocation r = preview(f);
        if (r == null) {
            Gui.drawRect(x, y, x + s, y + s, 0xFF3A3A48);
            return;
        }
        mc.getTextureManager().bindTexture(r);
        GlStateManager.enableBlend();
        GlStateManager.color(1F, 1F, 1F, 1F);
        Gui.drawScaledCustomSizeModalRect(x, y, 8F, 8F, 8, 8, s, s, 64F, 64F);
        Gui.drawScaledCustomSizeModalRect(x, y, 40F, 8F, 8, 8, s, s, 64F, 64F);
    }

    // ---- input ----

    @Override
    protected void press(int mx, int my, int btn) {
        if (btn != 0) return;
        pressing = true;
        dragged = false;
        pressX = mx;
        pressY = my;
        scrollAtPress = scroll;
    }

    @Override
    protected void drag(int mx, int my) {
        if (!pressing) return;
        if (Math.abs(my - pressY) > 3) dragged = true;
        if (dragged) scroll = scrollAtPress + (pressY - my);
    }

    @Override
    protected void release(int mx, int my, int state) {
        if (state != 0 || !pressing) return;
        pressing = false;
        if (!dragged) click(mx, my);
    }

    private void click(int mx, int my) {
        int x = px(), y = py();
        int bx = x + PW - 14 - 84, by = y + 10;
        if (Ui.hit(mx, my, bx, by, 84, 17)) {
            Settings.customSkin = false;
            Settings.save();
            return;
        }
        int ix = x + 14, iy = y + 34, iw = PW - 28 - 64;
        focus = Ui.hit(mx, my, ix, iy, iw, 17);
        if (focus) return;
        if (Ui.hit(mx, my, ix + iw + 6, iy, 58, 17)) {
            addByName();
            return;
        }
        File sel = selected();
        if (sel != null && Ui.hit(mx, my, x + 14, y + PH - 24, 110, 17)) {
            toggleArms(sel);
            return;
        }
        for (int i = 0; i < files.length; i++) {
            if (Ui.hit(mx, my, cx(i), cy(i), CW, CH) && my >= gy() && my < gy() + gh()) {
                Settings.skinFile = files[i].getName();
                Settings.customSkin = true;
                Settings.save();
                return;
            }
        }
    }

    private void toggleArms(File f) {
        String n = f.getName();
        String base = n.substring(0, n.length() - 4);
        String nn = base.toLowerCase().endsWith("_slim") ? base.substring(0, base.length() - 5) + ".png" : base + "_slim.png";
        File to = new File(f.getParentFile(), nn);
        if (to.exists()) {
            status = "A skin with that name already exists";
            return;
        }
        if (f.renameTo(to)) {
            Settings.skinFile = nn;
            Settings.save();
            refresh();
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) scroll -= Integer.signum(wheel) * 24;
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (focus) {
            if (key == 14) {
                if (!input.isEmpty()) input = input.substring(0, input.length() - 1);
                return;
            }
            if (key == 28) {
                focus = false;
                addByName();
                return;
            }
            if (key != 1 && ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_') && input.length() < 16) {
                input += c;
                return;
            }
        }
        super.keyTyped(c, key);
    }

    // ---- download a public skin by username (Mojang's own skin servers) ----

    private void addByName() {
        final String name = input.trim();
        if (busy) return;
        if (!name.matches("[A-Za-z0-9_]{1,16}")) {
            status = "Type a valid Minecraft username";
            return;
        }
        busy = true;
        status = "Looking up " + name + "...";
        final File dir = dir();
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    JsonObject who = new JsonParser().parse(fetchText("https://api.mojang.com/users/profiles/minecraft/" + name))
                            .getAsJsonObject();
                    String id = who.get("id").getAsString();
                    String real = who.get("name").getAsString();
                    JsonObject prof = new JsonParser().parse(fetchText("https://sessionserver.mojang.com/session/minecraft/profile/" + id))
                            .getAsJsonObject();
                    String val = prof.getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
                    JsonObject tex = new JsonParser().parse(new String(java.util.Base64.getDecoder().decode(val), "UTF-8"))
                            .getAsJsonObject().getAsJsonObject("textures");
                    if (tex == null || !tex.has("SKIN")) {
                        status = real + " has no custom skin";
                        return;
                    }
                    JsonObject skin = tex.getAsJsonObject("SKIN");
                    String url = skin.get("url").getAsString();
                    if (!url.startsWith("https://textures.minecraft.net/")) {
                        status = "Unexpected skin address";
                        return;
                    }
                    boolean slim = skin.has("metadata") && skin.getAsJsonObject("metadata").has("model")
                            && "slim".equals(skin.getAsJsonObject("metadata").get("model").getAsString());
                    byte[] png = fetchBytes(url);
                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(png));
                    if (img == null || img.getWidth() != 64 || (img.getHeight() != 64 && img.getHeight() != 32)) {
                        status = "That skin has an unsupported size";
                        return;
                    }
                    File out = new File(dir, real + (slim ? "_slim" : "") + ".png");
                    Files.write(out.toPath(), png);
                    final String fname = out.getName();
                    status = "Added " + real + " (tap it to wear)";
                    mc.addScheduledTask(new Runnable() {
                        @Override
                        public void run() {
                            refresh();
                            Settings.skinFile = fname;
                            Settings.customSkin = true;
                            Settings.save();
                        }
                    });
                } catch (Throwable e) {
                    status = "Could not find that player (or no internet)";
                } finally {
                    busy = false;
                }
            }
        }, "ARFA-SkinFetch");
        t.setDaemon(true);
        t.start();
    }

    private static byte[] fetchBytes(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(6000);
        c.setReadTimeout(6000);
        c.setRequestProperty("User-Agent", "ARFA-Client/2.0");
        InputStream in = c.getInputStream();
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
                if (bo.size() > 200000) throw new IOException("too big");
            }
            return bo.toByteArray();
        } finally {
            in.close();
            c.disconnect();
        }
    }

    private static String fetchText(String url) throws Exception {
        return new String(fetchBytes(url), "UTF-8");
    }
}
