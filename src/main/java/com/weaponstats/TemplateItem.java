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
import java.util.List;
import java.lang.reflect.Method;

public class TemplateItem {
    
    private final Plugin plugin;
    private final NamespacedKey templateItemKey;
    private final boolean itemsAdderEnabled;
    private Class<?> customStackClass;
    private Method getInstanceMethod;
    private Method byItemStackMethod;
    private Method getNamespacedIdMethod;
    private Method isCustomItemMethod;
    
    public TemplateItem(Plugin plugin) {
        this.plugin = plugin;
        this.templateItemKey = new NamespacedKey(plugin, "template_item_type");
        
        // Проверяем, установлен ли ItemsAdder и загружаем его API через рефлексию
        this.itemsAdderEnabled = plugin.getServer().getPluginManager().getPlugin("ItemsAdder") != null;
        if (itemsAdderEnabled) {
            try {
                customStackClass = Class.forName("dev.lone.itemsadder.api.CustomStack");
                getInstanceMethod = customStackClass.getMethod("getInstance", String.class);
                byItemStackMethod = customStackClass.getMethod("byItemStack", ItemStack.class);
                getNamespacedIdMethod = customStackClass.getMethod("getNamespacedID");
                isCustomItemMethod = customStackClass.getMethod("isCustomItem", ItemStack.class);
            } catch (Exception e) {
                plugin.getLogger().warning("Не удалось загрузить ItemsAdder API: " + e.getMessage());
            }
        }
    }
    
    /**
     * Создает ItemStack шаблона, используя ItemsAdder если доступен, иначе обычную бумагу
     * @param itemsAdderId ID предмета в формате "namespace:id" (например, "weaponstats:template_kills")
     */
    private ItemStack createTemplateBase(String itemsAdderId) {
        if (itemsAdderEnabled && customStackClass != null && getInstanceMethod != null) {
            try {
                Object customStack = getInstanceMethod.invoke(null, itemsAdderId);
                if (customStack != null) {
                    Method getItemStackMethod = customStackClass.getMethod("getItemStack");
                    ItemStack item = (ItemStack) getItemStackMethod.invoke(customStack);
                    if (item != null) {
                        return item;
                    }
                }
            } catch (Exception e) {
                plugin.getLogger().fine("Не удалось создать ItemsAdder предмет " + itemsAdderId + ": " + e.getMessage());
            }
        }
        // Fallback на обычную бумагу, если ItemsAdder не доступен или предмет не найден
        return new ItemStack(Material.PAPER);
    }
    
    /**
     * Получает ItemsAdder ID предмета через рефлексию
     * @return ID в формате "namespace:id" или null
     */
    private String getItemsAdderId(ItemStack item) {
        if (!itemsAdderEnabled || item == null) {
            return null;
        }
        
        if (byItemStackMethod != null && getNamespacedIdMethod != null) {
            try {
                Object customStack = byItemStackMethod.invoke(null, item);
                if (customStack != null) {
                    Object id = getNamespacedIdMethod.invoke(customStack);
                    if (id != null) {
                        return id.toString();
                    }
                }
            } catch (Exception e) {
                // Игнорируем ошибки, но логируем для отладки
                plugin.getLogger().fine("Ошибка при получении ItemsAdder ID: " + e.getMessage());
            }
        }
        
        return null;
    }
    
    /**
     * Создает шаблон для отслеживания убийств
     */
    public ItemStack createKillsTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_kills");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Убийства");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Оружию");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "kills");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания урона
     */
    public ItemStack createDamageTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_damage");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Урон");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Оружию");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "damage");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания потраченной прочности
     */
    public ItemStack createDurabilityTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_durability");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Прочность");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Инструментам и броне");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "durability");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания сломанных блоков
     */
    public ItemStack createBlocksBrokenTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_blocks_broken");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Сломанные блоки");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Киркам, лопатам и топорам");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "blocks_broken");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания вспаханных блоков
     */
    public ItemStack createBlocksTilledTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_blocks_tilled");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Вспаханные блоки");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Мотыгам");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "blocks_tilled");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания времени полёта
     */
    public ItemStack createFlightTimeTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_flight_time");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Время полёта");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Элитрам");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "flight_time");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания пойманных предметов
     */
    public ItemStack createItemsCaughtTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_items_caught");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Пойманные предметы");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Удочкам");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "items_caught");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания выпущенных стрел
     */
    public ItemStack createArrowsShotTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_arrows_shot");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Выпущенные стрелы");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Лукам и арбалетам");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "arrows_shot");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания прыжков
     */
    public ItemStack createJumpsTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_jumps");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Прыжки");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Ботинкам");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "jumps");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Создает шаблон для отслеживания полученного урона броней
     */
    public ItemStack createArmorDamageTemplate() {
        ItemStack template = createTemplateBase("weaponstats:template_armor_damage");
        ItemMeta meta = template.getItemMeta();
        if (meta == null) {
            return template;
        }
        
        meta.setDisplayName(ChatColor.GOLD + "Счётчик: Полученный урон");
        
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Применяется к");
        lore.add(ChatColor.GRAY + "  • Броне");
        
        meta.setLore(lore);
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(templateItemKey, PersistentDataType.STRING, "armor_damage");
        
        template.setItemMeta(meta);
        return template;
    }
    
    /**
     * Проверяет, является ли предмет шаблоном убийств
     */
    public boolean isKillsTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_kills".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "kills".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном урона
     */
    public boolean isDamageTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_damage".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "damage".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном прочности
     */
    public boolean isDurabilityTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_durability".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "durability".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном сломанных блоков
     */
    public boolean isBlocksBrokenTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_blocks_broken".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "blocks_broken".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном вспаханных блоков
     */
    public boolean isBlocksTilledTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_blocks_tilled".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "blocks_tilled".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном времени полёта
     */
    public boolean isFlightTimeTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_flight_time".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "flight_time".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном пойманных предметов
     */
    public boolean isItemsCaughtTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_items_caught".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "items_caught".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном выпущенных стрел
     */
    public boolean isArrowsShotTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_arrows_shot".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "arrows_shot".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном прыжков
     */
    public boolean isJumpsTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_jumps".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "jumps".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет шаблоном полученного урона
     */
    public boolean isArmorDamageTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        // Проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if ("weaponstats:template_armor_damage".equals(itemsAdderId)) {
                return true;
            }
        }
        // Fallback на проверку через метаданные
        if (item.getType() != Material.PAPER) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        return "armor_damage".equals(type);
    }
    
    /**
     * Проверяет, является ли предмет любым шаблоном
     */
    public boolean isTemplate(ItemStack item) {
        if (item == null) {
            return false;
        }
        
        // Сначала проверяем ItemsAdder ID (это работает даже без метаданных)
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if (itemsAdderId != null && itemsAdderId.startsWith("weaponstats:template_")) {
                // Автоматически добавляем метаданные для совместимости
                String templateType = itemsAdderId.substring(21);
                ensureTemplateMetadata(item, templateType);
                return true;
            }
        }
        
        // Fallback на проверку через метаданные
        return isKillsTemplate(item) || isDamageTemplate(item) || isDurabilityTemplate(item) ||
               isBlocksBrokenTemplate(item) || isBlocksTilledTemplate(item) || isFlightTimeTemplate(item) ||
               isItemsCaughtTemplate(item) || isArrowsShotTemplate(item) || isJumpsTemplate(item) ||
               isArmorDamageTemplate(item);
    }
    
    /**
     * Получает тип шаблона
     */
    public String getTemplateType(ItemStack item) {
        if (item == null) {
            return null;
        }
        
        // Сначала проверяем ItemsAdder ID
        if (itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if (itemsAdderId != null && itemsAdderId.startsWith("weaponstats:template_")) {
                String templateType = itemsAdderId.substring(21); // Убираем префикс "weaponstats:template_"
                // Автоматически добавляем метаданные, если их нет (для совместимости)
                ensureTemplateMetadata(item, templateType);
                return templateType;
            }
        }
        
        // Fallback на проверку через метаданные
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String type = container.get(templateItemKey, PersistentDataType.STRING);
        
        // Если метаданных нет, но это ItemsAdder предмет, пытаемся определить тип по ItemsAdder ID
        if (type == null && itemsAdderEnabled) {
            String itemsAdderId = getItemsAdderId(item);
            if (itemsAdderId != null && itemsAdderId.startsWith("weaponstats:template_")) {
                type = itemsAdderId.substring(21);
                ensureTemplateMetadata(item, type);
                return type;
            }
        }
        
        return type;
    }
    
    /**
     * Убеждается, что у предмета есть метаданные шаблона
     */
    private void ensureTemplateMetadata(ItemStack item, String templateType) {
        if (item == null || templateType == null) {
            return;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        
        PersistentDataContainer container = meta.getPersistentDataContainer();
        String existingType = container.get(templateItemKey, PersistentDataType.STRING);
        
        // Добавляем метаданные только если их еще нет
        if (existingType == null) {
            container.set(templateItemKey, PersistentDataType.STRING, templateType);
            item.setItemMeta(meta);
        }
    }
}
