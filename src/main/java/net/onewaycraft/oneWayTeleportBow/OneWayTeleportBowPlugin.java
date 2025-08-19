package net.onewaycraft.oneWayTeleportBow;

import net.onewaycraft.oneWayTeleportBow.command.TeleportBowCommand;
import net.onewaycraft.oneWayTeleportBow.config.PluginConfigLoader;
import net.onewaycraft.oneWayTeleportBow.config.PluginSettings;
import net.onewaycraft.oneWayTeleportBow.item.TeleportBowItemFactory;
import net.onewaycraft.oneWayTeleportBow.lang.LangService;
import net.onewaycraft.oneWayTeleportBow.listener.AutoGiveListener;
import net.onewaycraft.oneWayTeleportBow.listener.BowProtectionListener;
import net.onewaycraft.oneWayTeleportBow.listener.TeleportArrowHitListener;
import net.onewaycraft.oneWayTeleportBow.listener.TeleportBowShootListener;
import net.onewaycraft.oneWayTeleportBow.service.AutoGiveService;
import net.onewaycraft.oneWayTeleportBow.service.CooldownService;
import net.onewaycraft.oneWayTeleportBow.service.TeleportService;
import org.bukkit.command.PluginCommand;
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

        TeleportBowItemFactory itemFactory = new TeleportBowItemFactory(this, settings, langService);
        CooldownService cooldownService = new CooldownService();
        TeleportService teleportService = new TeleportService(settings);

        registerCommand(itemFactory);
        registerListeners(itemFactory, cooldownService, teleportService);

        if (settings.autoGive().enabled()) {
            AutoGiveService autoGiveService = new AutoGiveService(settings, itemFactory);
            registerAutoGiveListeners(itemFactory, autoGiveService);
            getLogger().info("Auto-give enabled for worlds: " + settings.autoGive().worlds());
        }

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

    private void registerCommand(TeleportBowItemFactory itemFactory) {
        PluginCommand command = getCommand("teleportbow");
        if (command == null) {
            getLogger().severe("Command 'teleportbow' is not declared in plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        command.setExecutor(new TeleportBowCommand(settings, langService, itemFactory));
    }

    private void registerListeners(
            TeleportBowItemFactory itemFactory,
            CooldownService cooldownService,
            TeleportService teleportService
    ) {
        getServer().getPluginManager().registerEvents(
                new TeleportBowShootListener(settings, langService, itemFactory, cooldownService),
                this
        );
        getServer().getPluginManager().registerEvents(
                new TeleportArrowHitListener(langService, itemFactory, teleportService),
                this
        );
    }

    private void registerAutoGiveListeners(
            TeleportBowItemFactory itemFactory,
            AutoGiveService autoGiveService
    ) {
        getServer().getPluginManager().registerEvents(
                new AutoGiveListener(langService, itemFactory, autoGiveService),
                this
        );
        getServer().getPluginManager().registerEvents(
                new BowProtectionListener(itemFactory, langService),
                this
        );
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
