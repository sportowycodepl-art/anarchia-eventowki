package com.ten_chlopak.anarchiaEventowki.manager;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class CostumeManager {
    private final AnarchiaEventowki plugin;
    private final Map<UUID, CostumeData> activeCostumes = new HashMap<>();

    public record CostumeData(long expiryTime, double originalMaxHealth, ItemStack[] originalArmor) {}

    public CostumeManager(AnarchiaEventowki plugin) {
        this.plugin = plugin;
        // Periodic task to clean up expired costumes and restore players if necessary
        new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();
                Iterator<Map.Entry<UUID, CostumeData>> it = activeCostumes.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<UUID, CostumeData> e = it.next();
                    UUID uuid = e.getKey();
                    CostumeData data = e.getValue();
                    if (now >= data.expiryTime()) {
                        it.remove();
                        Player player = plugin.getServer().getPlayer(uuid);
                        if (player != null && player.isOnline()) {
                            // restore health
                            player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(data.originalMaxHealth());
                            if (player.getHealth() > player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()) {
                                player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
                            }
                            // restore armor
                            if (data.originalArmor() != null) {
                                player.getInventory().setArmorContents(cloneArmor(data.originalArmor()));
                            }
                            player.sendMessage(colorize("&cTwoj kostium &dWalentynkowy &cwygasl!"));
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 20L * 60L, 20L * 60L); // run every 60 seconds
    }

    public void equipCostume(Player player, long expiryTime) {
        UUID uuid = player.getUniqueId();
        double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();

        // save original armor
        ItemStack[] originalArmor = cloneArmor(player.getInventory().getArmorContents());

        CostumeData data = new CostumeData(expiryTime, maxHealth, originalArmor);
        activeCostumes.put(uuid, data);

        // increase max health
        player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHealth + 10.0);
        player.setHealth(Math.min(player.getHealth() + 10.0, player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));

        // apply pink leather armor set (helmet, chestplate, leggings, boots)
        ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
        ItemStack chest = new ItemStack(Material.LEATHER_CHESTPLATE);
        ItemStack legs = new ItemStack(Material.LEATHER_LEGGINGS);
        ItemStack boots = new ItemStack(Material.LEATHER_BOOTS);

        LeatherArmorMeta helmMeta = (LeatherArmorMeta) helmet.getItemMeta();
        LeatherArmorMeta chestMeta = (LeatherArmorMeta) chest.getItemMeta();
        LeatherArmorMeta legsMeta = (LeatherArmorMeta) legs.getItemMeta();
        LeatherArmorMeta bootsMeta = (LeatherArmorMeta) boots.getItemMeta();

        if (helmMeta != null) helmMeta.setColor(org.bukkit.Color.fromRGB(0xFF69B4));
        if (chestMeta != null) chestMeta.setColor(org.bukkit.Color.fromRGB(0xFF69B4));
        if (legsMeta != null) legsMeta.setColor(org.bukkit.Color.fromRGB(0xFF69B4));
        if (bootsMeta != null) bootsMeta.setColor(org.bukkit.Color.fromRGB(0xFF69B4));

        if (helmMeta != null) helmet.setItemMeta(helmMeta);
        if (chestMeta != null) chest.setItemMeta(chestMeta);
        if (legsMeta != null) legs.setItemMeta(legsMeta);
        if (bootsMeta != null) boots.setItemMeta(bootsMeta);

        player.getInventory().setArmorContents(new ItemStack[]{helmet, chest, legs, boots});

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

        // restore armor
        if (data.originalArmor() != null) {
            player.getInventory().setArmorContents(cloneArmor(data.originalArmor()));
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
                // restore armor
                if (data.originalArmor() != null) {
                    player.getInventory().setArmorContents(cloneArmor(data.originalArmor()));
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
        meta.setColor(org.bukkit.Color.fromRGB(0xFF69B4));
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

    private ItemStack[] cloneArmor(ItemStack[] armor) {
        if (armor == null) return null;
        ItemStack[] copy = new ItemStack[armor.length];
        for (int i = 0; i < armor.length; i++) {
            copy[i] = (armor[i] == null) ? null : armor[i].clone();
        }
        return copy;
    }
}
