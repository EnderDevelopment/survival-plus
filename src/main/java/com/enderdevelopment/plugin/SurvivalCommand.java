package com.enderdevelopment.plugin;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class SurvivalCommand implements CommandExecutor {
    private final Main plugin;

    public SurvivalCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by a player.");
            return true;
        }
        switch (command.getName().toLowerCase()) {
            case "spawn" -> teleportSpawn(player);
            case "setspawn" -> setSpawn(player);
            case "sethome" -> setHome(player);
            case "home" -> teleportHome(player);
            case "delhome" -> deleteHome(player);
            case "rtp" -> randomTeleport(player);
            default -> { return false; }
        }
        return true;
    }

    private void teleportSpawn(Player player) {
        Location spawn = player.getWorld().getSpawnLocation();
        player.teleport(spawn);
        message(player, "Teleported to spawn.", NamedTextColor.GREEN);
    }

    private void setSpawn(Player player) {
        player.getWorld().setSpawnLocation(player.getLocation());
        message(player, "This location is now the server spawn.", NamedTextColor.GREEN);
    }

    private void setHome(Player player) {
        plugin.saveHome(player.getUniqueId(), player.getLocation());
        message(player, "Home saved.", NamedTextColor.GREEN);
    }

    private void teleportHome(Player player) {
        Location home = plugin.loadHome(player.getUniqueId());
        if (home == null) {
            message(player, "You do not have a home yet. Use /sethome first.", NamedTextColor.RED);
            return;
        }
        player.teleport(home);
        message(player, "Teleported home.", NamedTextColor.GREEN);
    }

    private void deleteHome(Player player) {
        if (!plugin.hasHome(player.getUniqueId())) {
            message(player, "You do not have a home to remove.", NamedTextColor.RED);
            return;
        }
        plugin.deleteHome(player.getUniqueId());
        message(player, "Home removed.", NamedTextColor.YELLOW);
    }

    private void randomTeleport(Player player) {
        World world = player.getWorld();
        for (int attempt = 0; attempt < 24; attempt++) {
            int distance = ThreadLocalRandom.current().nextInt(500, 2501);
            int x = player.getLocation().getBlockX() + (ThreadLocalRandom.current().nextBoolean() ? distance : -distance);
            int z = player.getLocation().getBlockZ() + (ThreadLocalRandom.current().nextBoolean() ? distance : -distance);
            int highestY = world.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
            Location target = new Location(world, x + 0.5, highestY + 1.0, z + 0.5);
            Material floor = world.getBlockAt(x, highestY, z).getType();
            Material feet = world.getBlockAt(x, highestY + 1, z).getType();
            Material head = world.getBlockAt(x, highestY + 2, z).getType();
            if (floor.isSolid() && feet.isAir() && head.isAir()) {
                player.teleport(target);
                message(player, "Random teleport complete.", NamedTextColor.GREEN);
                return;
            }
        }
        message(player, "No safe location was found. Please try again.", NamedTextColor.RED);
    }

    private void message(Player player, String text, NamedTextColor color) {
        player.sendMessage(Component.text(text).color(color));
    }
}
