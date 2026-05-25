package com.pallux.simplejobs.jobs;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Job {

    private final String id;
    private final String name;
    private final String shortName;
    private final Material icon;
    private final List<String> description;
    private final Map<Material, Double> blockPayments;
    private final Map<Material, Double> plantingPayments;
    private final Map<EntityType, Double> entityPayments;
    private final Map<Material, Double> fishingPayments;

    public Job(String id, String name, String shortName, Material icon, List<String> description) {
        this.id = id;
        this.name = name;
        this.shortName = shortName;
        this.icon = icon;
        this.description = description;
        this.blockPayments = new HashMap<>();
        this.plantingPayments = new HashMap<>();
        this.entityPayments = new HashMap<>();
        this.fishingPayments = new HashMap<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getShortName() {
        return shortName;
    }

    public Material getIcon() {
        return icon;
    }

    public List<String> getDescription() {
        return description;
    }

    public Map<Material, Double> getBlockPayments() {
        return blockPayments;
    }

    public Map<Material, Double> getPlantingPayments() {
        return plantingPayments;
    }

    public Map<EntityType, Double> getEntityPayments() {
        return entityPayments;
    }

    public Map<Material, Double> getFishingPayments() {
        return fishingPayments;
    }

    public void addBlockPayment(Material material, double amount) {
        blockPayments.put(material, amount);
    }

    public void addPlantingPayment(Material material, double amount) {
        plantingPayments.put(material, amount);
    }

    public void addEntityPayment(EntityType entityType, double amount) {
        entityPayments.put(entityType, amount);
    }

    public void addFishingPayment(Material material, double amount) {
        fishingPayments.put(material, amount);
    }

    public double getBlockPayment(Material material) {
        return blockPayments.getOrDefault(material, 0.0);
    }

    public double getPlantingPayment(Material material) {
        return plantingPayments.getOrDefault(material, 0.0);
    }

    public double getEntityPayment(EntityType entityType) {
        return entityPayments.getOrDefault(entityType, 0.0);
    }

    public double getFishingPayment(Material material) {
        return fishingPayments.getOrDefault(material, 0.0);
    }

    public boolean hasBlockPayment(Material material) {
        return blockPayments.containsKey(material);
    }

    public boolean hasPlantingPayment(Material material) {
        return plantingPayments.containsKey(material);
    }

    public boolean hasEntityPayment(EntityType entityType) {
        return entityPayments.containsKey(entityType);
    }

    public boolean hasFishingPayment(Material material) {
        return fishingPayments.containsKey(material);
    }
}