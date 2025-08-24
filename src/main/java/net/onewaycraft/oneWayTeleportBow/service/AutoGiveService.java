package net.onewaycraft.oneWayTeleportBow.service;

import java.util.Collection;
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

    public void repositionBows(Collection<? extends Player> players) {
        int newSlot = plugin.getSettings().autoGive().slot();

        for (Player player : players) {
            if (!isEligible(player)) {
                continue;
            }

            PlayerInventory inv = player.getInventory();
            int currentSlot = findBowSlot(inv);

            if (currentSlot == -1) {
                continue;
            }

            if (currentSlot == newSlot) {
                continue;
            }

            ItemStack bow = inv.getItem(currentSlot);
            inv.setItem(currentSlot, null);

            ItemStack displaced = inv.getItem(newSlot);
            if (displaced != null && !displaced.getType().isAir() && !itemFactory.isProtectedItem(displaced)) {
                inv.setItem(newSlot, null);
                Map<Integer, ItemStack> overflow = inv.addItem(displaced);
                overflow.values().forEach(item ->
                        player.getWorld().dropItemNaturally(player.getLocation(), item));
            }

            inv.setItem(newSlot, bow);
            player.updateInventory();
        }
    }

    private void giveArrowIfMissing(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (itemFactory.isTeleportArrow(item)) {
                return;
            }
        }
        player.getInventory().addItem(itemFactory.createTeleportArrow());
    }

    private int findBowSlot(PlayerInventory inv) {
        for (int i = 0; i < inv.getSize(); i++) {
            if (itemFactory.isTeleportBow(inv.getItem(i))) {
                return i;
            }
        }
        return -1;
    }
}
