package com.pallux.simplejobs.managers;

import com.pallux.simplejobs.SimpleJobs;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class ConfigManager {

    private final SimpleJobs plugin;
    private FileConfiguration config;

    public ConfigManager(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        // Create plugin folder if it doesn't exist
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        // Create config.yml
        File configFile = new File(plugin.getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            plugin.saveResource("config.yml", false);
        }

        config = YamlConfiguration.loadConfiguration(configFile);

        // Load defaults
        InputStream defConfigStream = plugin.getResource("config.yml");
        if (defConfigStream != null) {
            YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defConfigStream));
            config.setDefaults(defConfig);
        }
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public String getFillItemMaterial() {
        return config.getString("gui.fill-item", "BLACK_STAINED_GLASS_PANE");
    }

    public String getFillItemName() {
        return config.getString("gui.fill-item-name", " ");
    }

    public String getMainGUITitle() {
        return config.getString("gui.main-gui.title", "SimpleJobs - Jobs Menu");
    }

    public int getMainGUISize() {
        return config.getInt("gui.main-gui.size", 54);
    }

    public String getJobGUITitle(String jobName) {
        return config.getString("gui.job-gui.title", "{job} - Job Info").replace("{job}", jobName);
    }

    public int getJobGUISize() {
        return config.getInt("gui.job-gui.size", 54);
    }

    public boolean isAntiAbuseEnabled() {
        return config.getBoolean("anti-abuse.enabled", true);
    }

    public int getAntiAbuseCooldown() {
        return config.getInt("anti-abuse.cooldown-seconds", 30);
    }

    // Main GUI slot configurations
    public int getMainGUIInfoSlot() {
        return config.getInt("gui.main-gui.info-item.slot", 4);
    }

    public int getMainGUICloseSlot() {
        return config.getInt("gui.main-gui.close-item.slot", 49);
    }

    public int[] getMainGUIJobSlots() {
        return config.getIntegerList("gui.main-gui.job-slots").stream()
                .mapToInt(Integer::intValue)
                .toArray();
    }

    // Job GUI slot configurations
    public int getJobGUIIconSlot() {
        return config.getInt("gui.job-gui.job-icon-slot", 4);
    }

    public int getJobGUIJoinLeaveSlot() {
        return config.getInt("gui.job-gui.join-leave-button.slot", 49);
    }

    public int getJobGUIBackSlot() {
        return config.getInt("gui.job-gui.back-button.slot", 45);
    }

    public int getJobGUIPreviousPageSlot() {
        return config.getInt("gui.job-gui.previous-page.slot", 47);
    }

    public int getJobGUINextPageSlot() {
        return config.getInt("gui.job-gui.next-page.slot", 51);
    }

    public int[] getJobGUIPaymentSlots() {
        return config.getIntegerList("gui.job-gui.payment-slots").stream()
                .mapToInt(Integer::intValue)
                .toArray();
    }

    public void saveConfig() {
        try {
            config.save(new File(plugin.getDataFolder(), "config.yml"));
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save config.yml!");
            e.printStackTrace();
        }
    }
}