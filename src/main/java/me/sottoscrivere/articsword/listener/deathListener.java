package me.sottoscrivere.articsword.listener;

import me.sottoscrivere.articsword.ArticSword;
import me.sottoscrivere.articsword.EloPlayer;
import me.sottoscrivere.articsword.utils.Messages;
import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class deathListener implements Listener {

    private static final long RECENT_KILL_WINDOW_TICKS = 1800L; // 90 seconds
    private static final long ELO_FARM_BAN_TICKS = 28800L;     // 24 minutes

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        e.getDrops().removeIf(itemStack -> SwordUtils.isSword(victim, itemStack));

        Player killer = victim.getKiller();
        if (killer == null) {
            return;
        }

        EloPlayer eloPlayer = SwordUtils.getEloPlayer(killer);
        UUID killerId = killer.getUniqueId();
        UUID victimId = victim.getUniqueId();

        if (!SwordUtils.isSword(killer, killer.getItemInHand())) {
            return;
        }

        SwordUtils.incrementKills(killer);

        // Anti-farm check: detect 3 consecutive kills of the same player within the window.
        List<UUID> killedPlayers = eloPlayer.getKilledPlayers();
        if (killedPlayers.size() >= 3) {
            int size = killedPlayers.size();
            UUID k1 = killedPlayers.get(size - 1);
            UUID k2 = killedPlayers.get(size - 2);
            UUID k3 = killedPlayers.get(size - 3);
            if (k1.equals(victimId) && k2.equals(victimId) && k3.equals(victimId)) {
                if (eloPlayer.getEloBannedList().add(victimId)) {
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            EloPlayer ep = SwordUtils.getEloPlayerIfPresent(killerId);
                            if (ep != null) {
                                ep.getEloBannedList().remove(victimId);
                            }
                        }
                    }.runTaskLater(ArticSword.getInstance(), ELO_FARM_BAN_TICKS);
                }
            }
        }

        if (eloPlayer.canGetElo() && !eloPlayer.getEloBannedList().contains(victimId)) {
            int minElo = ArticSword.getInstance().getConfig().getInt("settings.elo.kill-reward-min", 6);
            int maxElo = Math.max(minElo, ArticSword.getInstance().getConfig().getInt("settings.elo.kill-reward-max", 7));
            int gained = ThreadLocalRandom.current().nextInt(minElo, maxElo + 1);
            SwordUtils.addElo(killer, gained);
            Messages.send(killer, "messages.elo-gained",
                    "%prefix%You gained &e%elo% &7ELO for killing &b%victim%&7.",
                    "%elo%", String.valueOf(gained),
                    "%victim%", victim.getName());
        }

        killedPlayers.add(victimId);
        new BukkitRunnable() {
            @Override
            public void run() {
                EloPlayer ep = SwordUtils.getEloPlayerIfPresent(killerId);
                if (ep != null) {
                    ep.getKilledPlayers().remove(victimId);
                }
            }
        }.runTaskLater(ArticSword.getInstance(), RECENT_KILL_WINDOW_TICKS);
    }
}
