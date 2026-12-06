package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

public class anvilListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent e) {
        Inventory clicked = e.getClickedInventory();
        if (clicked == null || clicked.getType() != InventoryType.ANVIL || !(e.getWhoClicked() instanceof Player)) {
            return;
        }
        if (e.getSlot() != 2) {
            return;
        }
        Player p = (Player) e.getWhoClicked();
        if (SwordUtils.isSword(p, clicked.getItem(0)) || SwordUtils.isSword(p, clicked.getItem(1))) {
            e.setCancelled(true);
        }
    }
}
