package com.enderdevelopment.plugin;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class SurvivalListener implements Listener {
    private final Main plugin;

    public SurvivalListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.joinMessage(Component.text(event.getPlayer().getName() + " joined the survival server.")
                .color(NamedTextColor.YELLOW));
        event.getPlayer().sendMessage(Component.text("Welcome to survival! Use /sethome to save your base and /rtp to explore.")
                .color(NamedTextColor.GREEN));
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (plugin.getConfig().getBoolean("respawn-at-home", true)) {
            org.bukkit.Location home = plugin.loadHome(event.getPlayer().getUniqueId());
            if (home != null) {
                event.setRespawnLocation(home);
            }
        }
    }
}
