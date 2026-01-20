package zara.rpc;

import club.minnced.discord.rpc.DiscordEventHandlers;
import club.minnced.discord.rpc.DiscordRPC;
import club.minnced.discord.rpc.DiscordRichPresence;
import java.util.concurrent.atomic.AtomicBoolean;

public class RpcManager {
    private static final String DISCORD_APP_ID = "1460769468727820359";

    private final AtomicBoolean running = new AtomicBoolean(false);

    private Thread callbackThread;
    private Thread heartbeatThread;

    private long startTimestamp;

    private volatile String details = "Playing Hytale";
    private volatile String state = "Main Menu";

    private volatile String largeImageKey = null;
    private volatile String largeImageText = null;

    public RpcManager() {}

    public void start() {
        if (!running.compareAndSet(false, true)) return;
        startTimestamp = System.currentTimeMillis() / 1000L;

        try {
            DiscordEventHandlers handlers = new DiscordEventHandlers();
            DiscordRPC.INSTANCE.Discord_Initialize(DISCORD_APP_ID, handlers, true, null);
        } catch (Throwable t) {
            System.out.println("[Hytale-DiscordRPC] Failed to initialize Discord RPC: " + t.getMessage());
            running.set(false);
            return;
        }
        pushPresence();
        startThreads();

        System.out.println("[Hytale-DiscordRPC] Started Discord Rich Presence.");
    }

    public void onLocalPlayerReady(String playerName) {
        this.details = "Playing Hytale";
        this.state = "In Singleplayer";
        pushPresence();
    }

    public void onBackToMenu() {
        this.details = "Playing Hytale";
        this.state = "Main Menu";
        pushPresence();
    }

    public void setState(String newState) {
        if (newState != null && !newState.isBlank()) {
            this.state = newState;
            pushPresence();
        }
    }

    public void setDetails(String newDetails) {
        if (newDetails != null && !newDetails.isBlank()) {
            this.details = newDetails;
            pushPresence();
        }
    }

    public void setLargeImage(String key, String text) {
        this.largeImageKey = key;
        this.largeImageText = text;
        pushPresence();
    }

    public void stop() {
        if (!running.compareAndSet(true, false)) return;

        try {
            DiscordRPC.INSTANCE.Discord_ClearPresence();
        } catch (Throwable ignored) {}

        try {
            DiscordRPC.INSTANCE.Discord_Shutdown();
        } catch (Throwable ignored) {}

        System.out.println("[Hytale-DiscordRPC] Stopped Discord Rich Presence.");
    }

    private void startThreads() {
        callbackThread = new Thread(() -> {
            while (running.get()) {
                try {
                    DiscordRPC.INSTANCE.Discord_RunCallbacks();
                    Thread.sleep(2000);
                } catch (Throwable t) {
                    try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
                }
            }
        }, "Hytale-DiscordRPC-Callbacks");
        callbackThread.setDaemon(true);
        callbackThread.start();

        heartbeatThread = new Thread(() -> {
            while (running.get()) {
                try {
                    pushPresence();
                    Thread.sleep(15000);
                } catch (Throwable t) {
                    try { Thread.sleep(15000); } catch (InterruptedException ignored) {}
                }
            }
        }, "Hytale-DiscordRPC-Heartbeat");
        heartbeatThread.setDaemon(true);
        heartbeatThread.start();
    }

    private void pushPresence() {
        if (!running.get()) return;

        DiscordRichPresence presence = new DiscordRichPresence();
        presence.startTimestamp = startTimestamp;
        presence.details = details;
        presence.state = state;

        if (largeImageKey != null && !largeImageKey.isBlank()) {
            presence.largeImageKey = largeImageKey;
            presence.largeImageText = (largeImageText != null ? largeImageText : "");
        }

        try {
            DiscordRPC.INSTANCE.Discord_UpdatePresence(presence);
        } catch (Throwable ignored) {}
    }
}
