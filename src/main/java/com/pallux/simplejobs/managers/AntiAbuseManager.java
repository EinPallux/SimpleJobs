package com.pallux.simplejobs.managers;

import com.pallux.simplejobs.SimpleJobs;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.HashMap;
import java.util.Map;

public class AntiAbuseManager {

    private final SimpleJobs plugin;
    private final Map<String, Long> placedBlocks;

    public AntiAbuseManager(SimpleJobs plugin) {
        this.plugin = plugin;
        this.placedBlocks = new HashMap<>();
    }

    /**
     * Mark a block as player-placed
     */
    public void markBlockPlaced(Block block) {
        if (!plugin.getConfigManager().isAntiAbuseEnabled()) {
            return;
        }

        String key = getBlockKey(block);
        placedBlocks.put(key, System.currentTimeMillis());
    }

    /**
     * Check if a block was recently placed by a player
     */
    public boolean isRecentlyPlaced(Block block) {
        if (!plugin.getConfigManager().isAntiAbuseEnabled()) {
            return false;
        }

        String key = getBlockKey(block);

        if (!placedBlocks.containsKey(key)) {
            return false;
        }

        long placedTime = placedBlocks.get(key);
        long cooldown = plugin.getConfigManager().getAntiAbuseCooldown() * 1000L;
        long currentTime = System.currentTimeMillis();

        if (currentTime - placedTime < cooldown) {
            return true;
        } else {
            // Remove expired entry
            placedBlocks.remove(key);
            return false;
        }
    }

    /**
     * Remove a block from tracking when broken
     */
    public void removeBlock(Block block) {
        String key = getBlockKey(block);
        placedBlocks.remove(key);
    }

    /**
     * Clear all tracked blocks
     */
    public void clearAll() {
        placedBlocks.clear();
    }

    /**
     * Clean up expired entries periodically
     */
    public void cleanupExpired() {
        long cooldown = plugin.getConfigManager().getAntiAbuseCooldown() * 1000L;
        long currentTime = System.currentTimeMillis();

        placedBlocks.entrySet().removeIf(entry ->
                currentTime - entry.getValue() >= cooldown
        );
    }

    /**
     * Get unique key for a block location
     */
    private String getBlockKey(Block block) {
        Location loc = block.getLocation();
        return loc.getWorld().getName() + ":" +
                loc.getBlockX() + ":" +
                loc.getBlockY() + ":" +
                loc.getBlockZ();
    }

    /**
     * Start cleanup task
     */
    public void startCleanupTask() {
        if (!plugin.getConfigManager().isAntiAbuseEnabled()) {
            return;
        }

        // Run cleanup every 5 minutes (6000 ticks)
        plugin.getServer().getScheduler().runTaskTimer(plugin,
                this::cleanupExpired,
                6000L,
                6000L
        );
    }
}