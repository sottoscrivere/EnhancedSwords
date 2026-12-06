package me.sottoscrivere.articsword.utils;

import me.sottoscrivere.articsword.ArticSword;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Centralizes access to configurable messages, placeholders, and GUI/settings text.
 */
public final class Messages {

    private Messages() {
    }

    private static FileConfiguration cfg() {
        return ArticSword.getInstance().getConfig();
    }

    public static String getPrefix() {
        return Color.color(cfg().getString("messages.prefix", "&3Enhanced&bSwords &8| &7"));
    }

    /**
     * Reads a raw string from config, replaces %prefix% and any key/value pairs, and applies color codes.
     */
    public static String format(String path, String def, String... placeholders) {
        String raw = cfg().getString(path, def);
        if (raw == null) {
            raw = def;
        }
        String prefixRaw = cfg().getString("messages.prefix", "&3Enhanced&bSwords &8| &7");
        raw = raw.replace("%prefix%", prefixRaw != null ? prefixRaw : "");
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            raw = raw.replace(placeholders[i], placeholders[i + 1]);
        }
        return Color.color(raw);
    }

    public static String getRawString(String path, String def) {
        String val = cfg().getString(path, def);
        return Color.color(val != null ? val : def);
    }

    public static String getPlainString(String path, String def) {
        String val = cfg().getString(path, def);
        return val != null ? val : def;
    }

    public static List<String> formatList(String path, List<String> fallback, String... placeholders) {
        List<String> lines = cfg().getStringList(path);
        if (lines == null || lines.isEmpty()) {
            lines = fallback;
        }
        if (lines == null) {
            return Collections.emptyList();
        }
        String prefixRaw = cfg().getString("messages.prefix", "&3Enhanced&bSwords &8| &7");
        List<String> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            String formatted = line.replace("%prefix%", prefixRaw != null ? prefixRaw : "");
            for (int i = 0; i + 1 < placeholders.length; i += 2) {
                formatted = formatted.replace(placeholders[i], placeholders[i + 1]);
            }
            result.add(Color.color(formatted));
        }
        return result;
    }

    public static void send(CommandSender sender, String path, String def, String... placeholders) {
        String msg = format(path, def, placeholders);
        if (!msg.isEmpty()) {
            sender.sendMessage(msg);
        }
    }

    public static void sendList(CommandSender sender, String path, List<String> fallback, String... placeholders) {
        for (String line : formatList(path, fallback, placeholders)) {
            sender.sendMessage(line);
        }
    }

    public static int getFixCost() {
        FileConfiguration c = cfg();
        if (c.isInt("settings.fix-cost")) {
            return c.getInt("settings.fix-cost");
        }
        return c.getInt("fix", 3000);
    }

    public static int getEffectPrice(String effectKey, int level) {
        FileConfiguration c = cfg();
        String nested = "prices.effects." + effectKey + "." + level;
        if (c.isInt(nested)) {
            return c.getInt(nested);
        }
        return c.getInt(effectKey + "." + level);
    }

    public static int getEnchantPrice(String enchantKey, int level) {
        FileConfiguration c = cfg();
        String nested = "prices.enchants." + enchantKey + "." + level;
        if (c.isInt(nested)) {
            return c.getInt(nested);
        }
        return c.getInt(enchantKey + "." + level);
    }
}
