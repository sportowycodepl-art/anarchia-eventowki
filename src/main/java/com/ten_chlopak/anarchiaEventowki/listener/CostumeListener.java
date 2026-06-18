package com.ten_chlopak.anarchiaEventowki.listener;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.eventowki.costume.KostiumWalentynkowy;
import com.ten_chlopak.anarchiaEventowki.manager.CostumeManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class CostumeListener implements Listener {
    private final AnarchiaEventowki plugin;

    public CostumeListener(AnarchiaEventowki plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null || !plugin.isEventItem(item, "kostium_walentynkowy")) return;

        event.setCancelled(true);

        CostumeManager costumeManager = plugin.getCostumeManager();
        if (costumeManager.hasCostumeEquipped(player.getUniqueId())) {
            player.sendMessage(colorize("&cMasz juz zalo\u017cony kostium! Uzyj /szafka aby go zdjac."));
            return;
        }

        KostiumWalentynkowy kostium = (KostiumWalentynkowy) plugin.getRegistry().get("kostium_walentynkowy");
        long expiry = kostium.getExpiry(item);
        if (expiry <= System.currentTimeMillis()) {
            player.sendMessage(colorize("&cTen kostium wygasl!"));
            return;
        }

        costumeManager.equipCostume(player, expiry);
        item.setAmount(item.getAmount() - 1);
    }

    @EventHandler
    public void onFallDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (!plugin.getCostumeManager().hasCostumeEquipped(player.getUniqueId())) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onDamageTaken(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!plugin.getCostumeManager().hasCostumeEquipped(player.getUniqueId())) return;
        if (event.isCancelled()) return;
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) return;
        event.setDamage(event.getDamage() * 0.95);
    }

    @EventHandler
    public void onDamageDealt(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (!plugin.getCostumeManager().hasCostumeEquipped(player.getUniqueId())) return;
        event.setDamage(event.getDamage() * 1.1);
    }
}
