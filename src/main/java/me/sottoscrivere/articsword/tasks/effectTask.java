package me.sottoscrivere.articsword.tasks;

import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Periodically synchronizes sword potion effects for all online players.
 */
public class effectTask extends BukkitRunnable {

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            SwordUtils.syncSwordEffects(player, player.getItemInHand());
        }
    }
}
