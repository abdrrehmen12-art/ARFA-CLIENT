package com.fpsclient;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Lets ARFA Client users see each other. It only runs when an ARFA server
 * address is set (Settings.apiUrl) and "ARFA logos (online)" is on.
 *
 * What is sent: your Minecraft username (heartbeat) and the usernames of
 * players currently around you (to ask which of them use ARFA). Nothing else.
 */
public class ArfaNet {
    private static volatile Set<String> arfaUsers = Collections.emptySet();
    private static volatile List<String> nearby = Collections.emptyList();
    private static volatile String myName = "";
    private static volatile boolean inWorld = false;
    private static long lastBeat = 0L;
    private static int tickCounter = 0;

    public static boolean isArfa(String name) {
        return name != null && arfaUsers.contains(name.toLowerCase());
    }

    private static boolean active() {
        return Settings.onlineLogos && Settings.apiUrl != null && !Settings.apiUrl.isEmpty();
    }

    /** Called every client tick: snapshot who is around (cheap, main thread only). */
    public static void tick(Minecraft mc) {
        if (++tickCounter < 100) return;
        tickCounter = 0;
        inWorld = mc.theWorld != null && mc.thePlayer != null;
        if (!inWorld) return;
        myName = mc.getSession().getUsername();
        List<String> names = new ArrayList<String>();
        for (Object o : mc.theWorld.playerEntities) {
            if (o instanceof EntityPlayer && names.size() < 100) names.add(((EntityPlayer) o).getName());
        }
        nearby = names;
    }

    public static void start() {
        ScheduledExecutorService ex = Executors.newSingleThreadScheduledExecutor(new java.util.concurrent.ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "ARFA-Net");
                t.setDaemon(true);
                return t;
            }
        });
        ex.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    poll();
                } catch (Throwable ignored) {
                }
            }
        }, 10, 10, TimeUnit.SECONDS);
    }

    private static void poll() throws Exception {
        if (!active() || !inWorld || myName.isEmpty()) {
            if (!active()) arfaUsers = Collections.emptySet();
            return;
        }
        String base = Settings.apiUrl.endsWith("/") ? Settings.apiUrl.substring(0, Settings.apiUrl.length() - 1) : Settings.apiUrl;

        long now = System.currentTimeMillis();
        if (now - lastBeat > 30000L) {
            post(base + "/heartbeat", "{\"name\":\"" + myName + "\"}");
            lastBeat = now;
        }

        List<String> names = nearby;
        if (names.isEmpty()) {
            arfaUsers = Collections.emptySet();
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String n : names) {
            if (sb.length() > 0) sb.append(',');
            sb.append(n);
        }
        String json = get(base + "/online?names=" + URLEncoder.encode(sb.toString(), "UTF-8"));
        JsonObject obj = new JsonParser().parse(json).getAsJsonObject();
        JsonArray arr = obj.getAsJsonArray("arfa");
        Set<String> result = ConcurrentHashMap.newKeySet();
        for (JsonElement el : arr) result.add(el.getAsString().toLowerCase());
        arfaUsers = result;
    }

    private static HttpURLConnection open(String url, String method) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(4000);
        c.setReadTimeout(4000);
        c.setRequestMethod(method);
        c.setRequestProperty("User-Agent", "ARFA-Client/1.0");
        return c;
    }

    private static void post(String url, String body) throws Exception {
        HttpURLConnection c = open(url, "POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        OutputStream out = c.getOutputStream();
        try { out.write(body.getBytes("UTF-8")); } finally { out.close(); }
        c.getResponseCode();
        c.disconnect();
    }

    private static String get(String url) throws Exception {
        HttpURLConnection c = open(url, "GET");
        InputStream in = c.getInputStream();
        try {
            InputStreamReader r = new InputStreamReader(in, "UTF-8");
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[1024];
            int n;
            while ((n = r.read(buf)) > 0) sb.append(buf, 0, n);
            return sb.toString();
        } finally {
            in.close();
            c.disconnect();
        }
    }
}
