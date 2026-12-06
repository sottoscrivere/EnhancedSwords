package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.utils.Messages;
import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class damageListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player)) {
            return;
        }
        Player p = (Player) e.getDamager();
        ItemStack held = p.getItemInHand();
        if (!SwordUtils.isSword(p, held)) {
            return;
        }
        int remaining = held.getType().getMaxDurability() - held.getDurability();
        if (remaining <= 1) {
            e.setCancelled(true);
            p.playSound(p.getLocation(), Sound.ITEM_BREAK, 1.0f, 1.0f);
            Messages.send(p, "messages.sword-broken",
                    "%prefix%Your sword is broken and will no longer grant effects. Repair it using &e/enhancedswords gui");
        }
    }
}
