package com.ten_chlopak.anarchiaEventowki.listener;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import com.ten_chlopak.anarchiaEventowki.manager.CooldownManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class SurferRodListener implements Listener {
    private final AnarchiaEventowki plugin;
    private final Set<UUID> activeCasts = new HashSet<>();

    public SurferRodListener(AnarchiaEventowki plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!plugin.isEventItem(item, "wedka_surferka")) return;

        if (event.getState() == PlayerFishEvent.State.FISHING) {
            activeCasts.add(player.getUniqueId());
            return;
        }

        if (!activeCasts.remove(player.getUniqueId())) return;

        CooldownManager cooldownManager = plugin.getCooldownManager();
        if (cooldownManager.isOnCooldown(player.getUniqueId())) {
            long remaining = cooldownManager.getRemainingSeconds(player.getUniqueId());
            player.sendTitle(colorize("&cUmiejetnosc w odnowieniu"),
                    colorize("&fdo uzycia za: &e" + remaining + "s"),
                    0, 40, 10);
            return;
        }

        double power = plugin.getConfigManager().getItemDouble("wedka_surferka", "launch_power", 2.0);
        Vector direction = player.getLocation().getDirection().normalize().multiply(power);
        player.setVelocity(direction);

        int cooldown = plugin.getConfigManager().getItemInt("wedka_surferka", "cooldown", 30);
        cooldownManager.setCooldown(player.getUniqueId(), cooldown * 1000L);
    }
}
