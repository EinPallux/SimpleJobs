package com.pallux.simplejobs.listeners;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.data.PlayerData;
import com.pallux.simplejobs.jobs.Job;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockBreakListener implements Listener {

    private final SimpleJobs plugin;

    public BlockBreakListener(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Material material = block.getType();

        // Check if block was recently placed by a player (anti-abuse)
        if (plugin.getAntiAbuseManager().isRecentlyPlaced(block)) {
            return;
        }

        // Remove block from tracking
        plugin.getAntiAbuseManager().removeBlock(block);

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        // Check all jobs the player has
        for (String jobId : data.getJobs()) {
            Job job = plugin.getJobManager().getJob(jobId);

            if (job == null) {
                continue;
            }

            // Check if this job pays for breaking this block
            if (job.hasBlockPayment(material)) {
                double basePayment = job.getBlockPayment(material);
                double multiplier = plugin.getPlayerDataManager().getMultiplier(player);
                double finalPayment = basePayment * multiplier;

                // Pay the player
                plugin.getEconomy().depositPlayer(player, finalPayment);

                // Send payment message
                String itemName = formatMaterialName(material.name());
                plugin.getMessageManager().sendPaymentReceived(player, job.getName(), itemName, finalPayment);
            }
        }
    }

    private String formatMaterialName(String name) {
        String[] words = name.toLowerCase().split("_");
        StringBuilder formatted = new StringBuilder();

        for (String word : words) {
            formatted.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1))
                    .append(" ");
        }

        return formatted.toString().trim();
    }
}