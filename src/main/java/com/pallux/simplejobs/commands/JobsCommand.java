package com.pallux.simplejobs.commands;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.jobs.Job;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class JobsCommand implements CommandExecutor, TabCompleter {

    private final SimpleJobs plugin;

    public JobsCommand(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageManager().getMessage("player-only"));
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            plugin.getGUIManager().openMainJobsGUI(player);
            return true;
        }

        String jobId = args[0];
        Job job = plugin.getJobManager().getJob(jobId);

        if (job == null) {
            plugin.getMessageManager().sendInvalidJob(player, jobId);
            return true;
        }

        plugin.getGUIManager().openJobGUI(player, jobId, 0);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            for (Job job : plugin.getJobManager().getAllJobs()) {
                completions.add(job.getId());
            }
        }

        return completions;
    }
}