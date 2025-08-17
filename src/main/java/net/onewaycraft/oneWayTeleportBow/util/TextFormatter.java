package net.onewaycraft.onewayteleportbow.util;

import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;

public final class TextFormatter {

    private TextFormatter() {
    }

    public static String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    public static List<String> colorize(List<String> lines) {
        return lines.stream()
                .map(TextFormatter::colorize)
                .collect(Collectors.toList());
    }
}
