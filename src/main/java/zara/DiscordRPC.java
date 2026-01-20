package zara;

import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import zara.rpc.RpcManager;

import javax.annotation.Nonnull;

public class DiscordRPC extends JavaPlugin {

    private RpcManager rpc;

    public DiscordRPC(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        rpc = new RpcManager();
        rpc.start();

        this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, (event) -> {
            try {
                var player = event.getPlayer();
                String name = player != null ? player.getDisplayName() : "Player";
                rpc.onLocalPlayerReady(name);
            } catch (Throwable t) {
                rpc.setState("In Singleplayer");
            }
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                if (rpc != null) rpc.stop();
            } catch (Throwable ignored) {}
        }));
    }
}
