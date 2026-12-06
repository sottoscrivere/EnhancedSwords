package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.ArticSword;
import me.sottoscrivere.articsword.customevents.ShopEvent;
import me.sottoscrivere.articsword.custominventories.ConfirmInventory;
import me.sottoscrivere.articsword.utils.Messages;
import me.sottoscrivere.articsword.utils.SwordEffect;
import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.List;

public class inventoryListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent e) {
        Inventory clicked = e.getClickedInventory();
        if (clicked == null || !(e.getWhoClicked() instanceof Player)) {
            return;
        }

        Player p = (Player) e.getWhoClicked();
        ItemStack itemStack = e.getCurrentItem();
        String guiName = clicked.getName();

        if (guiName.equals(Messages.getPlainString("gui.titles.main", "Enhanced Swords"))) {
            e.setCancelled(true);
            p.updateInventory();
            if (hasDisplayName(itemStack)) {
                handleMainMenuClick(p, itemStack);
            }
        } else if (guiName.equals(Messages.getPlainString("gui.titles.effects", "Effects"))) {
            e.setCancelled(true);
            if (hasDisplayName(itemStack)) {
                handleEffectsMenuClick(p, itemStack);
            }
        } else if (guiName.equals(Messages.getPlainString("gui.titles.confirm", "Confirm"))) {
            e.setCancelled(true);
            if (hasDisplayName(itemStack)) {
                handleConfirmMenuClick(p, clicked, itemStack);
            }
        } else if (guiName.equals(Messages.getPlainString("gui.titles.enchant", "Enchant"))) {
            e.setCancelled(true);
            if (hasDisplayName(itemStack)) {
                handleEnchantMenuClick(p, itemStack);
            }
        } else if (guiName.equals(Messages.getPlainString("gui.titles.basic-enchants", "Basic Enchants"))) {
            e.setCancelled(true);
            if (hasDisplayName(itemStack)) {
                handleBasicEnchantClick(p, itemStack);
            }
        } else if (guiName.equals(Messages.getPlainString("gui.titles.vip-enchants", "VIP Enchants"))) {
            e.setCancelled(true);
            if (hasDisplayName(itemStack)) {
                handleVipEnchantClick(p, itemStack);
            }
        } else if (guiName.equals(Messages.getPlainString("gui.titles.elo-shop", "ELO Shop"))) {
            e.setCancelled(true);
            if (hasDisplayName(itemStack)) {
                handleEloShopClick(p, itemStack);
            }
        }
    }

    private void handleMainMenuClick(Player p, ItemStack itemStack) {
        String name = itemStack.getItemMeta().getDisplayName();
        if (name.equals(Messages.getRawString("gui.main-menu.effects-name", "&3Swo&brd &8| &fEffects"))) {
            SwordUtils.openEffectGui(p);
        } else if (name.equals(Messages.getRawString("gui.main-menu.enchant-name", "&3Swo&brd &8| &fEnchant"))) {
            SwordUtils.openMainEnchantGui(p);
        } else if (name.equals(Messages.getRawString("gui.close-button", "&bClose &8| &fGUI"))) {
            p.closeInventory();
        } else if (itemStack.getType() == Material.ANVIL) {
            ItemStack confirmItem = new ItemStack(Material.BEACON);
            ItemMeta meta = confirmItem.getItemMeta();
            meta.setDisplayName(Messages.getRawString("gui.main-menu.repair-name", "&3Swo&brd &8| &fRepair"));
            List<String> lore = Messages.formatList("gui.confirm.repair-lore", Arrays.asList(
                    "&8&m-------------------------------",
                    "&6* &bPrice &8| &f$%price%",
                    "&8&m-------------------------------"
            ), "%price%", String.valueOf(Messages.getFixCost()));
            meta.setLore(lore);
            confirmItem.setItemMeta(meta);
            p.openInventory(new ConfirmInventory(confirmItem).getInventory());
        } else if (itemStack.getType() == Material.CHEST) {
            p.closeInventory();
            p.performCommand(Messages.getPlainString("settings.elo.crates-command", "crates"));
        } else if (itemStack.getType() == Material.NETHER_STAR) {
            SwordUtils.openCrates(p);
        }
    }

    private void handleEffectsMenuClick(Player p, ItemStack itemStack) {
        String name = itemStack.getItemMeta().getDisplayName();
        if (name.equals(Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"))) {
            SwordUtils.openInventory(p);
            return;
        }
        SwordEffect effect = SwordEffect.fromDisplayName(name);
        if (effect == null || !itemStack.getItemMeta().hasLore()) {
            return;
        }

        int currentLevel = SwordUtils.getEffectLevel(p, effect);
        if (currentLevel >= effect.getMaxLevel()) {
            Messages.send(p, "messages.max-effect-level", "%prefix%You have reached the maximum level for this effect.");
            return;
        }

        int nextLevel = currentLevel + 1;
        ItemStack confirmItem = new ItemStack(Material.BEACON);
        ItemMeta meta = confirmItem.getItemMeta();
        meta.setDisplayName(effect.getDisplayName());
        List<String> lore = Messages.formatList("gui.confirm.effect-lore", Arrays.asList(
                "&8&m------------------------",
                "&6* &bPrice &8| &f$%price%",
                "&6* &bLevel &8| &f%level%",
                "&8&m------------------------"
        ), "%price%", String.valueOf(effect.getPrice(nextLevel)),
                "%level%", String.valueOf(nextLevel));
        meta.setLore(lore);
        confirmItem.setItemMeta(meta);
        p.openInventory(new ConfirmInventory(confirmItem).getInventory());
    }

    private void handleConfirmMenuClick(Player p, Inventory clicked, ItemStack itemStack) {
        String name = itemStack.getItemMeta().getDisplayName();
        ItemStack targetItem = clicked.getItem(13);
        if (name.equals(Messages.getRawString("gui.confirm.accept", "&aConfirm"))) {
            p.closeInventory();
            Bukkit.getPluginManager().callEvent(new ShopEvent(p, targetItem));
        } else if (name.equals(Messages.getRawString("gui.confirm.cancel", "&cCancel")) && hasDisplayName(targetItem)) {
            String targetName = targetItem.getItemMeta().getDisplayName();
            if (SwordEffect.fromDisplayName(targetName) != null) {
                SwordUtils.openEffectGui(p);
            } else if (targetName.equals(Messages.getRawString("gui.main-menu.repair-name", "&3Swo&brd &8| &fRepair"))) {
                SwordUtils.openInventory(p);
            } else {
                p.closeInventory();
            }
        }
    }

    private void handleEnchantMenuClick(Player p, ItemStack itemStack) {
        String name = itemStack.getItemMeta().getDisplayName();
        if (name.equals(Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"))) {
            SwordUtils.openInventory(p);
        } else if (name.equals(Messages.getRawString("gui.enchant-menu.basic-button", "&3Swo&brd&fEnchant &8| &7Basic"))) {
            SwordUtils.openBasicEnchant(p);
        } else if (name.equals(Messages.getRawString("gui.enchant-menu.vip-button", "&3Swo&brd&fEnchant &8| &f&lVIP"))) {
            SwordUtils.openVipEnchant(p);
        }
    }

    private void handleBasicEnchantClick(Player p, ItemStack itemStack) {
        String name = itemStack.getItemMeta().getDisplayName();
        if (name.equals(Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"))) {
            SwordUtils.openMainEnchantGui(p);
            return;
        }
        if (name.equals(Messages.getRawString("gui.enchant-menu.names.sharpness", "&3Sharp&bness &8| &fEnchant"))) {
            buyBasicEnchant(p, Enchantment.DAMAGE_ALL, "sharpness", 5);
        } else if (name.equals(Messages.getRawString("gui.enchant-menu.names.bane_of_arthropods", "&3BaneOfAr&bthropods &8| &fEnchant"))) {
            buyBasicEnchant(p, Enchantment.DAMAGE_ARTHROPODS, "bane_of_arthropods", 5);
        } else if (name.equals(Messages.getRawString("gui.enchant-menu.names.fire_aspect", "&3FireA&bspect &8| &fEnchant"))) {
            buyBasicEnchant(p, Enchantment.FIRE_ASPECT, "fire_aspect", 2);
        } else if (name.equals(Messages.getRawString("gui.enchant-menu.names.looting", "&3Loot&bing &8| &fEnchant"))) {
            buyBasicEnchant(p, Enchantment.LOOT_BONUS_MOBS, "looting", 3);
        } else if (name.equals(Messages.getRawString("gui.enchant-menu.names.smite", "&3Smi&bte &8| &fEnchant"))) {
            buyBasicEnchant(p, Enchantment.DAMAGE_UNDEAD, "smite", 5);
        }
    }

    private void buyBasicEnchant(Player p, Enchantment enchant, String configKey, int maxLevel) {
        ItemStack held = p.getItemInHand();
        if (!SwordUtils.isSword(p, held)) {
            p.closeInventory();
            return;
        }
        int current = held.getEnchantmentLevel(enchant);
        if (current >= maxLevel) {
            Messages.send(p, "messages.max-enchant-level", "%prefix%You have reached the maximum level for this enchantment.");
            return;
        }
        int nextLevel = current + 1;
        int price = Messages.getEnchantPrice(configKey, nextLevel);
        if (ArticSword.getEconomy().getBalance(p) < price) {
            Messages.send(p, "messages.not-enough-money", "%prefix%You don't have enough money!");
            return;
        }
        ArticSword.getEconomy().withdrawPlayer(p, price);
        ItemMeta meta = held.getItemMeta();
        meta.addEnchant(enchant, nextLevel, true);
        held.setItemMeta(meta);
        SwordUtils.updateSword(p);
        SwordUtils.openBasicEnchant(p);
    }

    private void handleVipEnchantClick(Player p, ItemStack itemStack) {
        String name = itemStack.getItemMeta().getDisplayName();
        if (name.equals(Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"))) {
            SwordUtils.openMainEnchantGui(p);
            return;
        }
        if (name.equals(Messages.getRawString("gui.enchant-menu.names.sharpness", "&3Sharp&bness &8| &fEnchant"))) {
            buyVipEnchant(p, Enchantment.DAMAGE_ALL, "sharpness", 5, 6, 10);
        } else if (name.equals(Messages.getRawString("gui.enchant-menu.names.looting", "&3Loot&bing &8| &fEnchant"))) {
            buyVipEnchant(p, Enchantment.LOOT_BONUS_MOBS, "looting", 3, 4, 8);
        }
    }

    private void buyVipEnchant(Player p, Enchantment enchant, String configKey,
                               int baseCap, int firstVipLevel, int maxVipLevel) {
        ItemStack held = p.getItemInHand();
        if (!SwordUtils.isSword(p, held)) {
            p.closeInventory();
            return;
        }
        int current = held.getEnchantmentLevel(enchant);
        if (current >= maxVipLevel) {
            Messages.send(p, "messages.max-enchant-level", "%prefix%You have reached the maximum level for this enchantment.");
            return;
        }

        int targetLevel = (current <= baseCap) ? firstVipLevel : (current + 1);
        String permSuffix = getVipPermissionSuffix(targetLevel, firstVipLevel);
        if (permSuffix != null && !p.hasPermission("enhancedswords." + permSuffix)) {
            Messages.send(p, "messages.no-permission", "%prefix%You do not have permission!");
            return;
        }

        int price = Messages.getEnchantPrice(configKey, targetLevel);
        if (ArticSword.getEconomy().getBalance(p) < price) {
            Messages.send(p, "messages.not-enough-money", "%prefix%You don't have enough money!");
            return;
        }

        ArticSword.getEconomy().withdrawPlayer(p, price);
        ItemMeta meta = held.getItemMeta();
        meta.addEnchant(enchant, targetLevel, true);
        held.setItemMeta(meta);
        SwordUtils.updateSword(p);
        SwordUtils.openVipEnchant(p);
    }

    private static String getVipPermissionSuffix(int targetLevel, int firstVipLevel) {
        int tier = targetLevel - firstVipLevel;
        switch (tier) {
            case 0:
                return "vipexodusporpouse";
            case 1:
                return "vipinfamous";
            case 2:
                return "vipphoenix";
            case 3:
            case 4:
                return "vipexotic";
            default:
                return null;
        }
    }

    private void handleEloShopClick(Player p, ItemStack itemStack) {
        String name = itemStack.getItemMeta().getDisplayName();
        if (name.equals(Messages.getRawString("gui.back-button", "&bReturn &8| &fBack"))) {
            SwordUtils.openInventory(p);
        } else if (name.equals(Messages.getRawString("gui.elo-shop.artic-key-name", "&3Enhanced &8| &fKey"))) {
            buyCrateKey(p, "artic");
        } else if (name.equals(Messages.getRawString("gui.elo-shop.spawners-key-name", "&7Spawners &8| &fKey"))) {
            buyCrateKey(p, "spawners");
        }
    }

    private void buyCrateKey(Player p, String keyId) {
        int cost = ArticSword.getInstance().getConfig().getInt("settings.elo.key-cost", 750);
        if (SwordUtils.getElo(p) < cost) {
            p.closeInventory();
            Messages.send(p, "messages.not-enough-elo", "%prefix%You don't have enough ELO!");
            return;
        }
        SwordUtils.addElo(p, -cost);
        String defaultCmd = "crazycrates give v " + keyId + " 1 %player%";
        String rawCmd = Messages.getPlainString("settings.elo.keys." + keyId + ".command", defaultCmd);
        String resolvedCmd = rawCmd.replace("%player%", p.getName());
        Bukkit.getServer().dispatchCommand(Bukkit.getServer().getConsoleSender(), resolvedCmd);
        p.closeInventory();
        Messages.send(p, "messages.key-purchased", "%prefix%You have successfully purchased the key!");
    }

    private static boolean hasDisplayName(ItemStack item) {
        return item != null && item.hasItemMeta() && item.getItemMeta().hasDisplayName();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryOpen(InventoryOpenEvent e) {
        if (e.getInventory().getName().equals(Messages.getPlainString("gui.titles.main", "Enhanced Swords"))) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (e.getPlayer() instanceof Player) {
                        Player player = (Player) e.getPlayer();
                        if (!SwordUtils.isSword(player, player.getItemInHand())) {
                            player.closeInventory();
                        }
                    }
                }
            }.runTaskLater(ArticSword.getInstance(), 5L);
        }
    }
}
