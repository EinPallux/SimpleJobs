package com.pallux.simplejobs.listeners;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.data.PlayerData;
import com.pallux.simplejobs.jobs.Job;
import com.pallux.simplejobs.managers.ConfigManager;
import com.pallux.simplejobs.managers.GUIManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;

public class GUIListener implements Listener {

    private final SimpleJobs plugin;

    public GUIListener(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();

        // Check if this is a SimpleJobs GUI
        InventoryHolder holder = event.getInventory().getHolder();

        if (!(holder instanceof GUIManager.GUIHolder)) {
            return;
        }

        // Cancel all clicks in SimpleJobs GUIs FIRST
        event.setCancelled(true);

        // Make sure they're clicking in the GUI, not their own inventory
        if (event.getClickedInventory() == null) {
            return;
        }

        if (event.getCurrentItem() == null) {
            return;
        }

        // Check if clicking in the top inventory (GUI) using raw slot
        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) {
            return;
        }

        GUIManager.GUIHolder guiHolder = (GUIManager.GUIHolder) holder;
        int slot = event.getSlot();

        try {
            if (guiHolder.getType() == GUIManager.GUIType.MAIN_MENU) {
                handleMainMenuClick(player, slot);
            } else if (guiHolder.getType() == GUIManager.GUIType.JOB_MENU) {
                handleJobMenuClick(player, slot);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Error handling GUI click: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        // Prevent dragging items in SimpleJobs GUIs
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof GUIManager.GUIHolder) {
            event.setCancelled(true);
        }
    }

    private void handleMainMenuClick(Player player, int slot) {
        ConfigManager config = plugin.getConfigManager();

        // Close button
        if (slot == config.getMainGUICloseSlot()) {
            player.closeInventory();
            return;
        }

        // Info item
        if (slot == config.getMainGUIInfoSlot()) {
            return;
        }

        // Job slots
        int[] jobSlots = config.getMainGUIJobSlots();

        for (int i = 0; i < jobSlots.length; i++) {
            if (slot == jobSlots[i]) {
                if (i < plugin.getJobManager().getJobsList().size()) {
                    Job job = plugin.getJobManager().getJobsList().get(i);
                    plugin.getGUIManager().openJobGUI(player, job.getId(), 0);
                }
                return;
            }
        }
    }

    private void handleJobMenuClick(Player player, int slot) {
        ConfigManager config = plugin.getConfigManager();

        String jobId = plugin.getGUIManager().getCurrentJob(player.getUniqueId());
        int currentPage = plugin.getGUIManager().getCurrentPage(player.getUniqueId());

        if (jobId == null) {
            player.closeInventory();
            return;
        }

        Job job = plugin.getJobManager().getJob(jobId);
        if (job == null) {
            player.closeInventory();
            return;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        // Back button
        if (slot == config.getJobGUIBackSlot()) {
            plugin.getGUIManager().openMainJobsGUI(player);
            return;
        }

        // Previous page button
        if (slot == config.getJobGUIPreviousPageSlot()) {
            if (currentPage > 0) {
                plugin.getGUIManager().openJobGUI(player, jobId, currentPage - 1);
            }
            return;
        }

        // Join/Leave button (same slot)
        if (slot == config.getJobGUIJoinLeaveSlot()) {
            if (data.hasJob(jobId)) {
                // Leave job
                plugin.getPlayerDataManager().leaveJob(player, jobId);
                plugin.getMessageManager().sendJobLeft(player, job.getName());
                // Refresh GUI to show join button
                plugin.getGUIManager().openJobGUI(player, jobId, currentPage);
            } else {
                // Join job
                if (!plugin.getPlayerDataManager().canJoinJob(player)) {
                    int max = plugin.getPlayerDataManager().getMaxJobs(player);
                    plugin.getMessageManager().sendMaxJobsReached(player, data.getJobCount(), max);
                } else {
                    plugin.getPlayerDataManager().joinJob(player, jobId);
                    plugin.getMessageManager().sendJobJoined(player, job.getName());
                    // Refresh GUI to show leave button
                    plugin.getGUIManager().openJobGUI(player, jobId, currentPage);
                }
            }
            return;
        }

        // Next page button
        if (slot == config.getJobGUINextPageSlot()) {
            // Check if there actually is a next page
            int totalPages = plugin.getGUIManager().getTotalPages(job);
            if (currentPage < totalPages - 1) {
                plugin.getGUIManager().openJobGUI(player, jobId, currentPage + 1);
            }
            return;
        }

        // Job icon or payment items - do nothing
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getPlayer();

        // Check if this is a SimpleJobs GUI
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof GUIManager.GUIHolder) {
            // Don't clear if another GUI is about to open (delayed by 1 tick)
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                // Only clear if no GUI is currently open
                if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof GUIManager.GUIHolder)) {
                    plugin.getGUIManager().clearPlayer(player.getUniqueId());
                }
            }, 1L);
        }
    }
}