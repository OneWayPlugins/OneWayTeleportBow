package net.onewaycraft.onewayteleportbow;

import net.onewaycraft.onewayteleportbow.config.PluginConfigLoader;
import net.onewaycraft.onewayteleportbow.config.PluginSettings;
import net.onewaycraft.onewayteleportbow.lang.LangService;
import org.bukkit.plugin.java.JavaPlugin;

public final class OneWayTeleportBowPlugin extends JavaPlugin {

    private PluginSettings settings;
    private LangService langService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveBundledResourceIfMissing("lang.yml");

        PluginConfigLoader configLoader = new PluginConfigLoader(this);
        this.settings = configLoader.load();
        this.langService = new LangService(this);

        getLogger().info("OneWayTeleportBow enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("OneWayTeleportBow disabled.");
    }

    public PluginSettings getSettings() {
        return settings;
    }

    public LangService getLangService() {
        return langService;
    }

    private void saveBundledResourceIfMissing(String resourcePath) {
        if (!getDataFolder().exists() && !getDataFolder().mkdirs()) {
            getLogger().warning("Could not create plugin data folder.");
        }

        if (!new java.io.File(getDataFolder(), resourcePath).exists()) {
            saveResource(resourcePath, false);
        }
    }
}
