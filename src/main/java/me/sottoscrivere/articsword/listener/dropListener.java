package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public class dropListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent e) {
        if (e.getItemDrop() == null) {
            return;
        }
        ItemStack is = e.getItemDrop().getItemStack();
        if (SwordUtils.isSword(e.getPlayer(), is)) {
            e.setCancelled(true);
            e.getPlayer().updateInventory();
        }
    }
}
