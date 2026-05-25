package com.pallux.simplejobs.managers;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.data.PlayerData;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PlayerDataManager {

    private final SimpleJobs plugin;
    private final Map<UUID, PlayerData> playerDataMap;
    private File dataFile;
    private FileConfiguration dataConfig;

    public PlayerDataManager(SimpleJobs plugin) {
        this.plugin = plugin;
        this.playerDataMap = new HashMap<>();
    }

    public void loadPlayerData() {
        dataFile = new File(plugin.getDataFolder(), "playerdata.yml");

        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create playerdata.yml!");
                e.printStackTrace();
            }
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        // Load all player data
        for (String uuidString : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidString);
                PlayerData playerData = new PlayerData(uuid);

                List<String> jobs = dataConfig.getStringList(uuidString + ".jobs");
                for (String job : jobs) {
                    playerData.addJob(job);
                }

                playerDataMap.put(uuid, playerData);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in playerdata.yml: " + uuidString);
            }
        }

        plugin.getLogger().info("Loaded data for " + playerDataMap.size() + " player(s)!");
    }

    public void savePlayerData() {
        for (PlayerData playerData : playerDataMap.values()) {
            String uuid = playerData.getUuid().toString();
            dataConfig.set(uuid + ".jobs", playerData.getJobs());
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save playerdata.yml!");
            e.printStackTrace();
        }
    }

    public PlayerData getPlayerData(UUID uuid) {
        return playerDataMap.computeIfAbsent(uuid, PlayerData::new);
    }

    public PlayerData getPlayerData(Player player) {
        return getPlayerData(player.getUniqueId());
    }

    public int getMaxJobs(Player player) {
        for (int i = 5; i >= 1; i--) {
            if (player.hasPermission("simplejobs.jobs." + i)) {
                return i;
            }
        }
        return 1; // Default
    }

    public double getMultiplier(Player player) {
        double highestMultiplier = 1.0;

        int[] multipliers = {100, 75, 50, 25, 10};
        for (int mult : multipliers) {
            if (player.hasPermission("simplejobs.premium." + mult)) {
                highestMultiplier = 1.0 + (mult / 100.0);
                break;
            }
        }

        return highestMultiplier;
    }

    public boolean canJoinJob(Player player) {
        PlayerData data = getPlayerData(player);
        return data.getJobCount() < getMaxJobs(player);
    }

    public void joinJob(Player player, String jobId) {
        PlayerData data = getPlayerData(player);
        data.addJob(jobId);
        savePlayerData();
    }

    public void leaveJob(Player player, String jobId) {
        PlayerData data = getPlayerData(player);
        data.removeJob(jobId);
        savePlayerData();
    }
}