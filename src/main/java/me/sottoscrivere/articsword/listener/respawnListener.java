package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public class respawnListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onRespawn(PlayerRespawnEvent e) {
        if (!SwordUtils.hasCustomSword(e.getPlayer())) {
            SwordUtils.giveSword(e.getPlayer());
        }
    }
}
