package com.ten_chlopak.anarchiaEventowki.eventowki;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public abstract class EventItem {
    private final NamespacedKey itemKey;
    protected final AnarchiaEventowki plugin;

    public EventItem(NamespacedKey itemKey, AnarchiaEventowki plugin) {
        this.itemKey = itemKey;
        this.plugin = plugin;
    }

    public NamespacedKey getItemKey() {
        return itemKey;
    }

    public String getConfigKey() {
        return itemKey.getKey();
    }

    public abstract ItemStack createItem();

    public abstract void giveTo(Player player);

    public abstract String getDisplayName();

    public abstract Material getIcon();

    public abstract List<String> getLore();

    public abstract String getCategory();

    public ItemStack createItemWithKey() {
        ItemStack item = createItem();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(itemKey, PersistentDataType.STRING, itemKey.getKey());
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        return pdc.has(itemKey, PersistentDataType.STRING);
    }
}
