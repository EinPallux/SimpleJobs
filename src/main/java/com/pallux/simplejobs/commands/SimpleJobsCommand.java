package com.pallux.simplejobs.commands;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.data.PlayerData;
import com.pallux.simplejobs.jobs.Job;
import com.pallux.simplejobs.utils.ColorUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;

public class SimpleJobsCommand implements CommandExecutor, TabCompleter {

    private final SimpleJobs plugin;

    public SimpleJobsCommand(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length == 0) {
            sender.sendMessage(ColorUtils.colorize(plugin.getMessageManager().getMessage("usage-main")));
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                return handleReload(sender);
            case "jobs":
                return handleJobs(sender, args);
            case "info":
                return handleInfo(sender);
            default:
                sender.sendMessage(ColorUtils.colorize(plugin.getMessageManager().getMessage("usage-main")));
                return true;
        }
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("simplejobs.admin.reload")) {
            sender.sendMessage(plugin.getMessageManager().getMessage("no-permission"));
            return true;
        }

        plugin.reload();
        sender.sendMessage(plugin.getMessageManager().getMessage("reload-success"));
        return true;
    }

    private boolean handleJobs(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageManager().getMessage("player-only"));
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 1) {
            plugin.getGUIManager().openMainJobsGUI(player);
            return true;
        }

        String action = args[1].toLowerCase();

        if (action.equalsIgnoreCase("join")) {
            if (args.length < 3) {
                player.sendMessage(plugin.getMessageManager().getMessage("usage-join"));
                return true;
            }
            return handleJoinJob(player, args[2]);
        } else if (action.equalsIgnoreCase("leave")) {
            if (args.length < 3) {
                player.sendMessage(plugin.getMessageManager().getMessage("usage-leave"));
                return true;
            }
            return handleLeaveJob(player, args[2]);
        } else {
            // Try to open specific job GUI
            String jobId = args[1];
            Job job = plugin.getJobManager().getJob(jobId);

            if (job == null) {
                plugin.getMessageManager().sendInvalidJob(player, jobId);
                return true;
            }

            plugin.getGUIManager().openJobGUI(player, jobId, 0);
            return true;
        }
    }

    private boolean handleJoinJob(Player player, String jobId) {
        Job job = plugin.getJobManager().getJob(jobId);

        if (job == null) {
            plugin.getMessageManager().sendInvalidJob(player, jobId);
            return true;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        if (data.hasJob(jobId)) {
            plugin.getMessageManager().sendAlreadyInJob(player, job.getName());
            return true;
        }

        if (!plugin.getPlayerDataManager().canJoinJob(player)) {
            int max = plugin.getPlayerDataManager().getMaxJobs(player);
            plugin.getMessageManager().sendMaxJobsReached(player, data.getJobCount(), max);
            return true;
        }

        plugin.getPlayerDataManager().joinJob(player, jobId);
        plugin.getMessageManager().sendJobJoined(player, job.getName());
        return true;
    }

    private boolean handleLeaveJob(Player player, String jobId) {
        Job job = plugin.getJobManager().getJob(jobId);

        if (job == null) {
            plugin.getMessageManager().sendInvalidJob(player, jobId);
            return true;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        if (!data.hasJob(jobId)) {
            plugin.getMessageManager().sendNotInJob(player, job.getName());
            return true;
        }

        plugin.getPlayerDataManager().leaveJob(player, jobId);
        plugin.getMessageManager().sendJobLeft(player, job.getName());
        return true;
    }

    private boolean handleInfo(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageManager().getMessage("player-only"));
            return true;
        }

        Player player = (Player) sender;
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        if (data.getJobCount() == 0) {
            player.sendMessage(plugin.getMessageManager().getMessage("job-info-none"));
            return true;
        }

        player.sendMessage(plugin.getMessageManager().getMessage("job-info-header"));

        for (String jobId : data.getJobs()) {
            Job job = plugin.getJobManager().getJob(jobId);
            if (job != null) {
                double multiplier = plugin.getPlayerDataManager().getMultiplier(player);
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("job", job.getName());
                placeholders.put("multiplier", String.format("%.1f", multiplier));
                player.sendMessage(plugin.getMessageManager().getMessage("job-info-line", placeholders));
            }
        }

        int maxJobs = plugin.getPlayerDataManager().getMaxJobs(player);
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("current_jobs", String.valueOf(data.getJobCount()));
        placeholders.put("max_jobs", String.valueOf(maxJobs));
        player.sendMessage(plugin.getMessageManager().getMessage("job-info-footer", placeholders));

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("reload");
            completions.add("jobs");
            completions.add("info");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("jobs")) {
            completions.add("join");
            completions.add("leave");
            for (Job job : plugin.getJobManager().getAllJobs()) {
                completions.add(job.getId());
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("jobs")) {
            if (args[1].equalsIgnoreCase("join") || args[1].equalsIgnoreCase("leave")) {
                for (Job job : plugin.getJobManager().getAllJobs()) {
                    completions.add(job.getId());
                }
            }
        }

        return completions;
    }
}