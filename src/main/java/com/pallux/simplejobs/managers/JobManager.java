package com.pallux.simplejobs.managers;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.jobs.Job;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;

import java.io.File;
import java.util.*;

public class JobManager {

    private final SimpleJobs plugin;
    private final Map<String, Job> jobs;

    public JobManager(SimpleJobs plugin) {
        this.plugin = plugin;
        this.jobs = new HashMap<>();
    }

    public void loadJobs() {
        jobs.clear();

        // Create jobs folder if it doesn't exist
        File jobsFolder = new File(plugin.getDataFolder(), "jobs");
        if (!jobsFolder.exists()) {
            jobsFolder.mkdirs();

            // Save default job files
            plugin.saveResource("jobs/woodcutter.yml", false);
            plugin.saveResource("jobs/miner.yml", false);
            plugin.saveResource("jobs/farmer.yml", false);
            plugin.saveResource("jobs/fisher.yml", false);
            plugin.saveResource("jobs/hunter.yml", false);
        }

        // Load all job files
        File[] jobFiles = jobsFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (jobFiles == null) {
            plugin.getLogger().warning("No job files found in jobs folder!");
            return;
        }

        for (File jobFile : jobFiles) {
            loadJob(jobFile);
        }

        plugin.getLogger().info("Loaded " + jobs.size() + " job(s)!");
    }

    private void loadJob(File file) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);

        String jobId = file.getName().replace(".yml", "");
        String jobName = config.getString("job.name", jobId);
        String shortName = config.getString("job.short-name", jobName.substring(0, 2).toUpperCase());

        Material icon;
        try {
            icon = Material.valueOf(config.getString("job.icon", "STONE"));
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid icon material for job " + jobId + ", using STONE");
            icon = Material.STONE;
        }

        List<String> description = config.getStringList("job.description");

        Job job = new Job(jobId, jobName, shortName, icon, description);

        // Load block payments
        ConfigurationSection paymentsSection = config.getConfigurationSection("payments");
        if (paymentsSection != null) {
            for (String key : paymentsSection.getKeys(false)) {
                try {
                    double amount = paymentsSection.getDouble(key);

                    // For Fisher job, everything is a fishing payment (Material)
                    if (jobId.equalsIgnoreCase("fisher")) {
                        try {
                            Material material = Material.valueOf(key);
                            job.addFishingPayment(material, amount);
                            continue;
                        } catch (IllegalArgumentException e) {
                            plugin.getLogger().warning("Invalid material '" + key + "' in fisher job");
                            continue;
                        }
                    }

                    // For Hunter job, try EntityType first
                    if (jobId.equalsIgnoreCase("hunter")) {
                        try {
                            EntityType entityType = EntityType.valueOf(key);
                            job.addEntityPayment(entityType, amount);
                            continue;
                        } catch (IllegalArgumentException e) {
                            plugin.getLogger().warning("Invalid entity '" + key + "' in hunter job");
                            continue;
                        }
                    }

                    // For all other jobs, try Material (block payments)
                    try {
                        Material material = Material.valueOf(key);
                        job.addBlockPayment(material, amount);
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid material '" + key + "' in job " + jobId);
                    }

                } catch (Exception e) {
                    plugin.getLogger().warning("Error loading payment for '" + key + "' in job " + jobId + ": " + e.getMessage());
                }
            }
        }

        // Load planting payments (for Farmer job)
        ConfigurationSection plantingSection = config.getConfigurationSection("planting-payments");
        if (plantingSection != null) {
            for (String key : plantingSection.getKeys(false)) {
                try {
                    Material material = Material.valueOf(key);
                    double amount = plantingSection.getDouble(key);
                    job.addPlantingPayment(material, amount);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid material '" + key + "' in planting-payments for job " + jobId);
                }
            }
        }

        jobs.put(jobId, job);
        plugin.getLogger().info("Loaded job: " + jobName + " (" + jobId + ")");
    }

    public Job getJob(String id) {
        return jobs.get(id.toLowerCase());
    }

    public Collection<Job> getAllJobs() {
        return jobs.values();
    }

    public List<Job> getJobsList() {
        return new ArrayList<>(jobs.values());
    }

    public boolean jobExists(String id) {
        return jobs.containsKey(id.toLowerCase());
    }

    public Map<String, Job> getJobs() {
        return jobs;
    }
}