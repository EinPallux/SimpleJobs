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
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockPlaceListener implements Listener {

    private final SimpleJobs plugin;

    public BlockPlaceListener(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Material material = block.getType();

        // Mark block as placed for anti-abuse system
        plugin.getAntiAbuseManager().markBlockPlaced(block);

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        // Check all jobs the player has
        for (String jobId : data.getJobs()) {
            Job job = plugin.getJobManager().getJob(jobId);

            if (job == null) {
                continue;
            }

            // Check if this job pays for planting this block
            if (job.hasPlantingPayment(material)) {
                double basePayment = job.getPlantingPayment(material);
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