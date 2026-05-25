package com.pallux.simplejobs.listeners;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.data.PlayerData;
import com.pallux.simplejobs.jobs.Job;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerFishListener implements Listener {

    private final SimpleJobs plugin;

    public PlayerFishListener(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }

        if (!(event.getCaught() instanceof Item)) {
            return;
        }

        Player player = event.getPlayer();
        Item caughtItem = (Item) event.getCaught();
        ItemStack itemStack = caughtItem.getItemStack();
        Material material = itemStack.getType();

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        // Check all jobs the player has
        for (String jobId : data.getJobs()) {
            Job job = plugin.getJobManager().getJob(jobId);

            if (job == null) {
                continue;
            }

            // Check if this job pays for catching this item
            if (job.hasFishingPayment(material)) {
                double basePayment = job.getFishingPayment(material);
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