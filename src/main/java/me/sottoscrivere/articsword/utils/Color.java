package me.sottoscrivere.articsword.utils;

import org.bukkit.ChatColor;

public final class Color {

    private Color() {
    }

    public static String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}
