package net.onewaycraft.oneWayTeleportBow.service;

import java.util.Map;
import net.onewaycraft.oneWayTeleportBow.OneWayTeleportBowPlugin;
import net.onewaycraft.oneWayTeleportBow.config.PluginSettings;
import net.onewaycraft.oneWayTeleportBow.item.TeleportBowItemFactory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class AutoGiveService {

    private final OneWayTeleportBowPlugin plugin;
    private final TeleportBowItemFactory itemFactory;

    public AutoGiveService(OneWayTeleportBowPlugin plugin, TeleportBowItemFactory itemFactory) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
    }

    public boolean isEligible(Player player) {
        PluginSettings.AutoGiveSettings ag = plugin.getSettings().autoGive();
        if (!ag.enabled()) {
            return false;
        }
        if (!player.hasPermission(ag.permission())) {
            return false;
        }
        return ag.worlds().contains(player.getWorld().getName());
    }

    public boolean alreadyHasBow(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (itemFactory.isTeleportBow(item)) {
                return true;
            }
        }
        return false;
    }

    public void giveBow(Player player) {
        PlayerInventory inv = player.getInventory();
        int slot = plugin.getSettings().autoGive().slot();

        ItemStack existing = inv.getItem(slot);
        if (existing != null && !existing.getType().isAir() && !itemFactory.isProtectedItem(existing)) {
            inv.setItem(slot, null);
            Map<Integer, ItemStack> overflow = inv.addItem(existing);
            overflow.values().forEach(item ->
                    player.getWorld().dropItemNaturally(player.getLocation(), item));
        }

        inv.setItem(slot, itemFactory.createTeleportBow());
        giveArrowIfMissing(player);
    }

    private void giveArrowIfMissing(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (itemFactory.isTeleportArrow(item)) {
                return;
            }
        }
        player.getInventory().addItem(itemFactory.createTeleportArrow());
    }
}
