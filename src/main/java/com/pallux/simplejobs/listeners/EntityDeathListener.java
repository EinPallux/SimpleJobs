package com.pallux.simplejobs.listeners;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.data.PlayerData;
import com.pallux.simplejobs.jobs.Job;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class EntityDeathListener implements Listener {

    private final SimpleJobs plugin;

    public EntityDeathListener(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();

        if (killer == null) {
            return;
        }

        EntityType entityType = event.getEntityType();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(killer);

        // Check all jobs the player has
        for (String jobId : data.getJobs()) {
            Job job = plugin.getJobManager().getJob(jobId);

            if (job == null) {
                continue;
            }

            // Check if this job pays for killing this entity
            if (job.hasEntityPayment(entityType)) {
                double basePayment = job.getEntityPayment(entityType);
                double multiplier = plugin.getPlayerDataManager().getMultiplier(killer);
                double finalPayment = basePayment * multiplier;

                // Pay the player
                plugin.getEconomy().depositPlayer(killer, finalPayment);

                // Send payment message
                String entityName = formatEntityName(entityType.name());
                plugin.getMessageManager().sendPaymentReceived(killer, job.getName(), entityName, finalPayment);
            }
        }
    }

    private String formatEntityName(String name) {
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