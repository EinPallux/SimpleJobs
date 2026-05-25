package com.pallux.simplejobs;

import com.pallux.simplejobs.commands.JobsCommand;
import com.pallux.simplejobs.commands.SimpleJobsCommand;
import com.pallux.simplejobs.listeners.*;
import com.pallux.simplejobs.managers.*;
import com.pallux.simplejobs.placeholders.SimpleJobsPlaceholder;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class SimpleJobs extends JavaPlugin {

    private static SimpleJobs instance;
    private Economy economy;

    private ConfigManager configManager;
    private MessageManager messageManager;
    private JobManager jobManager;
    private PlayerDataManager playerDataManager;
    private GUIManager guiManager;
    private AntiAbuseManager antiAbuseManager;

    @Override
    public void onEnable() {
        instance = this;

        // Check for Vault
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("Vault economy hooked successfully!");

        // Initialize managers
        configManager = new ConfigManager(this);
        messageManager = new MessageManager(this);
        jobManager = new JobManager(this);
        playerDataManager = new PlayerDataManager(this);
        guiManager = new GUIManager(this);
        antiAbuseManager = new AntiAbuseManager(this);

        // Load configurations
        configManager.loadConfig();
        messageManager.loadMessages();
        jobManager.loadJobs();
        playerDataManager.loadPlayerData();

        // Register commands
        getCommand("sj").setExecutor(new SimpleJobsCommand(this));
        getCommand("jobs").setExecutor(new JobsCommand(this));

        // Register listeners
        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockPlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new EntityDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerFishListener(this), this);
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);

        // Register PlaceholderAPI expansion
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new SimpleJobsPlaceholder(this).register();
            getLogger().info("PlaceholderAPI hooked successfully!");
        }

        // Start anti-abuse cleanup task
        antiAbuseManager.startCleanupTask();

        getLogger().info("SimpleJobs has been enabled!");
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.savePlayerData();
        }
        getLogger().info("SimpleJobs has been disabled!");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    public void reload() {
        configManager.loadConfig();
        messageManager.loadMessages();
        jobManager.loadJobs();
        playerDataManager.loadPlayerData();
    }

    public static SimpleJobs getInstance() {
        return instance;
    }

    public Economy getEconomy() {
        return economy;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    public JobManager getJobManager() {
        return jobManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public GUIManager getGUIManager() {
        return guiManager;
    }

    public AntiAbuseManager getAntiAbuseManager() {
        return antiAbuseManager;
    }
}