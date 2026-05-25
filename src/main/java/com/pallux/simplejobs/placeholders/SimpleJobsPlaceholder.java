package com.pallux.simplejobs.placeholders;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.data.PlayerData;
import com.pallux.simplejobs.jobs.Job;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class SimpleJobsPlaceholder extends PlaceholderExpansion {

    private final SimpleJobs plugin;

    public SimpleJobsPlaceholder(SimpleJobs plugin) {
        this.plugin = plugin;
    }

    @Override
    @NotNull
    public String getAuthor() {
        return "Pallux";
    }

    @Override
    @NotNull
    public String getIdentifier() {
        return "simplejobs";
    }

    @Override
    @NotNull
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) {
            return "";
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);

        // %simplejobs_job%
        if (params.equalsIgnoreCase("job")) {
            if (data.getJobCount() == 0) {
                return "None";
            }

            List<String> shortNames = new ArrayList<>();
            for (String jobId : data.getJobs()) {
                Job job = plugin.getJobManager().getJob(jobId);
                if (job != null) {
                    shortNames.add(job.getShortName());
                }
            }

            return String.join("/", shortNames);
        }

        // %simplejobs_multiplier%
        if (params.equalsIgnoreCase("multiplier")) {
            double multiplier = plugin.getPlayerDataManager().getMultiplier(player);
            return "x" + String.format("%.1f", multiplier);
        }

        // %simplejobs_jobs_count%
        if (params.equalsIgnoreCase("jobs_count")) {
            return String.valueOf(data.getJobCount());
        }

        // %simplejobs_max_jobs%
        if (params.equalsIgnoreCase("max_jobs")) {
            return String.valueOf(plugin.getPlayerDataManager().getMaxJobs(player));
        }

        // %simplejobs_job_list%
        if (params.equalsIgnoreCase("job_list")) {
            if (data.getJobCount() == 0) {
                return "None";
            }

            List<String> jobNames = new ArrayList<>();
            for (String jobId : data.getJobs()) {
                Job job = plugin.getJobManager().getJob(jobId);
                if (job != null) {
                    jobNames.add(job.getName());
                }
            }

            return String.join(", ", jobNames);
        }

        return null;
    }
}