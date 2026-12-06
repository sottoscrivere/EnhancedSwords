package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

public class joinListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        if (!SwordUtils.hasCustomSword(p)) {
            int filledSlots = 0;
            for (ItemStack itemStack : p.getInventory().getContents()) {
                if (itemStack != null) {
                    filledSlots++;
                }
            }
            if (filledSlots == 36) {
                p.getInventory().setItem(0, null);
            }
            SwordUtils.giveSword(p);
        }
        SwordUtils.syncSwordEffects(p, p.getItemInHand());
    }
}
