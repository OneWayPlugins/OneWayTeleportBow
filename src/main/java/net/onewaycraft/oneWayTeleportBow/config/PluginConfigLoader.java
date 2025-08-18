package net.onewaycraft.oneWayTeleportBow.config;

import java.util.List;
import net.onewaycraft.oneWayTeleportBow.OneWayTeleportBowPlugin;
import org.bukkit.configuration.file.FileConfiguration;

public final class PluginConfigLoader {

    private final OneWayTeleportBowPlugin plugin;

    public PluginConfigLoader(OneWayTeleportBowPlugin plugin) {
        this.plugin = plugin;
    }

    public PluginSettings load() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        PluginSettings.BowItemSettings bowItemSettings = new PluginSettings.BowItemSettings(
                config.getString("bow.material", "BOW"),
                config.getString("bow.display-name", "&bTeleport Bow"),
                readLore(config.getStringList("bow.lore")),
                config.getBoolean("bow.unbreakable", true),
                config.getBoolean("bow.glowing", true)
        );

        PluginSettings.TeleportSettings teleportSettings = new PluginSettings.TeleportSettings(
                config.getLong("teleport.cooldown-seconds", 3L),
                config.getBoolean("teleport.prevent-fall-damage", true),
                config.getBoolean("teleport.play-sound", true)
        );

        PluginSettings.CommandSettings commandSettings = new PluginSettings.CommandSettings(
                config.getString("command.give-name", "teleportbow"),
                config.getString("command.permission", "onewayteleportbow.give")
        );

        PluginSettings.AutoGiveSettings autoGiveSettings = new PluginSettings.AutoGiveSettings(
                config.getBoolean("auto-give.enabled", false),
                config.getInt("auto-give.slot", 4),
                config.getStringList("auto-give.worlds"),
                config.getString("auto-give.permission", "onewayteleportbow.autogive")
        );

        return new PluginSettings(bowItemSettings, teleportSettings, commandSettings, autoGiveSettings);
    }

    private List<String> readLore(List<String> lore) {
        return lore == null ? List.of() : List.copyOf(lore);
    }
}
