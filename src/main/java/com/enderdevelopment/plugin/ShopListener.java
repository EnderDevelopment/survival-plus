package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

/** Handles clicks inside the shop GUI. */
public final class ShopListener implements Listener {
    private final Main plugin;

    public ShopListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShopMenu)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        ItemStack clicked = event.getCurrentItem();
        ShopMenu.Entry entry = ShopMenu.entryOf(clicked);
        if (entry == null) {
            return;
        }
        EconomyManager economy = plugin.getEconomy();
        if (event.getClick() == ClickType.LEFT) {
            if (economy.getBalance(player.getUniqueId()) < entry.buyPrice()) {
                player.sendMessage(Component.text("You cannot afford this item.").color(NamedTextColor.RED));
                return;
            }
            economy.withdraw(player.getUniqueId(), entry.buyPrice());
            player.getInventory().addItem(new ItemStack(entry.material())).values()
                    .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
            player.sendMessage(Component.text("Bought ").color(NamedTextColor.GREEN)
                    .append(Component.text(ShopMenu.pretty(entry.material())).color(NamedTextColor.YELLOW))
                    .append(Component.text(" for ").color(NamedTextColor.GREEN))
                    .append(economy.format(entry.buyPrice())));
        } else if (event.getClick() == ClickType.RIGHT) {
            ItemStack held = event.getCursor();
            if (held == null || held.getType() != entry.material()) {
                player.sendMessage(Component.text("Hold the item you want to sell, then right-click here.")
                        .color(NamedTextColor.RED));
                return;
            }
            int count = held.getAmount();
            double total = entry.sellPrice() * count;
            economy.deposit(player.getUniqueId(), total);
            event.getView().setCursor(null);
            player.sendMessage(Component.text("Sold " + count + "x ").color(NamedTextColor.GREEN)
                    .append(Component.text(ShopMenu.pretty(entry.material())).color(NamedTextColor.YELLOW))
                    .append(Component.text(" for ").color(NamedTextColor.GREEN))
                    .append(economy.format(total)));
        }
    }
}
