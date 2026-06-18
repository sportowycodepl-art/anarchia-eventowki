package com.ten_chlopak.anarchiaEventowki.manager;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.*;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class CostumeManager {
    private final AnarchiaEventowki plugin;
    private final Map<UUID, CostumeData> activeCostumes = new HashMap<>();

    public record CostumeData(long expiryTime, double originalMaxHealth) {}

    public CostumeManager(AnarchiaEventowki plugin) {
        this.plugin = plugin;
    }

    public void equipCostume(Player player, long expiryTime) {
        UUID uuid = player.getUniqueId();
        double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
        CostumeData data = new CostumeData(expiryTime, maxHealth);
        activeCostumes.put(uuid, data);

        player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHealth + 10.0);
        player.setHealth(Math.min(player.getHealth() + 10.0, player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));

        player.sendMessage(colorize("&aZalozyles kostium &dWalentynkowy&a!"));
    }

    public void removeCostume(Player player) {
        UUID uuid = player.getUniqueId();
        CostumeData data = activeCostumes.remove(uuid);
        if (data == null) return;

        player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(data.originalMaxHealth());
        if (player.getHealth() > player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()) {
            player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        }

        player.sendMessage(colorize("&cZdiales kostium &dWalentynkowy&c!"));
    }

    public boolean hasCostumeEquipped(UUID uuid) {
        CostumeData data = activeCostumes.get(uuid);
        if (data == null) return false;
        if (System.currentTimeMillis() >= data.expiryTime()) {
            activeCostumes.remove(uuid);
            Player player = plugin.getServer().getPlayer(uuid);
            if (player != null && player.isOnline()) {
                player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(data.originalMaxHealth());
                if (player.getHealth() > player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()) {
                    player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
                }
                player.sendMessage(colorize("&cTwoj kostium &dWalentynkowy &cwygasl!"));
            }
            return false;
        }
        return true;
    }

    public CostumeData getCostumeData(UUID uuid) {
        return activeCostumes.get(uuid);
    }

    public Map<UUID, CostumeData> getActiveCostumes() {
        return activeCostumes;
    }

    public ItemStack getCostumeDisplayItem() {
        ItemStack item = new ItemStack(Material.LEATHER_CHESTPLATE);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(Color.fromRGB(0xFF69B4));
        meta.setDisplayName(colorize("&d&lKostium &5&lwalentynkowy"));
        meta.setLore(Arrays.asList(
                colorize("&fKostium &dWalentynkowy"),
                colorize(""),
                colorize("&7Unikatowa wersja!"),
                colorize("&fZostal on wydany jako pierwszy w historii serwerow"),
                colorize("&fw dniu &aWalentynek (2025)&f, aby uczcic milosc!"),
                colorize(""),
                colorize("&fDzieki temu przedmiotowi otrzymasz"),
                colorize("&funikatowy wyglad oraz epickie bonusy"),
                colorize(""),
                colorize("&fLista bonusow:"),
                colorize("&8» &b+5% obrony"),
                colorize("&8» &e100% odpornosci od upadku"),
                colorize("&8» &c+5 serc"),
                colorize("&8» &c10% dodatkowych obrazen"),
                colorize(""),
                colorize("&7"),
                colorize("&aKliknij prawym, aby zalozyc!")
        ));
        item.setItemMeta(meta);
        return item;
    }
}
