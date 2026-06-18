package com.ten_chlopak.anarchiaEventowki.gui;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.manager.CostumeManager;
import net.milkbowl.vault.economy.Economy;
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

public class SzafkaGUI implements Listener {
    private final AnarchiaEventowki plugin;

    public SzafkaGUI(AnarchiaEventowki plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, colorize("&8Twoj kostium"));
        CostumeManager costumeManager = plugin.getCostumeManager();

        if (costumeManager.hasCostumeEquipped(player.getUniqueId())) {
            CostumeManager.CostumeData data = costumeManager.getCostumeData(player.getUniqueId());
            long remaining = data.expiryTime() - System.currentTimeMillis();
            String timeStr = formatTime(remaining);

            ItemStack info = new ItemStack(Material.LEATHER_CHESTPLATE);
            ItemMeta infoMeta = info.getItemMeta();
            if (infoMeta instanceof LeatherArmorMeta lam) {
                lam.setColor(Color.fromRGB(0xFF69B4));
            }
            infoMeta.setDisplayName(colorize("&d&lKostium &5&lwalentynkowy"));
            infoMeta.setLore(Arrays.asList(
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
                    colorize("&aKostium wygasnie: za " + timeStr)
            ));
            info.setItemMeta(infoMeta);

            ItemStack extend = new ItemStack(Material.GOLD_INGOT);
            ItemMeta extendMeta = extend.getItemMeta();
            extendMeta.setDisplayName(colorize("&6&lPrzedluz kostium"));
            extendMeta.setLore(Arrays.asList(
                    colorize("&7Koszt: &65000 &7z Vault"),
                    colorize("&7Przedluza kostium o 30 dni")
            ));
            extend.setItemMeta(extendMeta);

            ItemStack remove = new ItemStack(Material.BARRIER);
            ItemMeta removeMeta = remove.getItemMeta();
            removeMeta.setDisplayName(colorize("&c&lZdejmij kostium"));
            removeMeta.setLore(Arrays.asList(
                    colorize("&7Zdejmuje kostium i przywraca"),
                    colorize("&7normalny wyglad zbroi")
            ));
            remove.setItemMeta(removeMeta);

            inv.setItem(11, extend);
            inv.setItem(13, info);
            inv.setItem(15, remove);
        } else {
            ItemStack noCostume = new ItemStack(Material.BARRIER);
            ItemMeta meta = noCostume.getItemMeta();
            meta.setDisplayName(colorize("&c&lBrak kostiumu"));
            meta.setLore(Arrays.asList(
                    colorize("&7Nie masz zalozonego zadnego kostiumu."),
                    colorize("&7Kup kostium na serwerze lub od admina!")
            ));
            noCostume.setItemMeta(meta);

            inv.setItem(13, noCostume);
        }

        fillBorders(inv);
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
        if (!event.getView().getTitle().equals(colorize("&8Twoj kostium"))) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;
        event.setCancelled(true);
        if (event.getCurrentItem() == null) return;

        int slot = event.getSlot();
        if (slot == 13) return;

        CostumeManager costumeManager = plugin.getCostumeManager();
        if (!costumeManager.hasCostumeEquipped(player.getUniqueId())) return;

        if (slot == 11) {
            Economy economy = plugin.getEconomy();
            if (economy == null) {
                player.sendMessage(colorize("&cVault nie jest dostepny!"));
                return;
            }
            if (economy.getBalance(player) < 5000) {
                player.sendMessage(colorize("&cNie masz wystarczajaco srodkow! Potrzebujesz 5000."));
                return;
            }
            economy.withdrawPlayer(player, 5000);
            CostumeManager.CostumeData data = costumeManager.getCostumeData(player.getUniqueId());
            if (data != null) {
                long newExpiry = data.expiryTime() + (30L * 24 * 60 * 60 * 1000);
                costumeManager.getActiveCostumes().put(player.getUniqueId(),
                        new CostumeManager.CostumeData(newExpiry, data.originalMaxHealth(), data.originalArmor()));
                player.sendMessage(colorize("&aPrzedluzono kostium o 30 dni!"));
            }
            open(player);
        } else if (slot == 15) {
            costumeManager.removeCostume(player);
            player.closeInventory();
        }
    }

    private String formatTime(long millis) {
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
