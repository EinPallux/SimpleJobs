package com.pallux.simplejobs.data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private final List<String> jobs;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.jobs = new ArrayList<>();
    }

    public UUID getUuid() {
        return uuid;
    }

    public List<String> getJobs() {
        return new ArrayList<>(jobs);
    }

    public boolean hasJob(String jobId) {
        return jobs.contains(jobId.toLowerCase());
    }

    public void addJob(String jobId) {
        if (!hasJob(jobId)) {
            jobs.add(jobId.toLowerCase());
        }
    }

    public void removeJob(String jobId) {
        jobs.remove(jobId.toLowerCase());
    }

    public int getJobCount() {
        return jobs.size();
    }

    public void clearJobs() {
        jobs.clear();
    }
}