package net.onewaycraft.onewayteleportbow.config;

import java.util.List;

public record PluginSettings(
        BowItemSettings bowItem,
        TeleportSettings teleport,
        CommandSettings command
) {
    public record BowItemSettings(
            String material,
            String displayName,
            List<String> lore,
            boolean unbreakable,
            boolean glowing
    ) {
    }

    public record TeleportSettings(
            long cooldownSeconds,
            boolean preventFallDamage,
            boolean playSound
    ) {
    }

    public record CommandSettings(
            String giveCommandName,
            String permission
    ) {
    }
}
