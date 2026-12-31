package com.enderdevelopment.plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/** Simple file-backed economy: stores balances in the plugin config under "economy.balances". */
public final class EconomyManager {
    private final Main plugin;
    private final Map<UUID, Double> balances = new HashMap<>();

    public EconomyManager(Main plugin) {
        this.plugin = plugin;
        if (plugin.getConfig().isConfigurationSection("economy.balances")) {
            for (String key : plugin.getConfig().getConfigurationSection("economy.balances").getKeys(false)) {
                try {
                    balances.put(UUID.fromString(key), plugin.getConfig().getDouble("economy.balances." + key));
                } catch (IllegalArgumentException ignored) {
                    // Skip malformed keys.
                }
            }
        }
    }

    public double getBalance(UUID playerId) {
        return balances.getOrDefault(playerId, plugin.getConfig().getDouble("economy.start-balance", 100.0));
    }

    public void setBalance(UUID playerId, double amount) {
        double rounded = Math.round(amount * 100.0) / 100.0;
        balances.put(playerId, rounded);
        plugin.getConfig().set("economy.balances." + playerId, rounded);
        plugin.saveConfig();
    }

    public void deposit(UUID playerId, double amount) {
        if (amount <= 0) {
            return;
        }
        setBalance(playerId, getBalance(playerId) + amount);
    }

    public void withdraw(UUID playerId, double amount) {
        if (amount <= 0) {
            return;
        }
        setBalance(playerId, getBalance(playerId) - amount);
    }

    public boolean pay(Player from, OfflinePlayer to, double amount) {
        if (amount <= 0) {
            return false;
        }
        if (getBalance(from.getUniqueId()) < amount) {
            return false;
        }
        withdraw(from.getUniqueId(), amount);
        deposit(to.getUniqueId(), amount);
        return true;
    }

    public Component format(double amount) {
        return Component.text(String.format("$%,.2f", amount)).color(NamedTextColor.GOLD);
    }
}
