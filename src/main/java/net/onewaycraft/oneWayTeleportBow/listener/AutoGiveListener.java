package net.onewaycraft.oneWayTeleportBow.listener;

import net.onewaycraft.oneWayTeleportBow.item.TeleportBowItemFactory;
import net.onewaycraft.oneWayTeleportBow.lang.LangService;
import net.onewaycraft.oneWayTeleportBow.lang.LangService.Placeholder;
import net.onewaycraft.oneWayTeleportBow.service.AutoGiveService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class AutoGiveListener implements Listener {

    private final LangService langService;
    private final TeleportBowItemFactory itemFactory;
    private final AutoGiveService autoGiveService;

    public AutoGiveListener(
            LangService langService,
            TeleportBowItemFactory itemFactory,
            AutoGiveService autoGiveService
    ) {
        this.langService = langService;
        this.itemFactory = itemFactory;
        this.autoGiveService = autoGiveService;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        tryGive(event.getPlayer());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        tryGive(event.getPlayer());
    }

    private void tryGive(Player player) {
        if (!autoGiveService.isEligible(player)) {
            return;
        }
        if (autoGiveService.alreadyHasBow(player)) {
            return;
        }
        autoGiveService.giveBow(player);
        langService.send(
                player,
                "messages.autogive-received",
                new Placeholder("bow", itemFactory.displayName())
        );
    }
}
