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

public class TotemUlaskawienia extends EventItem {

    public TotemUlaskawienia(AnarchiaEventowki plugin) {
        super(new NamespacedKey(plugin, "totem_ulaskawienia"), plugin);
    }

    @Override
    public ItemStack createItem() {
        ItemStack item = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(getDisplayName());
        meta.setLore(getLore());
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public void giveTo(Player player) {
        player.getInventory().addItem(createItemWithKey());
        player.sendMessage(colorize(plugin.getConfigManager().getMessage("totem_ulaskawienia.received")));
    }

    @Override
    public String getDisplayName() {
        return colorize(plugin.getConfigManager().getItemName(getConfigKey()));
    }

    @Override
    public Material getIcon() {
        return Material.TOTEM_OF_UNDYING;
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
