package com.ten_chlopak.anarchiaEventowki.eventowki.item;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.eventowki.EventItem;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class KoronaAnarchii extends EventItem {

    public KoronaAnarchii(AnarchiaEventowki plugin) {
        super(new NamespacedKey(plugin, "korona_anarchii"), plugin);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.GOLDEN_HELMET);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(getDisplayName());
        meta.setLore(getLore());
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public void giveTo(Player player) {
        player.getInventory().addItem(createItemWithKey());
        player.sendMessage(colorize(plugin.getConfigManager().getMessage("korona_anarchii.received")));
    }

    @Override
    public String getDisplayName() {
        return colorize(plugin.getConfigManager().getItemName(getConfigKey()));
    }

    @Override
    public Material getIcon() {
        return Material.GOLDEN_HELMET;
    }

    @Override
    public List<String> getLore() {
        return plugin.getConfigManager().getItemLore(getConfigKey()).stream()
                .map(s -> colorize(s))
                .toList();
    }

    @Override
    public String getCategory() {
        return "items";
    }
}
