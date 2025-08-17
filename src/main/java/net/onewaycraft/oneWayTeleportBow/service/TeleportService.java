package net.onewaycraft.oneWayTeleportBow.service;

import net.onewaycraft.oneWayTeleportBow.config.PluginSettings;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.entity.ProjectileHitEvent;

public final class TeleportService {

    private final PluginSettings settings;

    public TeleportService(PluginSettings settings) {
        this.settings = settings;
    }

    public boolean teleportToImpact(Player player, ProjectileHitEvent event) {
        Location destination = resolveDestination(player, event);
        boolean teleported = player.teleport(destination, PlayerTeleportEvent.TeleportCause.PLUGIN);

        if (!teleported) {
            return false;
        }

        if (settings.teleport().preventFallDamage()) {
            player.setFallDistance(0F);
        }

        if (settings.teleport().playSound()) {
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0F, 1.0F);
        }

        return true;
    }

    private Location resolveDestination(Player player, ProjectileHitEvent event) {
        Location destination;
        Block hitBlock = event.getHitBlock();

        if (hitBlock != null) {
            destination = hitBlock.getLocation().add(0.5D, 1.0D, 0.5D);
        } else if (event.getHitEntity() != null) {
            destination = event.getHitEntity().getLocation().clone().add(0D, 0.1D, 0D);
        } else {
            destination = event.getEntity().getLocation().clone().add(0D, 0.1D, 0D);
        }

        destination.setYaw(player.getLocation().getYaw());
        destination.setPitch(player.getLocation().getPitch());
        return destination;
    }
}
