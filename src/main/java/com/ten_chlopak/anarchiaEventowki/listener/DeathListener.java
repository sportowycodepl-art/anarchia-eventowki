package com.ten_chlopak.anarchiaEventowki.listener;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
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
    }

    private void handleTotem(Player player, PlayerDeathEvent event) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();

        boolean inMain = plugin.isEventItem(mainHand, "totem_ulaskawienia");
        boolean inOff = plugin.isEventItem(offHand, "totem_ulaskawienia");

        if (!inMain && !inOff) return;

        event.setKeepInventory(true);
        List<ItemStack> drops = event.getDrops();
        drops.clear();
        event.setKeepLevel(true);
        event.setDroppedExp(0);

        if (inMain) {
            player.getInventory().setItemInMainHand(null);
        }
        if (inOff) {
            player.getInventory().setItemInOffHand(null);
        }
    }
}
