package com.ten_chlopak.anarchiaEventowki.manager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public void setCooldown(UUID playerId, long millis) {
        cooldowns.put(playerId, System.currentTimeMillis() + millis);
    }

    public boolean isOnCooldown(UUID playerId) {
        Long endTime = cooldowns.get(playerId);
        if (endTime == null) return false;
        if (System.currentTimeMillis() >= endTime) {
            cooldowns.remove(playerId);
            return false;
        }
        return true;
    }

    public long getRemainingMillis(UUID playerId) {
        Long endTime = cooldowns.get(playerId);
        if (endTime == null) return 0;
        long remaining = endTime - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    public long getRemainingSeconds(UUID playerId) {
        return getRemainingMillis(playerId) / 1000 + 1;
    }

    public Map<UUID, Long> getCooldowns() {
        return cooldowns;
    }
}
