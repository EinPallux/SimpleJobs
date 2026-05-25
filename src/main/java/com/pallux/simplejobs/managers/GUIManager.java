package com.pallux.simplejobs.managers;

import com.pallux.simplejobs.SimpleJobs;
import com.pallux.simplejobs.data.PlayerData;
import com.pallux.simplejobs.jobs.Job;
import com.pallux.simplejobs.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.ItemFlag;

import java.util.*;

public class GUIManager {

    private final SimpleJobs plugin;
    private final Map<UUID, GUIType> activeGUIs;
    private final Map<UUID, String> currentJob;
    private final Map<UUID, Integer> currentPage;

    public GUIManager(SimpleJobs plugin) {
        this.plugin = plugin;
        this.activeGUIs = new HashMap<>();
        this.currentJob = new HashMap<>();
        this.currentPage = new HashMap<>();
    }

    public enum GUIType {
        MAIN_MENU,
        JOB_MENU
    }

    public void openMainJobsGUI(Player player) {
        String title = ColorUtils.colorize(plugin.getConfigManager().getMainGUITitle());
        Inventory gui = Bukkit.createInventory(new GUIHolder(GUIType.MAIN_MENU), 54, title);

        fillEmptySlots(gui);

        int infoSlot = plugin.getConfigManager().getMainGUIInfoSlot();
        gui.setItem(infoSlot, createInfoItem());

        int closeSlot = plugin.getConfigManager().getMainGUICloseSlot();
        gui.setItem(closeSlot, createCloseButton());

        List<Job> jobs = plugin.getJobManager().getJobsList();
        int[] jobSlots = plugin.getConfigManager().getMainGUIJobSlots();

        for (int i = 0; i < jobs.size() && i < jobSlots.length; i++) {
            gui.setItem(jobSlots[i], createJobItem(jobs.get(i), player));
        }

        activeGUIs.put(player.getUniqueId(), GUIType.MAIN_MENU);
        currentJob.remove(player.getUniqueId());
        currentPage.remove(player.getUniqueId());

        player.openInventory(gui);
    }

    public void openJobGUI(Player player, String jobId, int page) {
        Job job = plugin.getJobManager().getJob(jobId);
        if (job == null) {
            return;
        }

        activeGUIs.put(player.getUniqueId(), GUIType.JOB_MENU);
        currentJob.put(player.getUniqueId(), jobId);
        currentPage.put(player.getUniqueId(), page);

        String title = ColorUtils.colorize(plugin.getConfigManager().getJobGUITitle(job.getName()));
        Inventory gui = Bukkit.createInventory(new GUIHolder(GUIType.JOB_MENU), 54, title);

        fillEmptySlots(gui);

        int iconSlot = plugin.getConfigManager().getJobGUIIconSlot();
        gui.setItem(iconSlot, createJobIconItem(job));

        int backSlot = plugin.getConfigManager().getJobGUIBackSlot();
        gui.setItem(backSlot, createBackButton());

        int joinLeaveSlot = plugin.getConfigManager().getJobGUIJoinLeaveSlot();
        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data.hasJob(jobId)) {
            gui.setItem(joinLeaveSlot, createLeaveJobButton());
        } else {
            gui.setItem(joinLeaveSlot, createJoinJobButton());
        }

        List<ItemStack> paymentItems = createPaymentItems(job);
        int[] itemSlots = plugin.getConfigManager().getJobGUIPaymentSlots();

        int startIndex = page * itemSlots.length;
        int endIndex = Math.min(startIndex + itemSlots.length, paymentItems.size());

        for (int i = startIndex; i < endIndex; i++) {
            int slotIndex = i - startIndex;
            if (slotIndex < itemSlots.length) {
                gui.setItem(itemSlots[slotIndex], paymentItems.get(i));
            }
        }

        int prevSlot = plugin.getConfigManager().getJobGUIPreviousPageSlot();
        int nextSlot = plugin.getConfigManager().getJobGUINextPageSlot();

        if (page > 0) {
            gui.setItem(prevSlot, createPreviousPageButton(page));
        }

        if (endIndex < paymentItems.size()) {
            gui.setItem(nextSlot, createNextPageButton(page));
        }

        player.openInventory(gui);
    }

    private ItemStack createInfoItem() {
        ItemStack item = new ItemStack(Material.ENDER_EYE);
        ItemMeta meta = item.getItemMeta();

        String name = plugin.getConfigManager().getConfig().getString("gui.main-gui.info-item.name");
        List<String> lore = plugin.getConfigManager().getConfig().getStringList("gui.main-gui.info-item.lore");

        meta.setDisplayName(ColorUtils.colorize(name));
        meta.setLore(ColorUtils.colorize(lore));

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createCloseButton() {
        String name = plugin.getConfigManager().getConfig().getString("gui.main-gui.close-item.name");
        List<String> lore = plugin.getConfigManager().getConfig().getStringList("gui.main-gui.close-item.lore");
        Material material = Material.valueOf(plugin.getConfigManager().getConfig().getString("gui.main-gui.close-item.material", "BARRIER"));

        return createButton(material, name, lore);
    }

    private ItemStack createBackButton() {
        String name = plugin.getConfigManager().getConfig().getString("gui.job-gui.back-button.name");
        List<String> lore = plugin.getConfigManager().getConfig().getStringList("gui.job-gui.back-button.lore");
        Material material = Material.valueOf(plugin.getConfigManager().getConfig().getString("gui.job-gui.back-button.material", "ARROW"));

        return createButton(material, name, lore);
    }

    private ItemStack createJoinJobButton() {
        String name = plugin.getConfigManager().getConfig().getString("gui.job-gui.join-leave-button.join.name");
        List<String> lore = plugin.getConfigManager().getConfig().getStringList("gui.job-gui.join-leave-button.join.lore");
        Material material = Material.valueOf(plugin.getConfigManager().getConfig().getString("gui.job-gui.join-leave-button.join.material", "LIME_DYE"));

        return createButton(material, name, lore);
    }

    private ItemStack createLeaveJobButton() {
        String name = plugin.getConfigManager().getConfig().getString("gui.job-gui.join-leave-button.leave.name");
        List<String> lore = plugin.getConfigManager().getConfig().getStringList("gui.job-gui.join-leave-button.leave.lore");
        Material material = Material.valueOf(plugin.getConfigManager().getConfig().getString("gui.job-gui.join-leave-button.leave.material", "RED_DYE"));

        return createButton(material, name, lore);
    }

    private ItemStack createPreviousPageButton(int currentPage) {
        String name = plugin.getConfigManager().getConfig().getString("gui.job-gui.previous-page.name");
        List<String> lore = plugin.getConfigManager().getConfig().getStringList("gui.job-gui.previous-page.lore");
        Material material = Material.valueOf(plugin.getConfigManager().getConfig().getString("gui.job-gui.previous-page.material", "ARROW"));

        List<String> processedLore = new ArrayList<>();
        for (String line : lore) {
            processedLore.add(line.replace("{page}", String.valueOf(currentPage)));
        }

        return createButton(material, name, processedLore);
    }

    private ItemStack createNextPageButton(int currentPage) {
        String name = plugin.getConfigManager().getConfig().getString("gui.job-gui.next-page.name");
        List<String> lore = plugin.getConfigManager().getConfig().getStringList("gui.job-gui.next-page.lore");
        Material material = Material.valueOf(plugin.getConfigManager().getConfig().getString("gui.job-gui.next-page.material", "ARROW"));

        List<String> processedLore = new ArrayList<>();
        for (String line : lore) {
            processedLore.add(line.replace("{page}", String.valueOf(currentPage + 2)));
        }

        return createButton(material, name, processedLore);
    }

    private ItemStack createJobItem(Job job, Player player) {
        ItemStack item = new ItemStack(job.getIcon());
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ColorUtils.colorize("&#FFD700" + job.getName()));

            List<String> lore = new ArrayList<>(ColorUtils.colorize(job.getDescription()));

            PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
            if (data.hasJob(job.getId())) {
                lore.add("");
                lore.add(ColorUtils.colorize("&#00FF00✓ Currently Active"));
            }

            meta.setLore(lore);

            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createJobIconItem(Job job) {
        ItemStack item = new ItemStack(job.getIcon());
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ColorUtils.colorize("<gradient:#FFD700:#FFA500>" + job.getName() + "</gradient>"));
            meta.setLore(ColorUtils.colorize(job.getDescription()));

            item.setItemMeta(meta);
        }
        return item;
    }

    private List<ItemStack> createPaymentItems(Job job) {
        List<ItemStack> items = new ArrayList<>();

        for (Map.Entry<Material, Double> entry : job.getBlockPayments().entrySet()) {
            items.add(createPaymentItem(entry.getKey(), entry.getValue(), "Breaking"));
        }

        for (Map.Entry<Material, Double> entry : job.getPlantingPayments().entrySet()) {
            items.add(createPaymentItem(entry.getKey(), entry.getValue(), "Planting"));
        }

        for (Map.Entry<EntityType, Double> entry : job.getEntityPayments().entrySet()) {
            items.add(createEntityPaymentItem(entry.getKey(), entry.getValue()));
        }

        for (Map.Entry<Material, Double> entry : job.getFishingPayments().entrySet()) {
            items.add(createPaymentItem(entry.getKey(), entry.getValue(), "Catching"));
        }

        return items;
    }

    private ItemStack createPaymentItem(Material material, double amount, String action) {
        Material displayMaterial = material;
        if (!material.isItem()) {
            displayMaterial = getSafeMaterial(material);
        }

        ItemStack item = new ItemStack(displayMaterial);
        ItemMeta meta = item.getItemMeta();

        String name = formatName(material.name());
        meta.setDisplayName(ColorUtils.colorize("&#FFFF00" + name));

        List<String> lore = Arrays.asList(
                "",
                "&#FFFFFFAction: &#FFD700" + action,
                "&#FFFFFFPayment: &#00FF00$" + String.format("%.2f", amount),
                ""
        );
        meta.setLore(ColorUtils.colorize(lore));

        item.setItemMeta(meta);
        return item;
    }

    private Material getSafeMaterial(Material material) {
        return switch (material.name()) {
            case "MELON_STEM", "ATTACHED_MELON_STEM" -> Material.MELON_SLICE;
            case "PUMPKIN_STEM", "ATTACHED_PUMPKIN_STEM" -> Material.PUMPKIN;
            case "CARROTS" -> Material.CARROT;
            case "POTATOES" -> Material.POTATO;
            case "BEETROOTS" -> Material.BEETROOT;
            case "WHEAT" -> Material.WHEAT_SEEDS;
            case "SWEET_BERRY_BUSH" -> Material.SWEET_BERRIES;
            case "CAVE_VINES", "CAVE_VINES_PLANT" -> Material.GLOW_BERRIES;
            case "KELP_PLANT" -> Material.KELP;
            case "COCOA" -> Material.COCOA_BEANS;
            default -> Material.PAPER;
        };
    }

    private ItemStack createEntityPaymentItem(EntityType entityType, double amount) {
        Material spawnEgg = getSpawnEggForEntity(entityType);

        ItemStack item = new ItemStack(spawnEgg);
        ItemMeta meta = item.getItemMeta();

        String name = formatName(entityType.name());
        meta.setDisplayName(ColorUtils.colorize("&#FFFF00" + name));

        List<String> lore = Arrays.asList(
                "",
                "&#FFFFFFAction: &#FFD700Killing",
                "&#FFFFFFPayment: &#00FF00$" + String.format("%.2f", amount),
                ""
        );
        meta.setLore(ColorUtils.colorize(lore));

        item.setItemMeta(meta);
        return item;
    }

    private Material getSpawnEggForEntity(EntityType entityType) {
        String spawnEggName = entityType.name() + "_SPAWN_EGG";

        try {
            Material spawnEgg = Material.valueOf(spawnEggName);
            if (spawnEgg.isItem()) {
                return spawnEgg;
            }
        } catch (IllegalArgumentException e) {
            // Spawn egg doesn't exist
        }

        return Material.PIG_SPAWN_EGG;
    }

    private ItemStack createButton(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(ColorUtils.colorize(name));
        meta.setLore(ColorUtils.colorize(lore));

        item.setItemMeta(meta);
        return item;
    }

    private void fillEmptySlots(Inventory gui) {
        Material fillMaterial;
        try {
            fillMaterial = Material.valueOf(plugin.getConfigManager().getFillItemMaterial());
        } catch (IllegalArgumentException e) {
            fillMaterial = Material.BLACK_STAINED_GLASS_PANE;
        }

        ItemStack filler = new ItemStack(fillMaterial);
        ItemMeta meta = filler.getItemMeta();
        meta.setDisplayName(" ");
        filler.setItemMeta(meta);

        for (int i = 0; i < gui.getSize(); i++) {
            gui.setItem(i, filler);
        }
    }

    private String formatName(String name) {
        String[] words = name.toLowerCase().split("_");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return result.toString().trim();
    }

    public int getTotalPages(Job job) {
        List<ItemStack> paymentItems = createPaymentItems(job);
        int[] itemSlots = plugin.getConfigManager().getJobGUIPaymentSlots();
        return (int) Math.ceil((double) paymentItems.size() / itemSlots.length);
    }

    public GUIType getActiveGUI(UUID uuid) {
        return activeGUIs.get(uuid);
    }

    public String getCurrentJob(UUID uuid) {
        return currentJob.get(uuid);
    }

    public int getCurrentPage(UUID uuid) {
        return currentPage.getOrDefault(uuid, 0);
    }

    public void clearPlayer(UUID uuid) {
        activeGUIs.remove(uuid);
        currentJob.remove(uuid);
        currentPage.remove(uuid);
    }

    public static class GUIHolder implements InventoryHolder {
        private final GUIType type;

        public GUIHolder(GUIType type) {
            this.type = type;
        }

        public GUIType getType() {
            return type;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}