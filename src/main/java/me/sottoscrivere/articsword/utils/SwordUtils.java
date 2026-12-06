package me.sottoscrivere.articsword.utils;

import me.sottoscrivere.articsword.ArticSword;
import me.sottoscrivere.articsword.EloPlayer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentWrapper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SwordUtils {

    private static final int SWORD_EFFECT_DURATION = 1310700;
    private static final int SWORD_EFFECT_THRESHOLD = 65530;

    private static final Map<UUID, EloPlayer> ELO_PLAYERS = new ConcurrentHashMap<>();

    private SwordUtils() {
    }

    public static List<EloPlayer> getEloPlayerList() {
        return new ArrayList<>(ELO_PLAYERS.values());
    }

    public static EloPlayer getEloPlayer(Player p) {
        return ELO_PLAYERS.computeIfAbsent(p.getUniqueId(), uuid -> new EloPlayer(p));
    }

    public static EloPlayer getEloPlayerIfPresent(UUID uuid) {
        return ELO_PLAYERS.get(uuid);
    }

    public static void reloadCachedPlayers() {
        for (EloPlayer eloPlayer : ELO_PLAYERS.values()) {
            eloPlayer.loadFromData();
        }
    }

    // --- Effect & Stat Accessors (backed by in-memory cache + data.yml) ---

    public static int getEffectLevel(Player player, SwordEffect effect) {
        if (!isCollectedInData(player)) {
            return 0;
        }
        return getEloPlayer(player).getEffectLevel(effect);
    }

    public static void setEffectLevel(Player player, SwordEffect effect, int level) {
        if (!isCollectedInData(player)) {
            collectInData(player);
        }
        int sanitized = Math.max(0, level);
        getEloPlayer(player).setEffectLevel(effect, sanitized);
        ArticSword.getData().set(player.getUniqueId().toString() + "." + effect.getConfigKey(), sanitized);
        ArticSword.saveData();
    }

    public static int getRegenerationLevel(Player player) {
        return getEffectLevel(player, SwordEffect.REGENERATION);
    }

    public static int getSpeedLevel(Player player) {
        return getEffectLevel(player, SwordEffect.SPEED);
    }

    public static int getStrengthLevel(Player player) {
        return getEffectLevel(player, SwordEffect.STRENGTH);
    }

    public static int getResistanceLevel(Player player) {
        return getEffectLevel(player, SwordEffect.RESISTANCE);
    }

    public static int getFireResistanceLevel(Player player) {
        return getEffectLevel(player, SwordEffect.FIRE_RESISTANCE);
    }

    public static int getWaterBreathingLevel(Player player) {
        return getEffectLevel(player, SwordEffect.WATER_BREATHING);
    }

    public static int getHasteLevel(Player player) {
        return getEffectLevel(player, SwordEffect.HASTE);
    }

    public static int getElo(Player p) {
        if (!isCollectedInData(p)) {
            return 0;
        }
        return getEloPlayer(p).getElo();
    }

    public static void setElo(Player p, int elo) {
        if (!isCollectedInData(p)) {
            collectInData(p);
        }
        getEloPlayer(p).setElo(elo);
        ArticSword.getData().set(p.getUniqueId().toString() + ".elo", elo);
        ArticSword.saveData();
    }

    public static void addElo(Player p, int delta) {
        setElo(p, getElo(p) + delta);
    }

    public static int getKills(Player p) {
        if (!isCollectedInData(p)) {
            return 0;
        }
        return getEloPlayer(p).getKills();
    }

    public static void incrementKills(Player p) {
        if (!isCollectedInData(p)) {
            collectInData(p);
        }
        EloPlayer ep = getEloPlayer(p);
        int updated = ep.getKills() + 1;
        ep.setKills(updated);
        ArticSword.getData().set(p.getUniqueId().toString() + ".kills", updated);
        ArticSword.saveData();
    }

    // --- Effect Syncing ---

    public static void syncSwordEffects(Player player, ItemStack heldItem) {
        if (isSword(player, heldItem)) {
            int maxUses = heldItem.getType().getMaxDurability();
            int remaining = maxUses - heldItem.getDurability();
            if (remaining > 1) {
                EloPlayer eloPlayer = getEloPlayer(player);
                Collection<PotionEffect> activeEffects = player.getActivePotionEffects();
                for (SwordEffect effect : SwordEffect.values()) {
                    int level = eloPlayer.getEffectLevel(effect);
                    PotionEffect active = findActiveEffect(activeEffects, effect.getPotionType());
                    if (level <= 0) {
                        if (active != null && active.getDuration() > SWORD_EFFECT_THRESHOLD) {
                            player.removePotionEffect(effect.getPotionType());
                        }
                        continue;
                    }
                    int targetAmp = level - 1;
                    if (active == null) {
                        player.addPotionEffect(new PotionEffect(effect.getPotionType(), SWORD_EFFECT_DURATION, targetAmp));
                    } else if ((active.getDuration() > SWORD_EFFECT_THRESHOLD && active.getAmplifier() != targetAmp)
                            || active.getAmplifier() < targetAmp) {
                        player.removePotionEffect(effect.getPotionType());
                        player.addPotionEffect(new PotionEffect(effect.getPotionType(), SWORD_EFFECT_DURATION, targetAmp));
                    }
                }
                return;
            }
        }

        for (PotionEffect active : player.getActivePotionEffects()) {
            if (active.getDuration() > SWORD_EFFECT_THRESHOLD) {
                player.removePotionEffect(active.getType());
            }
        }
    }

    private static PotionEffect findActiveEffect(Collection<PotionEffect> effects, PotionEffectType type) {
        for (PotionEffect effect : effects) {
            if (effect.getType().equals(type)) {
                return effect;
            }
        }
        return null;
    }

    // --- Sword Item Management ---

    public static String getSwordDisplayName(Player p) {
        return Messages.format("sword.name", "&f%player%'s &3Enhanced&bSword", "%player%", p.getName());
    }

    private static List<String> buildSwordLore(Player p) {
        EloPlayer ep = getEloPlayer(p);
        List<String> lore = new ArrayList<>();
        lore.addAll(Messages.formatList("sword.lore-header", Arrays.asList(
                "&8&m-------------------------",
                "&6* &9Effects Info"
        )));
        for (SwordEffect effect : SwordEffect.values()) {
            lore.add(Messages.format("sword.lore-effect-line",
                    " &6* &7%effect% &8| &f%level%",
                    "%effect%", effect.getLoreLabel(),
                    "%level%", String.valueOf(ep.getEffectLevel(effect))));
        }
        lore.addAll(Messages.formatList("sword.lore-footer", Arrays.asList(
                "&8&m-------------------------",
                "&6* &7Use &b/enhancedswords&7",
                "&7to upgrade your sword!"
        )));
        return lore;
    }

    public static void addAndTranslate(List<String> list, String... lines) {
        for (String line : lines) {
            list.add(ChatColor.translateAlternateColorCodes('&', line));
        }
    }

    public static void giveSword(Player p) {
        if (!isCollectedInData(p)) {
            collectInData(p);
        }
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = sword.getItemMeta();
        meta.setLore(buildSwordLore(p));
        meta.addEnchant(EnchantmentWrapper.DAMAGE_ALL, 1, true);
        meta.setDisplayName(getSwordDisplayName(p));
        sword.setItemMeta(meta);
        p.getInventory().addItem(sword);
    }

    public static boolean isSword(Player p, ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = itemStack.getItemMeta();
        return meta.hasDisplayName()
                && meta.hasLore()
                && meta.getDisplayName().equals(getSwordDisplayName(p));
    }

    public static boolean hasCustomSword(Player p) {
        for (ItemStack itemStack : p.getInventory().getContents()) {
            if (isSword(p, itemStack)) {
                return true;
            }
        }
        return false;
    }

    public static void updateSword(Player p) {
        String displayName = getSwordDisplayName(p);
        List<String> lore = buildSwordLore(p);
        boolean updated = false;
        for (ItemStack itemStack : p.getInventory().getContents()) {
            if (isSword(p, itemStack)) {
                ItemMeta meta = itemStack.getItemMeta();
                meta.setLore(lore);
                meta.setDisplayName(displayName);
                itemStack.setItemMeta(meta);
                updated = true;
            }
        }
        if (updated) {
            p.updateInventory();
        }
    }

    public static int getSwordSlot(Inventory inv, Player p) {
        int count = 0;
        if (hasCustomSword(p)) {
            for (ItemStack itemStack : inv.getContents()) {
                count++;
                if (isSword(p, itemStack)) {
                    return count;
                }
            }
        }
        return count;
    }

    public static boolean isCollectedInData(Player p) {
        YamlConfiguration data = ArticSword.getData();
        return data != null && data.isConfigurationSection(p.getUniqueId().toString());
    }

    public static void collectInData(Player p) {
        YamlConfiguration yml = ArticSword.getData();
        String base = p.getUniqueId().toString();
        yml.set(base + ".kills", 0);
        yml.set(base + ".elo", 0);
        for (SwordEffect effect : SwordEffect.values()) {
            yml.set(base + "." + effect.getConfigKey(), 0);
        }
        ArticSword.saveData();
        getEloPlayer(p).loadFromData();
    }

    // --- GUI Builders ---

    public static ItemStack createGlassPane(short color, String translatedName) {
        ItemStack pane = new ItemStack(Material.STAINED_GLASS_PANE, 1, color);
        ItemMeta meta = pane.getItemMeta();
        meta.setDisplayName(translatedName);
        pane.setItemMeta(meta);
        return pane;
    }

    private static Inventory createFramedInventory(String title, String backButtonText) {
        Inventory inv = Bukkit.createInventory(null, 45, title);
        ItemStack border = createGlassPane((short) 7, Messages.getRawString("gui.filler-name", "&3Enhanced &8| &bSwords"));
        ItemStack back = createGlassPane((short) 14, backButtonText);

        for (int i = 0; i < 9; i++) {
            inv.setItem(i, border);
        }
        for (int i = 36; i < 45; i++) {
            inv.setItem(i, i == 40 ? back : border);
        }
        return inv;
    }

    private static ItemStack buildItem(Material material, String displayName, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(displayName);
        if (lore != null) {
            meta.setLore(lore);
        }
        item.setItemMeta(meta);
        return item;
    }

    public static void openInventory(Player p) {
        if (!isSword(p, p.getItemInHand())) {
            return;
        }
        Inventory inv = createFramedInventory(
                Messages.getPlainString("gui.titles.main", "Enhanced Swords"),
                Messages.getRawString("gui.close-button", "&bClose &8| &fGUI"));
        EloPlayer ep = getEloPlayer(p);

        inv.setItem(13, buildItem(Material.NETHER_STAR,
                Messages.getRawString("gui.main-menu.elo-name", "&3Swo&brd &8| &fELO"),
                Messages.formatList("gui.main-menu.elo-lore", Arrays.asList(
                        "&7Your ELO is &e%elo%",
                        "&8&m------------------------------",
                        "&7Kill players to earn ELO",
                        "&7that you can spend in the",
                        "&7ELO Shop to buy crate keys.",
                        "&8&m------------------------------"
                ), "%elo%", String.valueOf(ep.getElo()))));

        inv.setItem(19, buildItem(Material.BREWING_STAND_ITEM,
                Messages.getRawString("gui.main-menu.effects-name", "&3Swo&brd &8| &fEffects"),
                Messages.formatList("gui.main-menu.effects-lore", Arrays.asList(
                        "&8&m-------------------------",
                        "&7Buy passive effects for your",
                        "&7sword. They activate while",
                        "&7you are holding it.",
                        "&8&m-------------------------"
                ))));

        ItemStack enchantItem = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta enchantMeta = (EnchantmentStorageMeta) enchantItem.getItemMeta();
        enchantMeta.setDisplayName(Messages.getRawString("gui.main-menu.enchant-name", "&3Swo&brd &8| &fEnchant"));
        enchantMeta.setLore(Messages.formatList("gui.main-menu.enchant-lore", Arrays.asList(
                "&8&m--------------------------",
                "&7Buy enchantments for your",
                "&7sword. They are lost on",
                "&7death and must be re-bought.",
                "&8&m--------------------------"
        )));
        enchantItem.setItemMeta(enchantMeta);
        inv.setItem(21, enchantItem);

        inv.setItem(23, buildItem(Material.CHEST,
                Messages.getRawString("gui.main-menu.crates-name", "&3Swo&brd &8| &fCrates"),
                Messages.formatList("gui.main-menu.crates-lore", Arrays.asList(
                        "&8&m-----------------------------",
                        "&7Open the Sword Crate for a",
                        "&7chance to win a coupon for",
                        "&7a maxed-out sword effect.",
                        "&8&m-----------------------------"
                ))));

        ItemStack held = p.getItemInHand();
        int durability = held.getType().getMaxDurability() - held.getDurability();
        List<String> infoLore = new ArrayList<>();
        infoLore.addAll(Messages.formatList("gui.main-menu.info-lore-header", Arrays.asList(
                "&8&m---------------------",
                "&6* &9Sword Info",
                " &6* &7ELO &8| &f%elo%",
                " &6* &7Kills &8| &f%kills%",
                " &6* &7Uses &8| &f%durability%",
                "&6* &9Effects Info"
        ), "%elo%", String.valueOf(ep.getElo()),
                "%kills%", String.valueOf(ep.getKills()),
                "%durability%", String.valueOf(durability)));

        for (SwordEffect effect : SwordEffect.values()) {
            infoLore.add(Messages.format("sword.lore-effect-line",
                    " &6* &7%effect% &8| &f%level%",
                    "%effect%", effect.getLoreLabel(),
                    "%level%", String.valueOf(ep.getEffectLevel(effect))));
        }
        infoLore.addAll(Messages.formatList("gui.main-menu.info-lore-footer",
                Arrays.asList("&8&m---------------------")));

        ItemStack infoItem = buildItem(Material.DIAMOND_SWORD,
                Messages.getRawString("gui.main-menu.info-name", "&3Swo&brd &8| &fInfo"),
                infoLore);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.addEnchant(Enchantment.DAMAGE_ALL, 1, true);
        infoMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        infoItem.setItemMeta(infoMeta);
        inv.setItem(25, infoItem);

        inv.setItem(31, buildItem(Material.ANVIL,
                Messages.getRawString("gui.main-menu.repair-name", "&3Swo&brd &8| &fRepair"),
                Messages.formatList("gui.main-menu.repair-lore", Arrays.asList(
                        "&8&m----------------------------",
                        "&7If your sword drops to 1 use,",
                        "&7you must purchase a repair",
                        "&7to keep using effects and",
                        "&7hitting players.",
                        "&8&m----------------------------"
                ))));

        p.openInventory(inv);
    }

    public static void openEffectGui(Player p) {
        Inventory inv = createFramedInventory(
                Messages.getPlainString("gui.titles.effects", "Effects"),
                Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"));
        for (SwordEffect effect : SwordEffect.values()) {
            inv.setItem(effect.getGuiSlot(), effect.createShopIcon());
        }
        p.openInventory(inv);
    }

    public static void openMainEnchantGui(Player p) {
        Inventory inv = createFramedInventory(
                Messages.getPlainString("gui.titles.enchant", "Enchant"),
                Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"));
        inv.setItem(21, buildItem(Material.ENCHANTED_BOOK,
                Messages.getRawString("gui.enchant-menu.basic-button", "&3Swo&brd&fEnchant &8| &7Basic"), null));
        inv.setItem(23, buildItem(Material.ENCHANTED_BOOK,
                Messages.getRawString("gui.enchant-menu.vip-button", "&3Swo&brd&fEnchant &8| &f&lVIP"), null));
        p.openInventory(inv);
    }

    public static void openBasicEnchant(Player p) {
        Inventory inv = createFramedInventory(
                Messages.getPlainString("gui.titles.basic-enchants", "Basic Enchants"),
                Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"));
        ItemStack held = p.getItemInHand();

        inv.setItem(20, createBasicEnchantBook(held, Enchantment.DAMAGE_ALL, "sharpness", "&3Sharp&bness &8| &fEnchant", 5));
        inv.setItem(21, createBasicEnchantBook(held, Enchantment.FIRE_ASPECT, "fire_aspect", "&3FireA&bspect &8| &fEnchant", 2));
        inv.setItem(22, createBasicEnchantBook(held, Enchantment.LOOT_BONUS_MOBS, "looting", "&3Loot&bing &8| &fEnchant", 3));
        inv.setItem(23, createBasicEnchantBook(held, Enchantment.DAMAGE_UNDEAD, "smite", "&3Smi&bte &8| &fEnchant", 5));
        inv.setItem(24, createBasicEnchantBook(held, Enchantment.DAMAGE_ARTHROPODS, "bane_of_arthropods", "&3BaneOfAr&bthropods &8| &fEnchant", 5));

        p.openInventory(inv);
    }

    private static ItemStack createBasicEnchantBook(ItemStack held, Enchantment enchant, String configKey,
                                                    String defaultRawName, int maxLevel) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
        meta.setDisplayName(Messages.getRawString("gui.enchant-menu.names." + configKey, defaultRawName));

        int current = held != null ? held.getEnchantmentLevel(enchant) : 0;
        List<String> lore;
        if (current < maxLevel) {
            int nextLevel = current + 1;
            int price = Messages.getEnchantPrice(configKey, nextLevel);
            meta.addEnchant(enchant, nextLevel, true);
            lore = Messages.formatList("gui.enchant-menu.basic-lore", Arrays.asList(
                    "&8&m-------------------------------",
                    "&6* &bPrice &8| &f$%price%",
                    " &6* &7&oAvailable for all players",
                    "&8&m-------------------------------"
            ), "%price%", String.valueOf(price));
        } else {
            lore = Arrays.asList(Messages.getRawString("gui.enchant-menu.max-lore", "&bMAX"));
        }
        meta.setLore(lore);
        book.setItemMeta(meta);
        return book;
    }

    public static void openVipEnchant(Player p) {
        Inventory inv = createFramedInventory(
                Messages.getPlainString("gui.titles.vip-enchants", "VIP Enchants"),
                Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"));
        ItemStack held = p.getItemInHand();

        List<String> tierLines = Arrays.asList(
                Messages.getPlainString("gui.enchant-menu.vip-tiers.infamous", "&6* &7&oOnly for &f&lVIP &2&oInf&a&oamo&f&ous"),
                Messages.getPlainString("gui.enchant-menu.vip-tiers.phoenix", "&6* &7&oOnly for &f&lVIP &4&oPho&c&oen&f&oix"),
                Messages.getPlainString("gui.enchant-menu.vip-tiers.exotic", "&6* &7&oOnly for &f&lVIP &6&oEx&e&oot&f&oic"),
                Messages.getPlainString("gui.enchant-menu.vip-tiers.artic", "&6* &7&oOnly for &f&lVIP &3&oEnhanced&b&oSwords")
        );

        inv.setItem(21, createVipEnchantBook(held, Enchantment.DAMAGE_ALL, "sharpness",
                "&3Sharp&bness &8| &fEnchant", 5, 6, 10, tierLines));
        inv.setItem(23, createVipEnchantBook(held, Enchantment.LOOT_BONUS_MOBS, "looting",
                "&3Loot&bing &8| &fEnchant", 3, 4, 8, tierLines));

        p.openInventory(inv);
    }

    private static ItemStack createVipEnchantBook(ItemStack held, Enchantment enchant, String configKey,
                                                  String defaultRawName, int baseCap, int firstVipLevel, int maxVipLevel,
                                                  List<String> tierDescriptions) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
        meta.setDisplayName(Messages.getRawString("gui.enchant-menu.names." + configKey, defaultRawName));

        int current = held != null ? held.getEnchantmentLevel(enchant) : 0;
        List<String> lore;
        if (current <= baseCap) {
            int price = Messages.getEnchantPrice(configKey, firstVipLevel);
            meta.addEnchant(enchant, firstVipLevel, true);
            lore = Messages.formatList("gui.enchant-menu.vip-first-lore", Arrays.asList(
                    "&8&m-------------------------------",
                    "&6* &bPrice &8| &f$%price%",
                    "&6* &7&oOnly for &f&lVIP &8&oExodus",
                    "&6* &7&oand &5&oPor&d&opouse",
                    "&8&m-------------------------------"
            ), "%price%", String.valueOf(price));
        } else if (current < maxVipLevel) {
            int nextLevel = current + 1;
            int price = Messages.getEnchantPrice(configKey, nextLevel);
            meta.addEnchant(enchant, nextLevel, true);
            int tierIndex = nextLevel - firstVipLevel - 1;
            String tierLine = (tierIndex >= 0 && tierIndex < tierDescriptions.size())
                    ? tierDescriptions.get(tierIndex)
                    : "";
            lore = Messages.formatList("gui.enchant-menu.vip-tier-lore", Arrays.asList(
                    "&8&m-------------------------------",
                    "&6* &bPrice &8| &f$%price%",
                    "%tier%",
                    "&8&m-------------------------------"
            ), "%price%", String.valueOf(price), "%tier%", tierLine);
        } else {
            lore = Arrays.asList(Messages.getRawString("gui.enchant-menu.max-lore", "&bMAX"));
        }
        meta.setLore(lore);
        book.setItemMeta(meta);
        return book;
    }

    public static void openCrates(Player p) {
        Inventory inv = createFramedInventory(
                Messages.getPlainString("gui.titles.elo-shop", "ELO Shop"),
                Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"));
        int keyCost = ArticSword.getInstance().getConfig().getInt("settings.elo.key-cost", 750);
        List<String> lore = Messages.formatList("gui.elo-shop.key-lore",
                Arrays.asList("&7Required ELO: &e%cost%"),
                "%cost%", String.valueOf(keyCost));

        inv.setItem(21, buildItem(Material.TRIPWIRE_HOOK,
                Messages.getRawString("gui.elo-shop.artic-key-name", "&3Enhanced &8| &fKey"), lore));
        inv.setItem(23, buildItem(Material.TRIPWIRE_HOOK,
                Messages.getRawString("gui.elo-shop.spawners-key-name", "&7Spawners &8| &fKey"), lore));
        p.openInventory(inv);
    }

    // --- Price Helpers ---

    public static int getRegenerationPrice(int amplifier) {
        return SwordEffect.REGENERATION.getPrice(amplifier);
    }

    public static int getResistancePrice(int amplifier) {
        return SwordEffect.RESISTANCE.getPrice(amplifier);
    }

    public static int getSpeedPrice(int amplifier) {
        return SwordEffect.SPEED.getPrice(amplifier);
    }

    public static int getWaterBreathingPrice(int amplifier) {
        return SwordEffect.WATER_BREATHING.getPrice(amplifier);
    }

    public static int getHastePrice(int amplifier) {
        return SwordEffect.HASTE.getPrice(amplifier);
    }

    public static int getStrengthPrice(int amplifier) {
        return SwordEffect.STRENGTH.getPrice(amplifier);
    }

    public static int getFireResistancePrice(int amplifier) {
        return SwordEffect.FIRE_RESISTANCE.getPrice(amplifier);
    }

    public static int getRegenerationPriceByPlayer(Player p) {
        return SwordEffect.REGENERATION.getPrice(getRegenerationLevel(p) + 1);
    }

    public static int getResistancePriceByPlayer(Player p) {
        return SwordEffect.RESISTANCE.getPrice(getResistanceLevel(p) + 1);
    }

    public static int getSpeedPriceByPlayer(Player p) {
        return SwordEffect.SPEED.getPrice(getSpeedLevel(p) + 1);
    }

    public static int getWaterBreathingPriceByPlayer(Player p) {
        return SwordEffect.WATER_BREATHING.getPrice(getWaterBreathingLevel(p) + 1);
    }

    public static int getHastePriceByPlayer(Player p) {
        return SwordEffect.HASTE.getPrice(getHasteLevel(p) + 1);
    }

    public static int getStrengthPriceByPlayer(Player p) {
        return SwordEffect.STRENGTH.getPrice(getStrengthLevel(p) + 1);
    }

    public static int getFireResistancePriceByPlayer(Player p) {
        return SwordEffect.FIRE_RESISTANCE.getPrice(getFireResistanceLevel(p) + 1);
    }

    public static int getSharpnessPrice(int level) {
        return Messages.getEnchantPrice("sharpness", level);
    }

    public static int getSharpnessPriceByPlayer(Player p) {
        return getSharpnessPrice(p.getItemInHand().getEnchantmentLevel(Enchantment.DAMAGE_ALL) + 1);
    }

    public static int getLootingPrice(int level) {
        return Messages.getEnchantPrice("looting", level);
    }

    public static int getLootingPriceByPlayer(Player p) {
        return getLootingPrice(p.getItemInHand().getEnchantmentLevel(Enchantment.LOOT_BONUS_MOBS) + 1);
    }

    public static int getSmitePrice(int level) {
        return Messages.getEnchantPrice("smite", level);
    }

    public static int getSmitePriceByPlayer(Player p) {
        return getSmitePrice(p.getItemInHand().getEnchantmentLevel(Enchantment.DAMAGE_UNDEAD) + 1);
    }

    public static int getBaneOfArthropodsPrice(int level) {
        return Messages.getEnchantPrice("bane_of_arthropods", level);
    }

    public static int getBaneOfArthropodsByPlayer(Player p) {
        return getBaneOfArthropodsPrice(p.getItemInHand().getEnchantmentLevel(Enchantment.DAMAGE_ARTHROPODS) + 1);
    }

    public static int getFireAspectPrice(int level) {
        return Messages.getEnchantPrice("fire_aspect", level);
    }

    public static int getFireAspectPriceByPlayer(Player p) {
        return getFireAspectPrice(p.getItemInHand().getEnchantmentLevel(Enchantment.FIRE_ASPECT) + 1);
    }
}
