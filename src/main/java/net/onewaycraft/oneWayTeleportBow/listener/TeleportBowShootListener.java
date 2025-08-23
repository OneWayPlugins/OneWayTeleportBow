package net.onewaycraft.oneWayTeleportBow.listener;

import net.onewaycraft.oneWayTeleportBow.config.PluginSettings;
import net.onewaycraft.oneWayTeleportBow.item.TeleportBowItemFactory;
import net.onewaycraft.oneWayTeleportBow.lang.LangService;
import net.onewaycraft.oneWayTeleportBow.lang.LangService.Placeholder;
import net.onewaycraft.oneWayTeleportBow.service.CooldownService;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;

public final class TeleportBowShootListener implements Listener {

    private final PluginSettings settings;
    private final LangService langService;
    private final TeleportBowItemFactory itemFactory;
    private final CooldownService cooldownService;

    public TeleportBowShootListener(
            PluginSettings settings,
            LangService langService,
            TeleportBowItemFactory itemFactory,
            CooldownService cooldownService
    ) {
        this.settings = settings;
        this.langService = langService;
        this.itemFactory = itemFactory;
        this.cooldownService = cooldownService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        ItemStack bow = event.getBow();
        if (!itemFactory.isTeleportBow(bow)) {
            return;
        }

        long remaining = cooldownService.remainingSeconds(player.getUniqueId());
        if (remaining > 0) {
            event.setCancelled(true);
            langService.send(
                    player,
                    "messages.on-cooldown",
                    new Placeholder("seconds", String.valueOf(remaining))
            );
            player.updateInventory();
            return;
        }

        if (!(event.getProjectile() instanceof Projectile projectile)) {
            return;
        }

        itemFactory.markProjectile(projectile, player.getUniqueId());
        cooldownService.start(player.getUniqueId(), settings.teleport().cooldownSeconds());
        event.setConsumeItem(false);
    }
}
