package com.ten_chlopak.anarchiaEventowki.eventowki.costume;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.eventowki.EventItem;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class KostiumWalentynkowy extends EventItem {

    public KostiumWalentynkowy(AnarchiaEventowki plugin) {
        super(new NamespacedKey(plugin, "kostium_walentynkowy"), plugin);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.LEATHER_CHESTPLATE);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(0xFF69B4));
        meta.setDisplayName(getDisplayName());
        meta.setLore(getLore());
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public void giveTo(Player player) {
        player.sendMessage(colorize("&cUzyj GUI admina aby stworzyc kostium z czasem trwania!"));
    }

    @Override
    public String getDisplayName() {
        return colorize(plugin.getConfigManager().getItemName(getConfigKey()));
    }

    @Override
    public Material getIcon() {
        return Material.LEATHER_CHESTPLATE;
    }

    @Override
    public List<String> getLore() {
        return plugin.getConfigManager().getItemLore(getConfigKey()).stream()
                .map(s -> colorize(s))
                .toList();
    }

    @Override
    public String getCategory() {
        return "costumes";
    }

    public ItemStack createWithExpiry(long expiryTimestamp) {
        ItemStack item = createItemWithKey();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        long duration = expiryTimestamp - System.currentTimeMillis();
        String durationStr = formatDuration(duration);

        List<String> lore = new ArrayList<>(getLore());
        lore.add("");
        lore.add(colorize("&aKostium wygasnie: za " + durationStr));
        lore.add(colorize("&aKliknij prawym, aby zalozyc!"));
        meta.setLore(lore);

        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "costume_expiry"),
                PersistentDataType.LONG,
                expiryTimestamp
        );

        item.setItemMeta(meta);
        return item;
    }

    public long getExpiry(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return meta.getPersistentDataContainer().getOrDefault(
                new NamespacedKey(plugin, "costume_expiry"),
                PersistentDataType.LONG,
                0L
        );
    }

    private String formatDuration(long millis) {
        long hours = millis / 3600000;
        long days = hours / 24;
        hours %= 24;
        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        String result = sb.toString().trim();
        return result.isEmpty() ? "0h" : result;
    }
}
