package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.ArticSword;
import me.sottoscrivere.articsword.customevents.ShopEvent;
import me.sottoscrivere.articsword.utils.Messages;
import me.sottoscrivere.articsword.utils.SwordEffect;
import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

public class shopListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onShop(ShopEvent e) {
        ItemStack shopped = e.getShoppedItem();
        if (shopped == null || !shopped.hasItemMeta() || !shopped.getItemMeta().hasDisplayName()) {
            return;
        }

        Player p = e.getWhoShopped();
        String displayName = shopped.getItemMeta().getDisplayName();

        SwordEffect effect = SwordEffect.fromDisplayName(displayName);
        if (effect != null) {
            handleEffectPurchase(p, effect);
            return;
        }

        if (displayName.equals(Messages.getRawString("gui.main-menu.repair-name", "&3Swo&brd &8| &fRepair"))) {
            handleRepairPurchase(p);
        }
    }

    private void handleEffectPurchase(Player p, SwordEffect effect) {
        int currentLevel = SwordUtils.getEffectLevel(p, effect);
        if (currentLevel >= effect.getMaxLevel()) {
            Messages.send(p, "messages.max-effect-level", "%prefix%You have reached the maximum level for this effect.");
            return;
        }

        int price = effect.getPrice(currentLevel + 1);
        if (ArticSword.getEconomy().getBalance(p) < price) {
            Messages.send(p, "messages.not-enough-money", "%prefix%You don't have enough money!");
            return;
        }

        ArticSword.getEconomy().withdrawPlayer(p, price);
        SwordUtils.setEffectLevel(p, effect, currentLevel + 1);
        SwordUtils.updateSword(p);
        SwordUtils.syncSwordEffects(p, p.getItemInHand());
        Messages.send(p, "messages.effect-purchased", "%prefix%You have successfully purchased this effect!");
    }

    private void handleRepairPurchase(Player p) {
        if (!SwordUtils.isSword(p, p.getItemInHand())) {
            Messages.send(p, "messages.must-hold-sword-repair", "%prefix%You must be holding your sword to repair it!");
            return;
        }

        int fixPrice = Messages.getFixCost();
        if (ArticSword.getEconomy().getBalance(p) < fixPrice) {
            Messages.send(p, "messages.not-enough-money", "%prefix%You don't have enough money!");
            return;
        }

        ArticSword.getEconomy().withdrawPlayer(p, fixPrice);
        p.getItemInHand().setDurability((short) 0);
        p.updateInventory();
        SwordUtils.syncSwordEffects(p, p.getItemInHand());
        p.playSound(p.getLocation(), Sound.ANVIL_USE, 5.0f, 1.0f);
        Messages.send(p, "messages.sword-repaired", "%prefix%Your sword has been repaired!");
    }
}
