package com.pallux.simplejobs.managers;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.utils.ColorUtils;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class MessageManager {

    private final SimpleJobs plugin;
    private FileConfiguration messages;

    public MessageManager(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    public void loadMessages() {
        // Create messages.yml
        File messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }

        messages = YamlConfiguration.loadConfiguration(messagesFile);

        // Load defaults
        InputStream defMessagesStream = plugin.getResource("messages.yml");
        if (defMessagesStream != null) {
            YamlConfiguration defMessages = YamlConfiguration.loadConfiguration(new InputStreamReader(defMessagesStream));
            messages.setDefaults(defMessages);
        }
    }

    public String getMessage(String path) {
        String message = messages.getString(path, "&cMessage not found: " + path);

        // Replace prefix placeholder
        String prefix = messages.getString("prefix", "[SimpleJobs] ");
        message = message.replace("{prefix}", prefix);

        return ColorUtils.colorize(message);
    }

    public String getMessage(String path, Map<String, String> placeholders) {
        String message = messages.getString(path, "&cMessage not found: " + path);

        // Replace prefix placeholder first
        String prefix = messages.getString("prefix", "[SimpleJobs] ");
        message = message.replace("{prefix}", prefix);

        // Replace other placeholders
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }

        return ColorUtils.colorize(message);
    }

    public void sendMessage(Player player, String path) {
        player.sendMessage(getMessage(path));
    }

    public void sendMessage(Player player, String path, Map<String, String> placeholders) {
        player.sendMessage(getMessage(path, placeholders));
    }

    // Convenience methods for common messages
    public void sendNoPermission(Player player) {
        sendMessage(player, "no-permission");
    }

    public void sendReloadSuccess(Player player) {
        sendMessage(player, "reload-success");
    }

    public void sendJobJoined(Player player, String jobName) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("job", jobName);
        sendMessage(player, "job-joined", placeholders);
    }

    public void sendJobLeft(Player player, String jobName) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("job", jobName);
        sendMessage(player, "job-left", placeholders);
    }

    public void sendAlreadyInJob(Player player, String jobName) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("job", jobName);
        sendMessage(player, "already-in-job", placeholders);
    }

    public void sendNotInJob(Player player, String jobName) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("job", jobName);
        sendMessage(player, "not-in-job", placeholders);
    }

    public void sendMaxJobsReached(Player player, int current, int max) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("current_jobs", String.valueOf(current));
        placeholders.put("max_jobs", String.valueOf(max));
        sendMessage(player, "max-jobs-reached", placeholders);
    }

    public void sendInvalidJob(Player player, String jobName) {
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("job", jobName);
        sendMessage(player, "invalid-job", placeholders);
    }

    public void sendPaymentReceived(Player player, String jobName, String item, double amount) {
        String message = ColorUtils.colorize("&#00FF00+$" + String.format("%.2f", amount));
        player.sendActionBar(message);
    }
}