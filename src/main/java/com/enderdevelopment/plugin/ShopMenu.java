package com.enderdevelopment.plugin;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/** Shop GUI holder: one page of items, each with a buy and a sell price stored in its meta. */
public final class ShopMenu implements InventoryHolder {
    /** One shop entry: item, buy price, sell price. */
    public record Entry(Material material, double buyPrice, double sellPrice) {
    }

    public static final int SIZE = 45;
    private final Inventory inventory;

    public ShopMenu() {
        inventory = Bukkit.createInventory(this, SIZE, Component.text("Server Shop").color(NamedTextColor.GOLD));
        int slot = 0;
        int index = 0;
        for (Entry entry : entries()) {
            if (slot >= SIZE) {
                break;
            }
            inventory.setItem(slot, icon(entry, index));
            slot++;
            index++;
        }
    }

    public static List<Entry> entries() {
        List<Entry> list = new ArrayList<>();
        list.add(new Entry(Material.WHEAT, 4.0, 1.0));
        list.add(new Entry(Material.CARROT, 5.0, 1.5));
        list.add(new Entry(Material.POTATO, 5.0, 1.5));
        list.add(new Entry(Material.BREAD, 10.0, 3.0));
        list.add(new Entry(Material.COOKED_BEEF, 15.0, 5.0));
        list.add(new Entry(Material.APPLE, 12.0, 4.0));
        list.add(new Entry(Material.OAK_LOG, 8.0, 2.0));
        list.add(new Entry(Material.COAL, 10.0, 3.0));
        list.add(new Entry(Material.IRON_INGOT, 25.0, 8.0));
        list.add(new Entry(Material.GOLD_INGOT, 30.0, 10.0));
        list.add(new Entry(Material.DIAMOND, 120.0, 40.0));
        list.add(new Entry(Material.EMERALD, 90.0, 30.0));
        list.add(new Entry(Material.NETHERITE_INGOT, 800.0, 250.0));
        list.add(new Entry(Material.REDSTONE, 12.0, 4.0));
        list.add(new Entry(Material.LAPIS_LAZULI, 10.0, 3.0));
        list.add(new Entry(Material.QUARTZ, 15.0, 5.0));
        list.add(new Entry(Material.OBSIDIAN, 40.0, 12.0));
        list.add(new Entry(Material.GUNPOWDER, 20.0, 6.0));
        list.add(new Entry(Material.ENDER_PEARL, 60.0, 20.0));
        list.add(new Entry(Material.BLAZE_ROD, 45.0, 15.0));
        list.add(new Entry(Material.EXPERIENCE_BOTTLE, 25.0, 8.0));
        list.add(new Entry(Material.TORCH, 3.0, 0.5));
        return list;
    }

    static ItemStack icon(Entry entry, int index) {
        ItemStack item = new ItemStack(entry.material());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(pretty(entry.material())).color(NamedTextColor.YELLOW));
            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("Left-click to buy 1: ").color(NamedTextColor.GREEN)
                    .append(Component.text(String.format("$%,.2f", entry.buyPrice()))));
            lore.add(Component.text("Right-click to sell 1: ").color(NamedTextColor.RED)
                    .append(Component.text(String.format("$%,.2f", entry.sellPrice()))));
            meta.lore(lore);
            meta.getPersistentDataContainer().set(Main.SHOP_ENTRY_KEY, PersistentDataType.INTEGER, index);
            item.setItemMeta(meta);
        }
        return item;
    }

    static String pretty(Material material) {
        String[] parts = material.name().toLowerCase().split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)).append(' ');
            }
        }
        return builder.toString().trim();
    }

    /** Finds the shop entry stored on an item shown in the shop GUI, or null. */
    static Entry entryOf(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        Integer index = item.getItemMeta().getPersistentDataContainer().get(Main.SHOP_ENTRY_KEY, PersistentDataType.INTEGER);
        if (index == null || index < 0 || index >= entries().size()) {
            return null;
        }
        return entries().get(index);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
