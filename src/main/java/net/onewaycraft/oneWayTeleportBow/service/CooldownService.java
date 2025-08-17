package net.onewaycraft.oneWayTeleportBow.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownService {

    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public void start(UUID playerId, long cooldownSeconds) {
        if (cooldownSeconds <= 0) {
            cooldowns.remove(playerId);
            return;
        }

        long expiresAt = System.currentTimeMillis() + (cooldownSeconds * 1000L);
        cooldowns.put(playerId, expiresAt);
    }

    public long remainingSeconds(UUID playerId) {
        Long expiresAt = cooldowns.get(playerId);
        if (expiresAt == null) {
            return 0L;
        }

        long remainingMillis = expiresAt - System.currentTimeMillis();
        if (remainingMillis <= 0) {
            cooldowns.remove(playerId);
            return 0L;
        }

        long seconds = remainingMillis / 1000L;
        return remainingMillis % 1000L == 0 ? seconds : seconds + 1;
    }
}
