package com.ten_chlopak.anarchiaEventowki.listener;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.manager.CostumeManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class DeathListener implements Listener {
    private final AnarchiaEventowki plugin;

    public DeathListener(AnarchiaEventowki plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (plugin.isEventItem(mainHand, "totem_ulaskawienia")
                || plugin.isEventItem(offHand, "totem_ulaskawienia")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        handleTotem(player, event);
        handleCostumeProtection(player, event);
    }

    private void handleTotem(Player player, PlayerDeathEvent event) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();

        boolean hasTotem = plugin.isEventItem(mainHand, "totem_ulaskawienia")
                || plugin.isEventItem(offHand, "totem_ulaskawienia");

        if (!hasTotem) return;

        event.setKeepInventory(true);
        List<ItemStack> drops = event.getDrops();
        drops.clear();
        event.setKeepLevel(true);
        event.setDroppedExp(0);
    }

    private void handleCostumeProtection(Player player, PlayerDeathEvent event) {
        CostumeManager costumeManager = plugin.getCostumeManager();
        if (!costumeManager.hasCostumeEquipped(player.getUniqueId())) return;

        event.getDrops().removeIf(item ->
                item != null && item.getType() == Material.LEATHER_CHESTPLATE
                        && plugin.isEventItem(item, "kostium_walentynkowy")
        );
    }
}
