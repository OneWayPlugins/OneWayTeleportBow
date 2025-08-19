package net.onewaycraft.oneWayTeleportBow.listener;

import net.onewaycraft.oneWayTeleportBow.item.TeleportBowItemFactory;
import net.onewaycraft.oneWayTeleportBow.lang.LangService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public final class BowProtectionListener implements Listener {

    private final TeleportBowItemFactory itemFactory;
    private final LangService langService;

    public BowProtectionListener(TeleportBowItemFactory itemFactory, LangService langService) {
        this.itemFactory = itemFactory;
        this.langService = langService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDropItem(PlayerDropItemEvent event) {
        if (itemFactory.isTeleportBow(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
            langService.send(event.getPlayer(), "messages.autogive-cannot-drop");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (itemFactory.isTeleportBow(event.getCurrentItem())) {
            event.setCancelled(true);
            langService.send(player, "messages.autogive-cannot-move");
            return;
        }

        if (itemFactory.isTeleportBow(event.getCursor())) {
            event.setCancelled(true);
            langService.send(player, "messages.autogive-cannot-move");
            return;
        }

        if (event.getClick().name().contains("NUMBER_KEY")) {
            ItemStack hotbarItem = player.getInventory().getItem(event.getHotbarButton());
            if (itemFactory.isTeleportBow(hotbarItem)) {
                event.setCancelled(true);
                langService.send(player, "messages.autogive-cannot-move");
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (itemFactory.isTeleportBow(event.getOldCursor())) {
            event.setCancelled(true);
            langService.send(player, "messages.autogive-cannot-move");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        if (itemFactory.isTeleportBow(event.getOffHandItem())
                || itemFactory.isTeleportBow(event.getMainHandItem())) {
            event.setCancelled(true);
            langService.send(event.getPlayer(), "messages.autogive-cannot-move");
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(itemFactory::isTeleportBow);
    }
}
