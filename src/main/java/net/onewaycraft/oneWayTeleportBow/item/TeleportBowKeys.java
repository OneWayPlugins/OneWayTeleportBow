package net.onewaycraft.oneWayTeleportBow.item;

import net.onewaycraft.oneWayTeleportBow.OneWayTeleportBowPlugin;
import org.bukkit.NamespacedKey;

public final class TeleportBowKeys {

    private final NamespacedKey bowMarkerKey;
    private final NamespacedKey arrowMarkerKey;
    private final NamespacedKey projectileMarkerKey;
    private final NamespacedKey shooterIdKey;

    public TeleportBowKeys(OneWayTeleportBowPlugin plugin) {
        this.bowMarkerKey = new NamespacedKey(plugin, "teleport_bow_item");
        this.arrowMarkerKey = new NamespacedKey(plugin, "teleport_bow_arrow_item");
        this.projectileMarkerKey = new NamespacedKey(plugin, "teleport_bow_arrow");
        this.shooterIdKey = new NamespacedKey(plugin, "teleport_bow_shooter");
    }

    public NamespacedKey bowMarkerKey() {
        return bowMarkerKey;
    }

    public NamespacedKey arrowMarkerKey() {
        return arrowMarkerKey;
    }

    public NamespacedKey projectileMarkerKey() {
        return projectileMarkerKey;
    }

    public NamespacedKey shooterIdKey() {
        return shooterIdKey;
    }
}
