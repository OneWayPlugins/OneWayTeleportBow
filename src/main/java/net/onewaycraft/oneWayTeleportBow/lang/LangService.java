package net.onewaycraft.oneWayTeleportBow.lang;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;
import net.onewaycraft.oneWayTeleportBow.OneWayTeleportBowPlugin;
import net.onewaycraft.oneWayTeleportBow.util.TextFormatter;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public final class LangService {

    private final OneWayTeleportBowPlugin plugin;
    private FileConfiguration langConfig;
    private String prefix;

    public LangService(OneWayTeleportBowPlugin plugin) {
        this.plugin = plugin;
        this.langConfig = loadLangConfig(plugin);
        this.prefix = TextFormatter.colorize(langConfig.getString("messages.prefix", "&7[TeleportBow]&r "));
    }

    public void reload() {
        this.langConfig = loadLangConfig(plugin);
        this.prefix = TextFormatter.colorize(langConfig.getString("messages.prefix", "&7[TeleportBow]&r "));
    }

    public void send(CommandSender sender, String key) {
        String message = langConfig.getString(key, key);
        sender.sendMessage(prefix + TextFormatter.colorize(message));
    }

    public void send(CommandSender sender, String key, Placeholder... placeholders) {
        String message = langConfig.getString(key, key);
        sender.sendMessage(prefix + TextFormatter.colorize(applyPlaceholders(message, placeholders)));
    }

    public List<String> readList(String key) {
        List<String> values = langConfig.getStringList(key);
        return values.stream()
                .map(TextFormatter::colorize)
                .collect(Collectors.toList());
    }

    public String read(String key) {
        return TextFormatter.colorize(langConfig.getString(key, key));
    }

    private static FileConfiguration loadLangConfig(OneWayTeleportBowPlugin plugin) {
        File langFile = new File(plugin.getDataFolder(), "lang.yml");
        return YamlConfiguration.loadConfiguration(langFile);
    }

    private String applyPlaceholders(String message, Placeholder... placeholders) {
        String result = message;
        for (Placeholder placeholder : placeholders) {
            result = result.replace("{" + placeholder.key() + "}", placeholder.value());
        }
        return result;
    }

    public record Placeholder(String key, String value) {
    }
}
