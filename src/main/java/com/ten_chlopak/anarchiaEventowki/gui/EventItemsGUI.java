package com.ten_chlopak.anarchiaEventowki.gui;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.eventowki.EventItem;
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

import java.util.List;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class EventItemsGUI implements Listener {
    private final AnarchiaEventowki plugin;

    public EventItemsGUI(AnarchiaEventowki plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, colorize("&8Przedmioty eventowe"));

        List<EventItem> eventItems = plugin.getRegistry().getByCategory("items");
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

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(colorize("&8Przedmioty eventowe"))) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;
        event.setCancelled(true);
        if (event.getCurrentItem() == null) return;

        List<EventItem> eventItems = plugin.getRegistry().getByCategory("items");
        int slot = event.getSlot();
        if (slot < 0 || slot >= eventItems.size()) return;

        EventItem clicked = eventItems.get(slot);
        clicked.giveTo(player);
        player.closeInventory();
    }
}
