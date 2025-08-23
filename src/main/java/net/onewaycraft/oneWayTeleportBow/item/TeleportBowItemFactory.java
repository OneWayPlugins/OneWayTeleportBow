package net.onewaycraft.oneWayTeleportBow.item;

import java.util.Optional;
import java.util.UUID;
import net.onewaycraft.oneWayTeleportBow.OneWayTeleportBowPlugin;
import net.onewaycraft.oneWayTeleportBow.config.PluginSettings;
import net.onewaycraft.oneWayTeleportBow.lang.LangService;
import net.onewaycraft.oneWayTeleportBow.util.TextFormatter;
import org.bukkit.Material;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class TeleportBowItemFactory {

    private final PluginSettings settings;
    private final LangService langService;
    private final TeleportBowKeys keys;

    public TeleportBowItemFactory(
            OneWayTeleportBowPlugin plugin,
            PluginSettings settings,
            LangService langService
    ) {
        this.settings = settings;
        this.langService = langService;
        this.keys = new TeleportBowKeys(plugin);
    }

    public ItemStack createTeleportBow() {
        Material material = resolveMaterial(settings.bowItem().material());
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return item;
        }

        meta.setDisplayName(TextFormatter.colorize(settings.bowItem().displayName()));
        meta.setLore(TextFormatter.colorize(settings.bowItem().lore()));
        meta.setUnbreakable(settings.bowItem().unbreakable());
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE);

        if (settings.bowItem().glowing()) {
            meta.addEnchant(org.bukkit.enchantments.Enchantment.INFINITY, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(keys.bowMarkerKey(), PersistentDataType.BYTE, (byte) 1);

        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createTeleportArrow() {
        ItemStack arrow = new ItemStack(Material.ARROW, 1);
        ItemMeta meta = arrow.getItemMeta();

        if (meta != null) {
            meta.getPersistentDataContainer().set(keys.arrowMarkerKey(), PersistentDataType.BYTE, (byte) 1);
            arrow.setItemMeta(meta);
        }

        return arrow;
    }

    public boolean isTeleportBow(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            return false;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) {
            return false;
        }

        Byte marker = meta.getPersistentDataContainer().get(keys.bowMarkerKey(), PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }

    public boolean isTeleportArrow(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            return false;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) {
            return false;
        }

        Byte marker = meta.getPersistentDataContainer().get(keys.arrowMarkerKey(), PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }

    public boolean isProtectedItem(ItemStack itemStack) {
        return isTeleportBow(itemStack) || isTeleportArrow(itemStack);
    }

    public void markProjectile(Projectile projectile, UUID shooterId) {
        PersistentDataContainer container = projectile.getPersistentDataContainer();
        container.set(keys.projectileMarkerKey(), PersistentDataType.BYTE, (byte) 1);
        container.set(keys.shooterIdKey(), PersistentDataType.STRING, shooterId.toString());
    }

    public boolean isTeleportProjectile(Projectile projectile) {
        Byte marker = projectile.getPersistentDataContainer().get(keys.projectileMarkerKey(), PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }

    public Optional<UUID> readShooterId(Projectile projectile) {
        String value = projectile.getPersistentDataContainer().get(keys.shooterIdKey(), PersistentDataType.STRING);
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        try {
            return Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public String displayName() {
        return TextFormatter.colorize(settings.bowItem().displayName());
    }

    public String commandName() {
        return settings.command().giveCommandName();
    }

    public String givePermission() {
        return settings.command().permission();
    }

    public String bowReceivedMessage() {
        return langService.read("messages.bow-received");
    }

    private Material resolveMaterial(String name) {
        Material material = Material.matchMaterial(name);
        if (material == null || !material.isItem()) {
            return Material.BOW;
        }
        return material;
    }
}
