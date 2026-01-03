package com.weaponstats;

import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrowableProjectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.ChatColor;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.bukkit.metadata.FixedMetadataValue;

public class StatsListener implements Listener {
    
    private final Plugin plugin;
    private final TemplateManager templateManager;
    private final TemplateItem templateItem;
    
    public StatsListener(Plugin plugin, TemplateManager templateManager, TemplateItem templateItem) {
        this.plugin = plugin;
        this.templateManager = templateManager;
        this.templateItem = templateItem;
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        // Сохраняем информацию об оружии, из которого был выпущен снаряд
        if (!(event.getEntity().getShooter() instanceof Player)) {
            return;
        }
        
        Player shooter = (Player) event.getEntity().getShooter();
        Projectile projectile = event.getEntity();
        
        // Для трезубца проверяем весь инвентарь, так как он может быть не в руках
        ItemStack weapon = null;
        
        // Сначала проверяем руки
        ItemStack mainHand = shooter.getInventory().getItemInMainHand();
        ItemStack offHand = shooter.getInventory().getItemInOffHand();
        
        if (templateManager.isWeapon(mainHand) && 
            (mainHand.getType() == Material.BOW || mainHand.getType() == Material.CROSSBOW || 
             mainHand.getType() == Material.TRIDENT || mainHand.getType() == Material.MACE)) {
            weapon = mainHand;
        } else if (templateManager.isWeapon(offHand) && 
                   (offHand.getType() == Material.BOW || offHand.getType() == Material.CROSSBOW || 
                    offHand.getType() == Material.TRIDENT || offHand.getType() == Material.MACE)) {
            weapon = offHand;
        }
        
        // Если не нашли в руках и это трезубец или mace, проверяем весь инвентарь
        if (weapon == null) {
            Material weaponType = null;
            if (projectile instanceof Trident) {
                weaponType = Material.TRIDENT;
            } else if (projectile instanceof ThrowableProjectile) {
                ThrowableProjectile throwable = (ThrowableProjectile) projectile;
                if (throwable.getItem() != null && throwable.getItem().getType() == Material.MACE) {
                    weaponType = Material.MACE;
                }
            }
            
            if (weaponType != null) {
                for (ItemStack item : shooter.getInventory().getContents()) {
                    if (item != null && item.getType() == weaponType && templateManager.isWeapon(item)) {
                        String templateType = templateManager.getTemplateTypes(item).iterator().next();
                        if (templateType != null) {
                            weapon = item;
                            break;
                        }
                    }
                }
            }
        }
        
        if (weapon != null) {
            // Сохраняем тип шаблона и стрелка в метаданных снаряда
            String templateType = templateManager.getTemplateTypes(weapon).iterator().next();
            if (templateType != null) {
                projectile.setMetadata("weapon_template", new FixedMetadataValue(plugin, templateType));
                projectile.setMetadata("shooter_uuid", new FixedMetadataValue(plugin, shooter.getUniqueId().toString()));
            }
        }
    }
    
    private ItemStack findWeaponWithTemplate(Player player, String templateType) {
        if (templateType == null) {
            return null;
        }
        
        // Сначала проверяем оружие в обеих руках (приоритет)
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();
        
        if (mainHand != null && templateManager.isWeapon(mainHand)) {
            if (templateManager.hasTemplate(mainHand, templateType)) {
                return mainHand;
            }
        }
        
        if (offHand != null && templateManager.isWeapon(offHand)) {
            if (templateManager.hasTemplate(offHand, templateType)) {
                return offHand;
            }
        }
        
        // Если не нашли в руках, проверяем весь инвентарь
        // Для трезубца особенно важно проверять весь инвентарь, так как он может быть брошен
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && templateManager.isWeapon(item)) {
                if (templateManager.hasTemplate(item, templateType)) {
                    return item;
                }
            }
        }
        
        return null;
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent event) {
        // Проверяем, что убита сущность является игроком
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        
        // Проверяем, был ли убит игроком
        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            // Проверяем, не была ли смерть от стрелы или трезубца
            if (event.getEntity().getLastDamageCause() instanceof EntityDamageByEntityEvent) {
                EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent) event.getEntity().getLastDamageCause();
                Projectile projectile = null;
                if (damageEvent.getDamager() instanceof Arrow) {
                    projectile = (Arrow) damageEvent.getDamager();
                } else if (damageEvent.getDamager() instanceof Trident) {
                    projectile = (Trident) damageEvent.getDamager();
                } else if (damageEvent.getDamager() instanceof org.bukkit.entity.ThrowableProjectile) {
                    org.bukkit.entity.ThrowableProjectile throwable = (org.bukkit.entity.ThrowableProjectile) damageEvent.getDamager();
                    if (throwable.getItem().getType() == Material.MACE) {
                        projectile = throwable;
                    }
                }
                
                if (projectile != null && projectile.getShooter() instanceof Player) {
                    Player projectileShooter = (Player) projectile.getShooter();
                    // Получаем тип шаблона из метаданных снаряда и находим оружие
                    if (projectile.hasMetadata("weapon_template")) {
                        String templateType = projectile.getMetadata("weapon_template").get(0).asString();
                        ItemStack weapon = findWeaponWithTemplate(projectileShooter, templateType);
                        if (weapon != null && "kills".equals(templateType)) {
                            templateManager.incrementKills(weapon);
                        }
                    }
                }
            }
            return;
        }
        
        // Проверяем оружие в обеих руках
        ItemStack mainHand = killer.getInventory().getItemInMainHand();
        ItemStack offHand = killer.getInventory().getItemInOffHand();
        
        // Проверяем, есть ли на оружии шаблон отслеживания убийств
        if (templateManager.hasTemplate(mainHand, "kills")) {
            templateManager.incrementKills(mainHand);
        } else if (templateManager.hasTemplate(offHand, "kills")) {
            templateManager.incrementKills(offHand);
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        Player attacker = null;
        ItemStack weapon = null;
        
        // Проверяем, что урон нанесен игроком или снарядом (стрела/трезубец) от игрока
        if (event.getDamager() instanceof Player) {
            attacker = (Player) event.getDamager();
            weapon = attacker.getInventory().getItemInMainHand();
        } else if (event.getDamager() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getDamager();
            if (arrow.getShooter() instanceof Player) {
                attacker = (Player) arrow.getShooter();
                // Получаем тип шаблона из метаданных стрелы и находим оружие
                if (arrow.hasMetadata("weapon_template")) {
                    String templateType = arrow.getMetadata("weapon_template").get(0).asString();
                    weapon = findWeaponWithTemplate(attacker, templateType);
                }
            }
        } else if (event.getDamager() instanceof Trident) {
            Trident trident = (Trident) event.getDamager();
            if (trident.getShooter() instanceof Player) {
                final Player thrower = (Player) trident.getShooter();
                final double throwDamage = event.getFinalDamage();
                final Material weaponType = Material.TRIDENT;
                
                // Для трезубца используем отложенную задачу, так как трезубец возвращается в инвентарь после попадания
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Ищем любое метательное оружие с шаблоном урона в инвентаре игрока
                        ItemStack thrownWeapon = null;
                        for (ItemStack item : thrower.getInventory().getContents()) {
                            if (item != null && item.getType() == weaponType) {
                                if (templateManager.hasTemplate(item, "damage")) {
                                    thrownWeapon = item;
                                    break;
                                }
                            }
                        }
                        
                        if (thrownWeapon != null) {
                            templateManager.addDamage(thrownWeapon, throwDamage);
                        }
                    }
                }.runTaskLater(plugin, 2L); // Задержка в 2 тика, чтобы оружие успело вернуться в инвентарь
                return; // Выходим, так как обработка будет выполнена в задаче
            }
        } else if (event.getDamager() instanceof org.bukkit.entity.ThrowableProjectile) {
            org.bukkit.entity.ThrowableProjectile throwable = (org.bukkit.entity.ThrowableProjectile) event.getDamager();
            if (throwable.getItem().getType() == Material.MACE && throwable.getShooter() instanceof Player) {
                final Player thrower = (Player) throwable.getShooter();
                final double throwDamage = event.getFinalDamage();
                final Material weaponType = Material.MACE;
                
                // Для mace используем отложенную задачу, так как mace возвращается в инвентарь после попадания
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Ищем любое метательное оружие с шаблоном урона в инвентаре игрока
                        ItemStack thrownWeapon = null;
                        for (ItemStack item : thrower.getInventory().getContents()) {
                            if (item != null && item.getType() == weaponType) {
                                if (templateManager.hasTemplate(item, "damage")) {
                                    thrownWeapon = item;
                                    break;
                                }
                            }
                        }
                        
                        if (thrownWeapon != null) {
                            templateManager.addDamage(thrownWeapon, throwDamage);
                        }
                    }
                }.runTaskLater(plugin, 2L); // Задержка в 2 тика, чтобы оружие успело вернуться в инвентарь
                return; // Выходим, так как обработка будет выполнена в задаче
            }
        }
        
        if (attacker == null || weapon == null) {
            return;
        }
        
        // Проверяем, есть ли на оружии шаблон отслеживания урона
        if (templateManager.hasTemplate(weapon, "damage")) {
            double damage = event.getFinalDamage();
            templateManager.addDamage(weapon, damage);
        }
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        // Проверяем, что это клик в инвентаре игрока
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        
        // Проверяем пермишн на использование шаблонов
        if (!player.hasPermission("weaponstats.use.template")) {
            return;
        }
        
        // Получаем предметы из курсора и слота
        ItemStack cursor = event.getCursor();
        ItemStack clicked = event.getCurrentItem();
        
        // Проверяем, что курсор содержит шаблон
        if (cursor == null || cursor.getType() == Material.AIR || !templateItem.isTemplate(cursor)) {
            return;
        }
        
        // Проверяем, что кликнули по подходящему предмету
        if (clicked == null || clicked.getType() == Material.AIR) {
            return;
        }
        
        // Получаем тип шаблона на курсоре
        String templateType = templateItem.getTemplateType(cursor);
        if (templateType == null) {
            return;
        }
        
        // Проверяем совместимость шаблона с предметом
        if (!isTemplateCompatibleWithItem(templateType, clicked)) {
            player.sendMessage(ChatColor.RED + "Этот шаблон нельзя применить к этому типу предмета!");
            event.setCancelled(true);
            return;
        }
        
        // Проверяем, не наложен ли уже этот шаблон
        if (templateManager.hasTemplate(clicked, templateType)) {
            player.sendMessage(ChatColor.RED + "На этот предмет уже наложен этот шаблон!");
            event.setCancelled(true);
            return;
        }
        
        // Проверяем количество шаблонов (максимум 3)
        int templateCount = templateManager.getTemplateTypes(clicked).size();
        if (templateCount >= 3) {
            player.sendMessage(ChatColor.RED + "На этот предмет уже наложено максимальное количество шаблонов (3)!");
            event.setCancelled(true);
            return;
        }
        
        // Получаем сообщение об успехе
        String successMessage = getSuccessMessage(templateType);
        
        // Клонируем предмет, чтобы не изменять оригинал до применения
        ItemStack itemToModify = clicked.clone();
        
        // Применяем шаблон к предмету
        boolean applied = templateManager.applyTemplate(itemToModify, templateType);
        if (applied) {
            player.sendMessage(successMessage);
            
            // Уменьшаем количество шаблонов на курсоре на 1
            ItemStack newCursor = cursor.clone();
            if (newCursor.getAmount() > 1) {
                newCursor.setAmount(newCursor.getAmount() - 1);
                event.setCursor(newCursor);
            } else {
                event.setCursor(new ItemStack(Material.AIR));
            }
            
            // Обновляем предмет в инвентаре сразу
            event.setCurrentItem(itemToModify);
            
            // Также обновляем предмет в слоте напрямую для надежности
            if (event.getSlot() >= 0) {
                if (event.getSlot() < player.getInventory().getSize()) {
                    // Это слот инвентаря игрока
                    player.getInventory().setItem(event.getSlot(), itemToModify);
                } else if (event.getView().getTopInventory() != null) {
                    // Это слот верхнего инвентаря
                    int topSlot = event.getSlot() - player.getInventory().getSize();
                    if (topSlot >= 0 && topSlot < event.getView().getTopInventory().getSize()) {
                        event.getView().getTopInventory().setItem(topSlot, itemToModify);
                    }
                }
            }
            
            // Дополнительное обновление через отложенную задачу для надежности
            final ItemStack finalItem = itemToModify.clone();
            final int finalSlot = event.getSlot();
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (finalSlot >= 0 && finalSlot < player.getInventory().getSize()) {
                        ItemStack currentItem = player.getInventory().getItem(finalSlot);
                        // Проверяем, что это тот же предмет (по типу)
                        if (currentItem != null && currentItem.getType() == finalItem.getType()) {
                            player.getInventory().setItem(finalSlot, finalItem);
                        }
                    }
                }
            }.runTask(plugin);
            
            event.setCancelled(true);
        } else {
            player.sendMessage(ChatColor.RED + "Не удалось применить шаблон!");
            event.setCancelled(true);
        }
    }
    
    private boolean isTemplateCompatibleWithItem(String templateType, ItemStack item) {
        switch (templateType) {
            case "kills":
            case "damage":
                // Можно накладывать только на оружие, но не на инструменты (кроме топора, который считается и оружием)
                if (!templateManager.isWeapon(item)) {
                    return false;
                }
                // Проверяем, что это не инструмент (кроме топора)
                Material type = item.getType();
                if (type.name().contains("PICKAXE") || type.name().contains("SHOVEL") || 
                    type.name().contains("HOE")) {
                    return false; // Нельзя накладывать на кирку, лопату, мотыгу
                }
                // Топор разрешен, так как он считается и оружием
                return true;
            case "durability":
                return templateManager.isTool(item) || templateManager.isArmor(item);
            case "blocks_broken":
                return templateManager.isTool(item) && (item.getType().name().contains("PICKAXE") || 
                       item.getType().name().contains("SHOVEL") || item.getType().name().contains("AXE"));
            case "blocks_tilled":
                return item.getType().name().contains("HOE");
            case "flight_time":
                return item.getType() == Material.ELYTRA;
            case "items_caught":
                return item.getType() == Material.FISHING_ROD;
            case "arrows_shot":
                return item.getType() == Material.BOW || item.getType() == Material.CROSSBOW;
            case "jumps":
                return templateManager.isBoots(item);
            case "armor_damage":
                // Можно накладывать на броню, но не на элитры
                if (item.getType() == Material.ELYTRA) {
                    return false;
                }
                return templateManager.isArmor(item);
            default:
                return false;
        }
    }
    
    private String getSuccessMessage(String templateType) {
        switch (templateType) {
            case "kills": return ChatColor.GREEN + "Шаблон отслеживания убийств применен!";
            case "damage": return ChatColor.GREEN + "Шаблон отслеживания урона применен!";
            case "durability": return ChatColor.GREEN + "Шаблон отслеживания прочности применен!";
            case "blocks_broken": return ChatColor.GREEN + "Шаблон отслеживания сломанных блоков применен!";
            case "blocks_tilled": return ChatColor.GREEN + "Шаблон отслеживания вспаханных блоков применен!";
            case "flight_time": return ChatColor.GREEN + "Шаблон отслеживания времени полёта применен!";
            case "items_caught": return ChatColor.GREEN + "Шаблон отслеживания пойманных предметов применен!";
            case "arrows_shot": return ChatColor.GREEN + "Шаблон отслеживания выпущенных стрел применен!";
            case "jumps": return ChatColor.GREEN + "Шаблон отслеживания прыжков применен!";
            case "armor_damage": return ChatColor.GREEN + "Шаблон отслеживания полученного урона применен!";
            default: return ChatColor.GREEN + "Шаблон применен!";
        }
    }
    
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerItemDamage(PlayerItemDamageEvent event) {
        ItemStack item = event.getItem();
        if (templateManager.hasTemplate(item, "durability")) {
            // Добавляем количество потерянной прочности
            templateManager.addDurabilityUsed(item, event.getDamage());
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClickForRepair(InventoryClickEvent event) {
        // Отслеживаем починку через наковальню
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        if (event.getView().getType() != org.bukkit.event.inventory.InventoryType.ANVIL) {
            return;
        }
        
        // Проверяем результат починки (слот 2 в наковальне)
        if (event.getSlot() == 2 && event.getCurrentItem() != null) {
            ItemStack result = event.getCurrentItem();
            if (templateManager.hasTemplate(result, "durability")) {
                // Получаем оригинальный предмет (слот 0)
                ItemStack original = event.getView().getItem(0);
                if (original != null && original.getType() == result.getType()) {
                    // Вычисляем восстановленную прочность
                    int originalDurability = original.getType().getMaxDurability() - original.getDurability();
                    int resultDurability = result.getType().getMaxDurability() - result.getDurability();
                    int repaired = resultDurability - originalDurability;
                    
                    if (repaired > 0) {
                        // Вычитаем восстановленную прочность из общего счёта
                        templateManager.addDurabilityUsed(result, -repaired);
                    }
                }
            }
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        
        if (templateManager.hasTemplate(tool, "blocks_broken")) {
            templateManager.incrementBlocksBroken(tool);
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        
        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        
        if (tool.getType().name().contains("HOE") && templateManager.hasTemplate(tool, "blocks_tilled")) {
            // Проверяем, что блок можно вспахать
            org.bukkit.block.Block block = event.getClickedBlock();
            if (block != null && (block.getType() == Material.GRASS_BLOCK || 
                block.getType() == Material.DIRT || block.getType() == Material.COARSE_DIRT)) {
                // Отложенная проверка, чтобы убедиться, что блок действительно был вспахан
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    if (block.getType() == Material.FARMLAND) {
                        templateManager.incrementBlocksTilled(tool);
                    }
                }, 1L);
            }
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityToggleGlide(EntityToggleGlideEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getEntity();
        
        if (event.isGliding()) {
            // Начало полёта - сохраняем время и элитру
            ItemStack chestplate = player.getInventory().getChestplate();
            if (chestplate != null && chestplate.getType() == Material.ELYTRA && 
                templateManager.hasTemplate(chestplate, "flight_time")) {
                player.setMetadata("flight_start_time", new FixedMetadataValue(plugin, System.currentTimeMillis()));
                // Сохраняем ссылку на элитру через метаданные для надежности
                player.setMetadata("flight_elytra_slot", new FixedMetadataValue(plugin, 38)); // 38 - слот нагрудника
            }
        } else {
            // Конец полёта - добавляем время
            if (player.hasMetadata("flight_start_time")) {
                long startTime = player.getMetadata("flight_start_time").get(0).asLong();
                long flightTime = System.currentTimeMillis() - startTime;
                long ticks = flightTime / 50; // Конвертируем в тики
                
                // Проверяем элитру в броне (может быть снята во время полёта)
                ItemStack chestplate = player.getInventory().getChestplate();
                if (chestplate != null && chestplate.getType() == Material.ELYTRA && 
                    templateManager.hasTemplate(chestplate, "flight_time")) {
                    templateManager.addFlightTime(chestplate, ticks);
                } else {
                    // Если элитра была снята, проверяем все слоты инвентаря
                    for (ItemStack item : player.getInventory().getContents()) {
                        if (item != null && item.getType() == Material.ELYTRA && 
                            templateManager.hasTemplate(item, "flight_time")) {
                            templateManager.addFlightTime(item, ticks);
                            break;
                        }
                    }
                }
                
                player.removeMetadata("flight_start_time", plugin);
                if (player.hasMetadata("flight_elytra_slot")) {
                    player.removeMetadata("flight_elytra_slot", plugin);
                }
            }
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerFish(PlayerFishEvent event) {
        // Учитываем все пойманные предметы: рыбу и сущности (CAUGHT_FISH включает все пойманные предметы)
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH || 
            event.getState() == PlayerFishEvent.State.CAUGHT_ENTITY) {
            
            Player player = event.getPlayer();
            ItemStack fishingRod = player.getInventory().getItemInMainHand();
            
            if (fishingRod != null && fishingRod.getType() == Material.FISHING_ROD && 
                templateManager.hasTemplate(fishingRod, "items_caught")) {
                // Клонируем удочку для обновления
                ItemStack updatedRod = fishingRod.clone();
                templateManager.incrementItemsCaught(updatedRod);
                
                // Обновляем удочку в инвентаре
                player.getInventory().setItemInMainHand(updatedRod);
            }
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onProjectileLaunchForBow(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player)) {
            return;
        }
        
        Player shooter = (Player) event.getEntity().getShooter();
        Projectile projectile = event.getEntity();
        
        if (projectile instanceof Arrow) {
            // Проверяем лук в руках
            ItemStack mainHand = shooter.getInventory().getItemInMainHand();
            ItemStack offHand = shooter.getInventory().getItemInOffHand();
            
            if ((mainHand.getType() == Material.BOW || mainHand.getType() == Material.CROSSBOW) && 
                templateManager.hasTemplate(mainHand, "arrows_shot")) {
                templateManager.incrementArrowsShot(mainHand);
            } else if ((offHand.getType() == Material.BOW || offHand.getType() == Material.CROSSBOW) && 
                      templateManager.hasTemplate(offHand, "arrows_shot")) {
                templateManager.incrementArrowsShot(offHand);
            }
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDamageArmor(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getEntity();
        double damage = event.getFinalDamage();
        
        // Проверяем все предметы брони
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            if (armor != null && templateManager.hasTemplate(armor, "armor_damage")) {
                templateManager.addArmorDamage(armor, damage);
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClickForItemsAdder(InventoryClickEvent event) {
        // Автоматически добавляем метаданные к ItemsAdder предметам при клике
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        
        Player player = (Player) event.getWhoClicked();
        
        // Проверяем курсор
        ItemStack cursor = event.getCursor();
        if (cursor != null && cursor.getType() != Material.AIR) {
            ensureItemsAdderTemplateMetadata(cursor);
        }
        
        // Проверяем кликнутый предмет
        ItemStack clicked = event.getCurrentItem();
        if (clicked != null && clicked.getType() != Material.AIR) {
            ensureItemsAdderTemplateMetadata(clicked);
        }
    }
    
    /**
     * Убеждается, что у ItemsAdder предмета есть метаданные шаблона
     */
    private void ensureItemsAdderTemplateMetadata(ItemStack item) {
        if (item == null) {
            return;
        }
        
        // Проверяем, является ли это ItemsAdder предметом шаблона
        String templateType = templateItem.getTemplateType(item);
        if (templateType != null) {
            // Метод getTemplateType уже добавит метаданные через ensureTemplateMetadata
            // Но убедимся, что они точно есть
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey templateItemKey = new NamespacedKey(plugin, "template_item_type");
                String existingType = container.get(templateItemKey, PersistentDataType.STRING);
                if (existingType == null) {
                    container.set(templateItemKey, PersistentDataType.STRING, templateType);
                    item.setItemMeta(meta);
                }
            }
        }
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        
        // Проверяем, что игрок прыгнул (изменение Y координаты вверх и игрок не на земле)
        if (event.getFrom().getY() < event.getTo().getY() && !player.isOnGround()) {
            // Проверяем ботинки
            ItemStack boots = player.getInventory().getBoots();
            if (boots != null && templateManager.hasTemplate(boots, "jumps")) {
                // Используем метаданные, чтобы не считать несколько раз за один прыжок
                if (!player.hasMetadata("jump_tracked")) {
                    templateManager.incrementJumps(boots);
                    player.setMetadata("jump_tracked", new FixedMetadataValue(plugin, true));
                    
                    // Удаляем метаданные через небольшой промежуток времени
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            player.removeMetadata("jump_tracked", plugin);
                        }
                    }.runTaskLater(plugin, 5L);
                }
            }
        }
        
        // Дополнительная проверка для времени полёта на элитре
        // Если игрок летит и у него есть элитра с шаблоном, но метаданные не установлены
        if (player.isGliding()) {
            ItemStack chestplate = player.getInventory().getChestplate();
            if (chestplate != null && chestplate.getType() == Material.ELYTRA && 
                templateManager.hasTemplate(chestplate, "flight_time") &&
                !player.hasMetadata("flight_start_time")) {
                // Начинаем отслеживание полёта, если оно еще не начато
                player.setMetadata("flight_start_time", new FixedMetadataValue(plugin, System.currentTimeMillis()));
            }
        } else if (player.hasMetadata("flight_start_time")) {
            // Если игрок перестал лететь, но метаданные еще есть, завершаем отслеживание
            long startTime = player.getMetadata("flight_start_time").get(0).asLong();
            long flightTime = System.currentTimeMillis() - startTime;
            long ticks = flightTime / 50;
            
            if (ticks > 0) {
                ItemStack chestplate = player.getInventory().getChestplate();
                if (chestplate != null && chestplate.getType() == Material.ELYTRA && 
                    templateManager.hasTemplate(chestplate, "flight_time")) {
                    templateManager.addFlightTime(chestplate, ticks);
                } else {
                    // Если элитра была снята, проверяем все слоты инвентаря
                    for (ItemStack item : player.getInventory().getContents()) {
                        if (item != null && item.getType() == Material.ELYTRA && 
                            templateManager.hasTemplate(item, "flight_time")) {
                            templateManager.addFlightTime(item, ticks);
                            break;
                        }
                    }
                }
            }
            
            player.removeMetadata("flight_start_time", plugin);
            if (player.hasMetadata("flight_elytra_slot")) {
                player.removeMetadata("flight_elytra_slot", plugin);
            }
        }
    }
}
