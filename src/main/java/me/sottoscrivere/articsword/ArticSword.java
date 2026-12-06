package me.sottoscrivere.articsword;

import me.sottoscrivere.articsword.listener.anvilListener;
import me.sottoscrivere.articsword.listener.changeInventoryListener;
import me.sottoscrivere.articsword.listener.craftListener;
import me.sottoscrivere.articsword.listener.damageListener;
import me.sottoscrivere.articsword.listener.deathListener;
import me.sottoscrivere.articsword.listener.dropListener;
import me.sottoscrivere.articsword.listener.inventoryListener;
import me.sottoscrivere.articsword.listener.joinListener;
import me.sottoscrivere.articsword.listener.respawnListener;
import me.sottoscrivere.articsword.listener.shopListener;
import me.sottoscrivere.articsword.tasks.effectTask;
import me.sottoscrivere.articsword.utils.SwordUtils;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public final class ArticSword extends JavaPlugin {

    private static ArticSword instance;
    private static Economy econ;
    private static YamlConfiguration data;
    private static File dataFile;

    public ArticSword() {
        ArticSword.instance = this;
    }

    public static ArticSword getInstance() {
        return instance;
    }

    public static YamlConfiguration getData() {
        return data;
    }

    public static Economy getEconomy() {
        return econ;
    }

    @Override
    public void onEnable() {
        if (!setupEconomy()) {
            getLogger().warning("No Vault economy provider found! Disabling EnhancedSwords.");
            Bukkit.getScheduler().cancelTasks(this);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        setupData();
        saveDefaultConfig();

        getCommand("enhancedswords").setExecutor(new SwordCommand());
        getCommand("fix").setExecutor(new FixCommand());

        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new joinListener(), this);
        pm.registerEvents(new inventoryListener(), this);
        pm.registerEvents(new dropListener(), this);
        pm.registerEvents(new shopListener(), this);
        pm.registerEvents(new deathListener(), this);
        pm.registerEvents(new respawnListener(), this);
        pm.registerEvents(new changeInventoryListener(), this);
        pm.registerEvents(new damageListener(), this);
        pm.registerEvents(new anvilListener(), this);
        pm.registerEvents(new craftListener(), this);

        // Fallback periodic sync every 10 ticks; hotbar switches also sync immediately via changeInventoryListener.
        new effectTask().runTaskTimer(this, 10L, 10L);

        getLogger().info("");
        getLogger().info("  _____       _                            _ ____                       _     ");
        getLogger().info(" | ____|_ __ | |__   __ _ _ __   ___ ___  __| / ___|_      _____  _ __ __| |___ ");
        getLogger().info(" |  _| | '_ \\| '_ \\ / _` | '_ \\ / __/ _ \\/ _` \\___ \\ \\ /\\ / / _ \\| '__/ _` / __|");
        getLogger().info(" | |___| | | | | | | (_| | | | | (_|  __/ (_| |___) \\ V  V / (_) | | | (_| \\__ \\");
        getLogger().info(" |_____|_| |_|_| |_|\\__,_|_| |_|\\___\\___|\\__,_|____/ \\_/\\_/ \\___/|_|  \\__,_|___/");
        getLogger().info("                        EnhancedSwords v2.0 by sottoscrivere");
    }

    @Override
    public void onDisable() {
        Bukkit.getScheduler().cancelTasks(this);
        if (data != null && dataFile != null) {
            saveData();
        }
    }

    private void setupData() {
        if (!getDataFolder().exists() && !getDataFolder().mkdirs()) {
            getLogger().warning("Could not create plugin data folder.");
        }
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                getLogger().warning("An error occurred while creating data.yml: " + e.getMessage());
            }
        }
        data = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void reloadData() {
        reloadConfig();
        setupData();
        SwordUtils.reloadCachedPlayers();
    }

    public void takeElo(Player p, int amount) {
        SwordUtils.addElo(p, -amount);
    }

    public static void saveData() {
        if (data == null || dataFile == null) {
            return;
        }
        try {
            data.save(dataFile);
        } catch (IOException e) {
            if (instance != null) {
                instance.getLogger().warning("An error occurred while saving data.yml: " + e.getMessage());
            }
        }
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }
}
