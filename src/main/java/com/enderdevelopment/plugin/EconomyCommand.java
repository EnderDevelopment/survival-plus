package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Handles /balance, /pay and /shop. */
public final class EconomyCommand implements CommandExecutor {
    private final Main plugin;

    public EconomyCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        switch (command.getName().toLowerCase()) {
            case "balance" -> balance(sender, args);
            case "pay" -> pay(sender, args);
            case "shop" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(Component.text("This command can only be used by a player.").color(NamedTextColor.RED));
                    return true;
                }
                player.openInventory(new ShopMenu().getInventory());
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void balance(CommandSender sender, String[] args) {
        if (args.length > 0) {
            if (!sender.hasPermission("survival.balance.others")) {
                sender.sendMessage(Component.text("You may only check your own balance.").color(NamedTextColor.RED));
                return;
            }
            OfflinePlayer target = plugin.getServer().getOfflinePlayer(args[0]);
            sender.sendMessage(Component.text(target.getName() + "'s balance: ").color(NamedTextColor.YELLOW)
                    .append(plugin.getEconomy().format(plugin.getEconomy().getBalance(target.getUniqueId()))));
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Specify a player: /balance <player>").color(NamedTextColor.RED));
            return;
        }
        player.sendMessage(Component.text("Your balance: ").color(NamedTextColor.YELLOW)
                .append(plugin.getEconomy().format(plugin.getEconomy().getBalance(player.getUniqueId()))));
    }

    private void pay(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("This command can only be used by a player.").color(NamedTextColor.RED));
            return;
        }
        if (args.length != 2) {
            player.sendMessage(Component.text("Usage: /pay <player> <amount>").color(NamedTextColor.RED));
            return;
        }
        OfflinePlayer target = plugin.getServer().getOfflinePlayer(args[0]);
        if (!target.isOnline() && !target.hasPlayedBefore()) {
            player.sendMessage(Component.text("Player not found.").color(NamedTextColor.RED));
            return;
        }
        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(Component.text("You cannot pay yourself.").color(NamedTextColor.RED));
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException exception) {
            player.sendMessage(Component.text("Invalid amount.").color(NamedTextColor.RED));
            return;
        }
        if (!plugin.getEconomy().pay(player, target, amount)) {
            player.sendMessage(Component.text("Payment failed. Check the amount and your balance.").color(NamedTextColor.RED));
            return;
        }
        player.sendMessage(Component.text("Paid ").color(NamedTextColor.GREEN)
                .append(plugin.getEconomy().format(amount))
                .append(Component.text(" to " + target.getName() + ".").color(NamedTextColor.GREEN)));
        if (target.isOnline()) {
            target.getPlayer().sendMessage(Component.text("You received ").color(NamedTextColor.GREEN)
                    .append(plugin.getEconomy().format(amount))
                    .append(Component.text(" from " + player.getName() + ".").color(NamedTextColor.GREEN)));
        }
    }
}
