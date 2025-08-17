package net.onewaycraft.oneWayTeleportBow.listener;

import java.util.UUID;
import net.onewaycraft.oneWayTeleportBow.item.TeleportBowItemFactory;
import net.onewaycraft.oneWayTeleportBow.lang.LangService;
import net.onewaycraft.oneWayTeleportBow.service.TeleportService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;

public final class TeleportArrowHitListener implements Listener {

    private final LangService langService;
    private final TeleportBowItemFactory itemFactory;
    private final TeleportService teleportService;

    public TeleportArrowHitListener(
            LangService langService,
            TeleportBowItemFactory itemFactory,
            TeleportService teleportService
    ) {
        this.langService = langService;
        this.itemFactory = itemFactory;
        this.teleportService = teleportService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();

        if (!itemFactory.isTeleportProjectile(projectile)) {
            return;
        }

        UUID shooterId = itemFactory.readShooterId(projectile).orElse(null);
        if (shooterId == null) {
            return;
        }

        Player player = Bukkit.getPlayer(shooterId);
        if (player == null || !player.isOnline() || player.isDead()) {
            return;
        }

        boolean teleported = teleportService.teleportToImpact(player, event);
        if (teleported) {
            langService.send(player, "messages.teleported");
        } else {
            langService.send(player, "messages.teleport-failed");
        }
    }
}
