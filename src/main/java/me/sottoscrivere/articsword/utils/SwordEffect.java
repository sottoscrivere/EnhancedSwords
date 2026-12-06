package me.sottoscrivere.articsword.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Defines all purchasable sword potion effects, their GUI presentation,
 * max levels, and configuration keys.
 */
public enum SwordEffect {
    REGENERATION("regeneration", "Regeneration", "&dRegeneration &8| &fEffect",
            PotionEffectType.REGENERATION, PotionType.REGEN, 4, 19),
    SPEED("speed", "Speed", "&bSpeed &8| &fEffect",
            PotionEffectType.SPEED, PotionType.SPEED, 2, 20),
    STRENGTH("strength", "Strength", "&4Strength &8| &fEffect",
            PotionEffectType.INCREASE_DAMAGE, PotionType.STRENGTH, 2, 21),
    RESISTANCE("resistance", "Resistance", "&7Resistance &8| &fEffect",
            PotionEffectType.DAMAGE_RESISTANCE, PotionType.WATER, 2, 22),
    FIRE_RESISTANCE("fire_resistance", "Fire Resistance", "&6Fire Resistance &8| &fEffect",
            PotionEffectType.FIRE_RESISTANCE, PotionType.FIRE_RESISTANCE, 1, 23),
    WATER_BREATHING("water_breathing", "Water Breathing", "&9Water Breathing &8| &fEffect",
            PotionEffectType.WATER_BREATHING, PotionType.WATER_BREATHING, 1, 24),
    HASTE("haste", "Haste", "&eHaste &8| &fEffect",
            PotionEffectType.FAST_DIGGING, null, 2, 25);

    private static final String[] ROMAN_LEVELS = {"I", "II", "III", "IV"};
    private static final Map<String, SwordEffect> BY_KEY = new HashMap<>();

    static {
        for (SwordEffect effect : values()) {
            BY_KEY.put(effect.configKey, effect);
        }
    }

    private final String configKey;
    private final String defaultLoreLabel;
    private final String defaultDisplayName;
    private final PotionEffectType potionType;
    private final PotionType iconType;
    private final int maxLevel;
    private final int guiSlot;

    SwordEffect(String configKey, String defaultLoreLabel, String defaultDisplayName,
                PotionEffectType potionType, PotionType iconType, int maxLevel, int guiSlot) {
        this.configKey = configKey;
        this.defaultLoreLabel = defaultLoreLabel;
        this.defaultDisplayName = defaultDisplayName;
        this.potionType = potionType;
        this.iconType = iconType;
        this.maxLevel = maxLevel;
        this.guiSlot = guiSlot;
    }

    public String getConfigKey() {
        return configKey;
    }

    public String getLoreLabel() {
        return Messages.getPlainString("gui.effects-menu.labels." + configKey, defaultLoreLabel);
    }

    public String getDisplayName() {
        return Messages.getRawString("gui.effects-menu.names." + configKey, defaultDisplayName);
    }

    public PotionEffectType getPotionType() {
        return potionType;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public int getGuiSlot() {
        return guiSlot;
    }

    public int getPrice(int level) {
        return Messages.getEffectPrice(configKey, level);
    }

    /**
     * Builds the shop icon ItemStack for this effect, listing all level prices from config.
     */
    public ItemStack createShopIcon() {
        ItemStack item = iconType != null
                ? new Potion(iconType).toItemStack(1)
                : new ItemStack(Material.BEACON);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(getDisplayName());

        String border = Messages.getRawString("gui.effects-menu.border", "&8&m------------------------");
        List<String> lore = new ArrayList<>(maxLevel + 2);
        lore.add(border);
        for (int level = 1; level <= maxLevel; level++) {
            String roman = level <= ROMAN_LEVELS.length ? ROMAN_LEVELS[level - 1] : String.valueOf(level);
            lore.add(Messages.format("gui.effects-menu.level-line",
                    "&6* &fLevel &b%roman% &8| &f$%price%",
                    "%roman%", roman,
                    "%price%", String.valueOf(getPrice(level))));
        }
        lore.add(border);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public static SwordEffect fromKey(String key) {
        if (key == null) {
            return null;
        }
        return BY_KEY.get(key.toLowerCase(Locale.ROOT));
    }

    public static SwordEffect fromDisplayName(String displayName) {
        if (displayName == null) {
            return null;
        }
        for (SwordEffect effect : values()) {
            if (effect.getDisplayName().equals(displayName)) {
                return effect;
            }
        }
        return null;
    }
}
