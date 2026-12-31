package com.enderdevelopment.plugin;

import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {
    public static NamespacedKey SHOP_ENTRY_KEY;
    @Override
    public void onEnable() {
        saveDefaultConfig();
        SHOP_ENTRY_KEY = new NamespacedKey(this, "shop_entry");
        SurvivalCommand command = new SurvivalCommand(this);
        Objects.requireNonNull(getCommand("spawn")).setExecutor(command);
        Objects.requireNonNull(getCommand("setspawn")).setExecutor(command);
        Objects.requireNonNull(getCommand("sethome")).setExecutor(command);
        Objects.requireNonNull(getCommand("home")).setExecutor(command);
        Objects.requireNonNull(getCommand("delhome")).setExecutor(command);
        Objects.requireNonNull(getCommand("rtp")).setExecutor(command);
        EconomyCommand economyCommand = new EconomyCommand(this);
        Objects.requireNonNull(getCommand("balance")).setExecutor(economyCommand);
        Objects.requireNonNull(getCommand("pay")).setExecutor(economyCommand);
        Objects.requireNonNull(getCommand("shop")).setExecutor(economyCommand);
        getServer().getPluginManager().registerEvents(new SurvivalListener(this), this);
        getServer().getPluginManager().registerEvents(new ShopListener(this), this);
        this.economy = new EconomyManager(this);
        getLogger().info("SurvivalEssentials enabled.");
    }

    private EconomyManager economy;

    public EconomyManager getEconomy() {
        return economy;
    }

    @Override
    public void onDisable() {
        saveConfig();
    }

    public void saveHome(java.util.UUID playerId, Location location) {
        String path = "homes." + playerId;
        getConfig().set(path + ".world", location.getWorld().getName());
        getConfig().set(path + ".x", location.getX());
        getConfig().set(path + ".y", location.getY());
        getConfig().set(path + ".z", location.getZ());
        getConfig().set(path + ".yaw", location.getYaw());
        getConfig().set(path + ".pitch", location.getPitch());
        saveConfig();
    }

    public Location loadHome(java.util.UUID playerId) {
        String path = "homes." + playerId;
        String worldName = getConfig().getString(path + ".world");
        if (worldName == null || getServer().getWorld(worldName) == null) {
            return null;
        }
        return new Location(getServer().getWorld(worldName), getConfig().getDouble(path + ".x"),
                getConfig().getDouble(path + ".y"), getConfig().getDouble(path + ".z"),
                (float) getConfig().getDouble(path + ".yaw"), (float) getConfig().getDouble(path + ".pitch"));
    }

    public boolean hasHome(java.util.UUID playerId) {
        return getConfig().contains("homes." + playerId + ".world");
    }

    public void deleteHome(java.util.UUID playerId) {
        getConfig().set("homes." + playerId, null);
        saveConfig();
    }
}
