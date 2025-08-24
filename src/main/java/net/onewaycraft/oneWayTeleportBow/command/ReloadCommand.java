package net.onewaycraft.oneWayTeleportBow.command;

import net.onewaycraft.oneWayTeleportBow.OneWayTeleportBowPlugin;
import net.onewaycraft.oneWayTeleportBow.config.PluginConfigLoader;
import net.onewaycraft.oneWayTeleportBow.lang.LangService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public final class ReloadCommand implements CommandExecutor {

    private final OneWayTeleportBowPlugin plugin;
    private final LangService langService;

    public ReloadCommand(OneWayTeleportBowPlugin plugin, LangService langService) {
        this.plugin = plugin;
        this.langService = langService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("onewayteleportbow.reload")) {
            langService.send(sender, "messages.no-permission");
            return true;
        }

        PluginConfigLoader configLoader = new PluginConfigLoader(plugin);
        plugin.setSettings(configLoader.load());
        langService.reload();
        plugin.getAutoGiveService().repositionBows(plugin.getServer().getOnlinePlayers());

        langService.send(sender, "messages.config-loaded");
        return true;
    }
}
