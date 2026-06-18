package com.ten_chlopak.anarchiaEventowki.listener;

import com.ten_chlopak.anarchiaEventowki.AnarchiaEventowki;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.ten_chlopak.anarchiaEventowki.utils.ColorUtil.colorize;

public class WedkaNielotaListener implements Listener {
    private final AnarchiaEventowki plugin;
    private final Map<UUID, Long> noElytraPlayers = new HashMap<>();

    public WedkaNielotaListener(AnarchiaEventowki plugin) {
        this.plugin = plugin;
        startNoElytraTask();
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        Player fisher = event.getPlayer();
        ItemStack rod = fisher.getInventory().getItemInMainHand();
        if (!plugin.isEventItem(rod, "wedka_nielota")) return;

        if (event.getState() == PlayerFishEvent.State.CAUGHT_ENTITY
                && event.getCaught() instanceof Player target) {

            int duration = plugin.getConfigManager().getItemInt("wedka_nielota", "duration", 60);
            long endTime = System.currentTimeMillis() + (duration * 1000L);
            noElytraPlayers.put(target.getUniqueId(), endTime);

            event.setCancelled(true);

            target.sendTitle(
                    colorize("&c&lKlqtwa nieloty!"),
                    colorize("&7Nie mozesz latac na elytrze przez " + duration + "s!"),
                    10, 60, 20
            );

            if (target.isGliding()) {
                target.setGliding(false);
            }
        }
    }

    private void startNoElytraTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            noElytraPlayers.entrySet().removeIf(entry -> {
                UUID uuid = entry.getKey();
                long endTime = entry.getValue();
                if (now >= endTime) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player != null && player.isOnline()) {
                        player.sendTitle(
                                colorize("&cKlqtwa nieloty zerwana!"),
                                colorize("&7Mozesz juz latac na elytrze!"),
                                10, 60, 20
                        );
                    }
                    return true;
                }
                Player player = Bukkit.getPlayer(uuid);
                if (player == null || !player.isOnline()) return true;
                if (player.isGliding()) {
                    player.setGliding(false);
                }
                return false;
            });
        }, 0L, 1L);
    }

    public boolean hasNoElytra(UUID uuid) {
        return noElytraPlayers.containsKey(uuid)
                && System.currentTimeMillis() < noElytraPlayers.get(uuid);
    }
}
