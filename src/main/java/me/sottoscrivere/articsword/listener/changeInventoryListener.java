package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerItemHeldEvent;

public class changeInventoryListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        Player p = (Player) e.getWhoClicked();
        if (p.getOpenInventory().getType() == InventoryType.CRAFTING) {
            return;
        }
        if (e.getCurrentItem() != null && SwordUtils.isSword(p, e.getCurrentItem())) {
            e.setCancelled(true);
            return;
        }
        if (e.getHotbarButton() != -1 && SwordUtils.isSword(p, p.getInventory().getItem(e.getHotbarButton()))) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemHeldChange(PlayerItemHeldEvent e) {
        Player p = e.getPlayer();
        SwordUtils.syncSwordEffects(p, p.getInventory().getItem(e.getNewSlot()));
    }
}
