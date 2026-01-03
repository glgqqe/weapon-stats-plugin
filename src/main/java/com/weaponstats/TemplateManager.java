package com.weaponstats;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TemplateManager {
    
    private final Plugin plugin;
    private final NamespacedKey templatesKey;
    private final NamespacedKey killsKey;
    private final NamespacedKey damageKey;
    private final NamespacedKey durabilityKey;
    private final NamespacedKey blocksBrokenKey;
    private final NamespacedKey blocksTilledKey;
    private final NamespacedKey flightTimeKey;
    private final NamespacedKey itemsCaughtKey;
    private final NamespacedKey arrowsShotKey;
    private final NamespacedKey jumpsKey;
    private final NamespacedKey armorDamageKey;
    
    public TemplateManager(Plugin plugin) {
        this.plugin = plugin;
        this.templatesKey = new NamespacedKey(plugin, "weapon_templates");
        this.killsKey = new NamespacedKey(plugin, "kills");
        this.damageKey = new NamespacedKey(plugin, "damage");
        this.durabilityKey = new NamespacedKey(plugin, "durability_used");
        this.blocksBrokenKey = new NamespacedKey(plugin, "blocks_broken");
        this.blocksTilledKey = new NamespacedKey(plugin, "blocks_tilled");
        this.flightTimeKey = new NamespacedKey(plugin, "flight_time");
        this.itemsCaughtKey = new NamespacedKey(plugin, "items_caught");
        this.arrowsShotKey = new NamespacedKey(plugin, "arrows_shot");
        this.jumpsKey = new NamespacedKey(plugin, "jumps");
        this.armorDamageKey = new NamespacedKey(plugin, "armor_damage");
    }
    
    /**
     * Получает список активных шаблонов на предмете
     * @return Set<String> типов шаблонов или пустой set если шаблонов нет
     */
    public Set<String> getTemplateTypes(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return new HashSet<>();
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return new HashSet<>();
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String templatesStr = container.get(templatesKey, PersistentDataType.STRING);
        if (templatesStr == null || templatesStr.isEmpty()) {
            return new HashSet<>();
        }
        
        return new HashSet<>(java.util.Arrays.asList(templatesStr.split(",")));
    }
    
    /**
     * Проверяет, имеет ли предмет определенный шаблон
     */
    public boolean hasTemplate(ItemStack item, String templateType) {
        return getTemplateTypes(item).contains(templateType);
    }
    
    /**
     * Проверяет, является ли предмет оружием
     */
    public boolean isWeapon(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        
        Material type = item.getType();
        return type.name().contains("SWORD") || type.name().contains("AXE") || 
               type.name().contains("BOW") || type.name().contains("CROSSBOW") ||
               type.name().contains("TRIDENT") || type.name().contains("HOE") || type.name().contains("MACE");
    }
    
    /**
     * Проверяет, является ли предмет инструментом
     */
    public boolean isTool(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        
        Material type = item.getType();
        return type.name().contains("PICKAXE") || type.name().contains("SHOVEL") || 
               type.name().contains("AXE") || type.name().contains("HOE");
    }
    
    /**
     * Проверяет, является ли предмет броней
     */
    public boolean isArmor(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        
        Material type = item.getType();
        return type.name().contains("HELMET") || type.name().contains("CHESTPLATE") ||
               type.name().contains("LEGGINGS") || type.name().contains("BOOTS") ||
               type == Material.ELYTRA;
    }
    
    /**
     * Проверяет, является ли предмет ботинками
     */
    public boolean isBoots(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        
        Material type = item.getType();
        return type.name().contains("BOOTS");
    }
    
    /**
     * Применяет шаблон к предмету
     */
    public boolean applyTemplate(ItemStack item, String templateType) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        
        // Получаем текущие шаблоны
        Set<String> currentTemplates = getTemplateTypes(item);
        if (currentTemplates.contains(templateType)) {
            return false; // Шаблон уже применен
        }
        
        // Добавляем новый шаблон
        currentTemplates.add(templateType);
        String templatesStr = String.join(",", currentTemplates);
        container.set(templatesKey, PersistentDataType.STRING, templatesStr);
        
        // Инициализируем данные для шаблона
        initializeTemplateData(container, templateType);
        
        // Обновляем описание предмета
        updateItemLore(meta, currentTemplates, item);
        
        item.setItemMeta(meta);
        return true;
    }
    
    private void initializeTemplateData(PersistentDataContainer container, String templateType) {
        switch (templateType) {
            case "kills":
                container.set(killsKey, PersistentDataType.INTEGER, 0);
                break;
            case "damage":
                container.set(damageKey, PersistentDataType.DOUBLE, 0.0);
                break;
            case "durability":
                container.set(durabilityKey, PersistentDataType.INTEGER, 0);
                break;
            case "blocks_broken":
                container.set(blocksBrokenKey, PersistentDataType.INTEGER, 0);
                break;
            case "blocks_tilled":
                container.set(blocksTilledKey, PersistentDataType.INTEGER, 0);
                break;
            case "flight_time":
                container.set(flightTimeKey, PersistentDataType.LONG, 0L);
                break;
            case "items_caught":
                container.set(itemsCaughtKey, PersistentDataType.INTEGER, 0);
                break;
            case "arrows_shot":
                container.set(arrowsShotKey, PersistentDataType.INTEGER, 0);
                break;
            case "jumps":
                container.set(jumpsKey, PersistentDataType.INTEGER, 0);
                break;
            case "armor_damage":
                container.set(armorDamageKey, PersistentDataType.DOUBLE, 0.0);
                break;
        }
    }
    
    private void updateItemLore(ItemMeta meta, Set<String> templates, ItemStack item) {
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }
        
        // Удаляем старые строки статистики
        lore.removeIf(line -> line.contains("Убийств:") || line.contains("Урон:") || 
                            line.contains("Прочность:") || line.contains("Блоков сломано:") ||
                            line.contains("Блоков вспахано:") || line.contains("Время полёта:") ||
                            line.contains("Предметов поймано:") || line.contains("Стрел выпущено:") ||
                            line.contains("Прыжков:") || line.contains("Получено урона:"));
        
        // Добавляем статистику для каждого шаблона
        for (String template : templates) {
            switch (template) {
                case "kills":
                    lore.add(ChatColor.GRAY + "Убийств: " + ChatColor.GREEN + getKills(item));
                    break;
                case "damage":
                    lore.add(ChatColor.GRAY + "Урон: " + ChatColor.GREEN + String.format("%.1f", getDamage(item)));
                    break;
                case "durability":
                    lore.add(ChatColor.GRAY + "Прочность: " + ChatColor.GREEN + getDurabilityUsed(item));
                    break;
                case "blocks_broken":
                    lore.add(ChatColor.GRAY + "Блоков сломано: " + ChatColor.GREEN + getBlocksBroken(item));
                    break;
                case "blocks_tilled":
                    lore.add(ChatColor.GRAY + "Блоков вспахано: " + ChatColor.GREEN + getBlocksTilled(item));
                    break;
                case "flight_time":
                    lore.add(ChatColor.GRAY + "Время полёта: " + ChatColor.GREEN + formatFlightTime(getFlightTime(item)));
                    break;
                case "items_caught":
                    lore.add(ChatColor.GRAY + "Предметов поймано: " + ChatColor.GREEN + getItemsCaught(item));
                    break;
                case "arrows_shot":
                    lore.add(ChatColor.GRAY + "Стрел выпущено: " + ChatColor.GREEN + getArrowsShot(item));
                    break;
                case "jumps":
                    lore.add(ChatColor.GRAY + "Прыжков: " + ChatColor.GREEN + getJumps(item));
                    break;
                case "armor_damage":
                    lore.add(ChatColor.GRAY + "Получено урона: " + ChatColor.GREEN + String.format("%.1f", getArmorDamage(item)));
                    break;
            }
        }
        
        meta.setLore(lore);
    }
    
    private String formatFlightTime(long ticks) {
        long seconds = ticks / 20;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        
        if (hours > 0) {
            return hours + "ч " + (minutes % 60) + "м " + (seconds % 60) + "с";
        } else if (minutes > 0) {
            return minutes + "м " + (seconds % 60) + "с";
        } else {
            return seconds + "с";
        }
    }
    
    // Геттеры для статистики
    public int getKills(ItemStack item) {
        if (!hasTemplate(item, "kills")) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return meta.getPersistentDataContainer().getOrDefault(killsKey, PersistentDataType.INTEGER, 0);
    }
    
    public double getDamage(ItemStack item) {
        if (!hasTemplate(item, "damage")) return 0.0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0.0;
        return meta.getPersistentDataContainer().getOrDefault(damageKey, PersistentDataType.DOUBLE, 0.0);
    }
    
    public int getDurabilityUsed(ItemStack item) {
        if (!hasTemplate(item, "durability")) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return meta.getPersistentDataContainer().getOrDefault(durabilityKey, PersistentDataType.INTEGER, 0);
    }
    
    public int getBlocksBroken(ItemStack item) {
        if (!hasTemplate(item, "blocks_broken")) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return meta.getPersistentDataContainer().getOrDefault(blocksBrokenKey, PersistentDataType.INTEGER, 0);
    }
    
    public int getBlocksTilled(ItemStack item) {
        if (!hasTemplate(item, "blocks_tilled")) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return meta.getPersistentDataContainer().getOrDefault(blocksTilledKey, PersistentDataType.INTEGER, 0);
    }
    
    public long getFlightTime(ItemStack item) {
        if (!hasTemplate(item, "flight_time")) return 0L;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0L;
        return meta.getPersistentDataContainer().getOrDefault(flightTimeKey, PersistentDataType.LONG, 0L);
    }
    
    public int getItemsCaught(ItemStack item) {
        if (!hasTemplate(item, "items_caught")) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return meta.getPersistentDataContainer().getOrDefault(itemsCaughtKey, PersistentDataType.INTEGER, 0);
    }
    
    public int getArrowsShot(ItemStack item) {
        if (!hasTemplate(item, "arrows_shot")) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return meta.getPersistentDataContainer().getOrDefault(arrowsShotKey, PersistentDataType.INTEGER, 0);
    }
    
    public int getJumps(ItemStack item) {
        if (!hasTemplate(item, "jumps")) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        return meta.getPersistentDataContainer().getOrDefault(jumpsKey, PersistentDataType.INTEGER, 0);
    }
    
    public double getArmorDamage(ItemStack item) {
        if (!hasTemplate(item, "armor_damage")) return 0.0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0.0;
        return meta.getPersistentDataContainer().getOrDefault(armorDamageKey, PersistentDataType.DOUBLE, 0.0);
    }
    
    // Методы для обновления статистики
    public void incrementKills(ItemStack item) {
        if (!hasTemplate(item, "kills")) return;
        updateStatInt(item, killsKey, getKills(item) + 1);
    }
    
    public void addDamage(ItemStack item, double damage) {
        if (!hasTemplate(item, "damage")) return;
        updateStatDouble(item, damageKey, getDamage(item) + damage);
    }
    
    public void addDurabilityUsed(ItemStack item, int amount) {
        if (!hasTemplate(item, "durability")) return;
        updateStatInt(item, durabilityKey, getDurabilityUsed(item) + amount);
    }
    
    public void incrementBlocksBroken(ItemStack item) {
        if (!hasTemplate(item, "blocks_broken")) return;
        updateStatInt(item, blocksBrokenKey, getBlocksBroken(item) + 1);
    }
    
    public void incrementBlocksTilled(ItemStack item) {
        if (!hasTemplate(item, "blocks_tilled")) return;
        updateStatInt(item, blocksTilledKey, getBlocksTilled(item) + 1);
    }
    
    public void addFlightTime(ItemStack item, long ticks) {
        if (!hasTemplate(item, "flight_time")) return;
        updateStatLong(item, flightTimeKey, getFlightTime(item) + ticks);
    }
    
    public void incrementItemsCaught(ItemStack item) {
        if (!hasTemplate(item, "items_caught")) return;
        updateStatInt(item, itemsCaughtKey, getItemsCaught(item) + 1);
    }
    
    public void incrementArrowsShot(ItemStack item) {
        if (!hasTemplate(item, "arrows_shot")) return;
        updateStatInt(item, arrowsShotKey, getArrowsShot(item) + 1);
    }
    
    public void incrementJumps(ItemStack item) {
        if (!hasTemplate(item, "jumps")) return;
        updateStatInt(item, jumpsKey, getJumps(item) + 1);
    }
    
    public void addArmorDamage(ItemStack item, double damage) {
        if (!hasTemplate(item, "armor_damage")) return;
        updateStatDouble(item, armorDamageKey, getArmorDamage(item) + damage);
    }
    
    private void updateStatInt(ItemStack item, NamespacedKey key, int value) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(key, PersistentDataType.INTEGER, value);
        
        // Обновляем lore
        updateItemLore(meta, getTemplateTypes(item), item);
        item.setItemMeta(meta);
    }
    
    private void updateStatDouble(ItemStack item, NamespacedKey key, double value) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(key, PersistentDataType.DOUBLE, value);
        
        // Обновляем lore
        updateItemLore(meta, getTemplateTypes(item), item);
        item.setItemMeta(meta);
    }
    
    private void updateStatLong(ItemStack item, NamespacedKey key, long value) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(key, PersistentDataType.LONG, value);
        
        // Обновляем lore
        updateItemLore(meta, getTemplateTypes(item), item);
        item.setItemMeta(meta);
    }
    
    // Устаревшие методы для обратной совместимости
    @Deprecated
    public String getTemplateType(ItemStack item) {
        Set<String> templates = getTemplateTypes(item);
        return templates.isEmpty() ? null : templates.iterator().next();
    }
    
    @Deprecated
    public boolean hasKillsTemplate(ItemStack item) {
        return hasTemplate(item, "kills");
    }
    
    @Deprecated
    public boolean hasDamageTemplate(ItemStack item) {
        return hasTemplate(item, "damage");
    }
    
    @Deprecated
    public boolean applyKillsTemplate(ItemStack item) {
        return applyTemplate(item, "kills");
    }
    
    @Deprecated
    public boolean applyDamageTemplate(ItemStack item) {
        return applyTemplate(item, "damage");
    }
    
    public NamespacedKey getKillsKey() {
        return killsKey;
    }
    
    public NamespacedKey getDamageKey() {
        return damageKey;
    }
    
    public NamespacedKey getDurabilityKey() {
        return durabilityKey;
    }
    
    public NamespacedKey getBlocksBrokenKey() {
        return blocksBrokenKey;
    }
    
    public NamespacedKey getBlocksTilledKey() {
        return blocksTilledKey;
    }
    
    public NamespacedKey getFlightTimeKey() {
        return flightTimeKey;
    }
    
    public NamespacedKey getItemsCaughtKey() {
        return itemsCaughtKey;
    }
    
    public NamespacedKey getArrowsShotKey() {
        return arrowsShotKey;
    }
    
    public NamespacedKey getJumpsKey() {
        return jumpsKey;
    }
    
    public NamespacedKey getArmorDamageKey() {
        return armorDamageKey;
    }
}
