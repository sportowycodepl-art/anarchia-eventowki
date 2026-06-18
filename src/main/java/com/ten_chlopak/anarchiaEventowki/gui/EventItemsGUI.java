package com.ten_chlopak.anarchiaEventowki.gui;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.eventowki.EventItem;
import com.ten_chlopak.anarchiaEventowki.eventowki.costume.KostiumWalentynkowy;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.Arrays;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class EventItemsGUI implements Listener {
    private final AnarchiaEventowki plugin;

    public EventItemsGUI(AnarchiaEventowki plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, colorize("&8Eventowe przedmioty"));

        long itemCount = plugin.getRegistry().getByCategory("items").size();
        long costumeCount = plugin.getRegistry().getByCategory("costumes").size();

        ItemStack items = new ItemStack(Material.GOLDEN_HELMET);
        ItemMeta itemsMeta = items.getItemMeta();
        itemsMeta.setDisplayName(colorize("&a&lPrzedmioty eventowe"));
        itemsMeta.setLore(Arrays.asList(
                colorize("&7Dostepne: &f" + itemCount + " &7przedmiotow"),
                colorize("&7Kliknij, aby zobaczyc")
        ));
        items.setItemMeta(itemsMeta);

        ItemStack costumes = new ItemStack(Material.LEATHER_CHESTPLATE);
        ItemMeta costumesMeta = costumes.getItemMeta();
        if (costumesMeta instanceof LeatherArmorMeta lam) {
            lam.setColor(Color.fromRGB(0xFF69B4));
        }
        costumesMeta.setDisplayName(colorize("&d&lKostiumy"));
        costumesMeta.setLore(Arrays.asList(
                colorize("&7Dostepne: &f" + costumeCount + " &7kostiumow"),
                colorize("&7Kliknij, aby zobaczyc")
        ));
        costumes.setItemMeta(costumesMeta);

        inv.setItem(11, items);
        inv.setItem(15, costumes);

        fillBorders(inv);

        player.openInventory(inv);
    }

    public void openCategoryGUI(Player player, String category) {
        Inventory inv = Bukkit.createInventory(null, 54, category.equals("items")
                ? colorize("&8Przedmioty eventowe")
                : colorize("&8Kostiumy"));

        java.util.List<EventItem> eventItems = plugin.getRegistry().getByCategory(category);
        for (int i = 0; i < Math.min(eventItems.size(), 54); i++) {
            EventItem eventItem = eventItems.get(i);
            ItemStack display = new ItemStack(eventItem.getIcon());
            ItemMeta meta = display.getItemMeta();
            meta.setDisplayName(eventItem.getDisplayName());
            meta.setLore(eventItem.getLore());
            if (meta instanceof LeatherArmorMeta lam) {
                lam.setColor(Color.fromRGB(0xFF69B4));
            }
            display.setItemMeta(meta);
            inv.setItem(i, display);
        }

        player.openInventory(inv);
    }

    private void fillBorders(Inventory inv) {
        ItemStack filler = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = filler.getItemMeta();
        meta.setDisplayName(" ");
        filler.setItemMeta(meta);
        for (int i = 0; i < 27; i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, filler);
            }
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        if (!title.equals(colorize("&8Eventowe przedmioty"))
                && !title.equals(colorize("&8Przedmioty eventowe"))
                && !title.equals(colorize("&8Kostiumy"))) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;
        event.setCancelled(true);
        if (event.getCurrentItem() == null) return;

        if (title.equals(colorize("&8Eventowe przedmioty"))) {
            int slot = event.getSlot();
            if (slot == 11) {
                openCategoryGUI(player, "items");
            } else if (slot == 15) {
                openCategoryGUI(player, "costumes");
            }
            return;
        }

        String category = title.equals(colorize("&8Przedmioty eventowe")) ? "items" : "costumes";
        handleCategoryClick(player, category, event.getSlot());
    }

    private void handleCategoryClick(Player player, String category, int slot) {
        java.util.List<EventItem> eventItems = plugin.getRegistry().getByCategory(category);
        if (slot < 0 || slot >= eventItems.size()) return;
        EventItem clicked = eventItems.get(slot);

        if (clicked instanceof KostiumWalentynkowy) {
            player.closeInventory();
            player.sendMessage(colorize(plugin.getConfigManager().getMessage("kostium_walentynkowy.prompt")));
            plugin.getPendingPrompts().put(player.getUniqueId(), System.currentTimeMillis());
        } else {
            clicked.giveTo(player);
            player.closeInventory();
        }
    }
}
