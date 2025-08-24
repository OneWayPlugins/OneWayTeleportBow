package net.onewaycraft.oneWayTeleportBow.command;

import net.onewaycraft.oneWayTeleportBow.OneWayTeleportBowPlugin;
import net.onewaycraft.oneWayTeleportBow.config.PluginConfigLoader;
import net.onewaycraft.oneWayTeleportBow.config.PluginSettings;
import net.onewaycraft.oneWayTeleportBow.item.TeleportBowItemFactory;
import net.onewaycraft.oneWayTeleportBow.lang.LangService;
import net.onewaycraft.oneWayTeleportBow.lang.LangService.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class TeleportBowCommand implements CommandExecutor {

    private final OneWayTeleportBowPlugin plugin;
    private final PluginSettings settings;
    private final LangService langService;
    private final TeleportBowItemFactory itemFactory;

    public TeleportBowCommand(
            OneWayTeleportBowPlugin plugin,
            PluginSettings settings,
            LangService langService,
            TeleportBowItemFactory itemFactory
    ) {
        this.plugin = plugin;
        this.settings = settings;
        this.langService = langService;
        this.itemFactory = itemFactory;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            return handleReload(sender);
        }

        if (!(sender instanceof Player player)) {
            langService.send(sender, "messages.player-only");
            return true;
        }

        if (!player.hasPermission(settings.command().permission())) {
            langService.send(player, "messages.no-permission");
            return true;
        }

        player.getInventory().addItem(itemFactory.createTeleportBow());
        player.getInventory().addItem(itemFactory.createTeleportArrow());
        langService.send(
                player,
                "messages.bow-received",
                new Placeholder("bow", itemFactory.displayName())
        );
        return true;
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("onewayteleportbow.reload")) {
            langService.send(sender, "messages.no-permission");
            return true;
        }

        plugin.setSettings(new PluginConfigLoader(plugin).load());
        langService.reload();
        plugin.getAutoGiveService().repositionBows(plugin.getServer().getOnlinePlayers());
        langService.send(sender, "messages.config-loaded");
        return true;
    }
}
