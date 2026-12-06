package me.sottoscrivere.articsword;

import me.sottoscrivere.articsword.utils.SwordEffect;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * In-memory cache of a player's sword stats, effect levels, and ELO anti-farm state.
 */
public class EloPlayer {

    private final UUID uuid;
    private final List<UUID> killedPlayers = new ArrayList<>();
    private final Set<UUID> eloBannedList = new HashSet<>();
    private final EnumMap<SwordEffect, Integer> effectLevels = new EnumMap<>(SwordEffect.class);

    private boolean canGetElo = true;
    private int elo;
    private int kills;

    public EloPlayer(Player player) {
        this.uuid = player.getUniqueId();
        loadFromData();
    }

    public void loadFromData() {
        YamlConfiguration data = ArticSword.getData();
        if (data == null) {
            return;
        }
        String base = uuid.toString();
        this.kills = data.getInt(base + ".kills", 0);
        this.elo = data.getInt(base + ".elo", 0);
        for (SwordEffect effect : SwordEffect.values()) {
            effectLevels.put(effect, data.getInt(base + "." + effect.getConfigKey(), 0));
        }
    }

    public UUID getUniqueId() {
        return uuid;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public List<UUID> getKilledPlayers() {
        return killedPlayers;
    }

    public Set<UUID> getEloBannedList() {
        return eloBannedList;
    }

    public boolean canGetElo() {
        return canGetElo;
    }

    public void setCanGetElo(boolean canGetElo) {
        this.canGetElo = canGetElo;
    }

    public int getElo() {
        return elo;
    }

    public void setElo(int elo) {
        this.elo = elo;
    }

    public int getKills() {
        return kills;
    }

    public void setKills(int kills) {
        this.kills = kills;
    }

    public int getEffectLevel(SwordEffect effect) {
        return effectLevels.getOrDefault(effect, 0);
    }

    public void setEffectLevel(SwordEffect effect, int level) {
        effectLevels.put(effect, level);
    }
}
