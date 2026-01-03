package com.weaponstats;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class WeaponStatsCommand implements CommandExecutor {
    
    private final WeaponStatsPlugin plugin;
    private final TemplateManager templateManager;
    private final TemplateItem templateItem;
    
    public WeaponStatsCommand(WeaponStatsPlugin plugin, TemplateManager templateManager, TemplateItem templateItem) {
        this.plugin = plugin;
        this.templateManager = templateManager;
        this.templateItem = templateItem;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cЭта команда доступна только игрокам!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "kills":
            case "kill":
                if (!player.hasPermission("weaponstats.command.kills")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack killsTemplate = templateItem.createKillsTemplate();
                player.getInventory().addItem(killsTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания убийств!");
                player.sendMessage("§7Используйте ПКМ по оружию для применения.");
                break;
                
            case "damage":
            case "dmg":
                if (!player.hasPermission("weaponstats.command.damage")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack damageTemplate = templateItem.createDamageTemplate();
                player.getInventory().addItem(damageTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания урона!");
                player.sendMessage("§7Используйте ПКМ по оружию для применения.");
                break;
                
            case "durability":
            case "dura":
                if (!player.hasPermission("weaponstats.command.durability")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack durabilityTemplate = templateItem.createDurabilityTemplate();
                player.getInventory().addItem(durabilityTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания прочности!");
                player.sendMessage("§7Используйте ПКМ по инструментам/броне для применения.");
                break;
                
            case "blocks":
            case "broken":
                if (!player.hasPermission("weaponstats.command.blocks_broken")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack blocksBrokenTemplate = templateItem.createBlocksBrokenTemplate();
                player.getInventory().addItem(blocksBrokenTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания сломанных блоков!");
                player.sendMessage("§7Используйте ПКМ по кирке/лопате/топору для применения.");
                break;
                
            case "tilled":
            case "hoe":
                if (!player.hasPermission("weaponstats.command.blocks_tilled")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack blocksTilledTemplate = templateItem.createBlocksTilledTemplate();
                player.getInventory().addItem(blocksTilledTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания вспаханных блоков!");
                player.sendMessage("§7Используйте ПКМ по мотыге для применения.");
                break;
                
            case "flight":
            case "elytra":
                if (!player.hasPermission("weaponstats.command.flight_time")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack flightTimeTemplate = templateItem.createFlightTimeTemplate();
                player.getInventory().addItem(flightTimeTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания времени полёта!");
                player.sendMessage("§7Используйте ПКМ по элитре для применения.");
                break;
                
            case "fishing":
            case "fish":
                if (!player.hasPermission("weaponstats.command.items_caught")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack itemsCaughtTemplate = templateItem.createItemsCaughtTemplate();
                player.getInventory().addItem(itemsCaughtTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания пойманных предметов!");
                player.sendMessage("§7Используйте ПКМ по удочке для применения.");
                break;
                
            case "arrows":
            case "bow":
                if (!player.hasPermission("weaponstats.command.arrows_shot")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack arrowsShotTemplate = templateItem.createArrowsShotTemplate();
                player.getInventory().addItem(arrowsShotTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания выпущенных стрел!");
                player.sendMessage("§7Используйте ПКМ по луку/арбалету для применения.");
                break;
                
            case "jumps":
            case "boots":
                if (!player.hasPermission("weaponstats.command.jumps")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack jumpsTemplate = templateItem.createJumpsTemplate();
                player.getInventory().addItem(jumpsTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания прыжков!");
                player.sendMessage("§7Используйте ПКМ по ботинкам для применения.");
                break;
                
            case "armor":
            case "armordmg":
                if (!player.hasPermission("weaponstats.command.armor_damage")) {
                    player.sendMessage("§cУ вас нет прав на использование этой команды!");
                    return true;
                }
                ItemStack armorDamageTemplate = templateItem.createArmorDamageTemplate();
                player.getInventory().addItem(armorDamageTemplate);
                player.sendMessage("§aВы получили шаблон отслеживания полученного урона!");
                player.sendMessage("§7Используйте ПКМ по броне для применения.");
                break;
                
            default:
                sendHelp(player);
                break;
        }
        
        return true;
    }
    
    private void sendHelp(Player player) {
        player.sendMessage("§6§l=== WeaponStats Plugin ===");
        if (player.hasPermission("weaponstats.command.kills")) {
            player.sendMessage("§e/weaponstats kills §7- Получить шаблон отслеживания убийств");
        }
        if (player.hasPermission("weaponstats.command.damage")) {
            player.sendMessage("§e/weaponstats damage §7- Получить шаблон отслеживания урона");
        }
        if (player.hasPermission("weaponstats.command.blocks_broken")) {
            player.sendMessage("§e/weaponstats blocks §7- Получить шаблон отслеживания сломанных блоков");
        }
        if (player.hasPermission("weaponstats.command.blocks_tilled")) {
            player.sendMessage("§e/weaponstats tilled §7- Получить шаблон отслеживания вспаханных блоков");
        }
        if (player.hasPermission("weaponstats.command.flight_time")) {
            player.sendMessage("§e/weaponstats flight §7- Получить шаблон отслеживания времени полёта");
        }
        if (player.hasPermission("weaponstats.command.items_caught")) {
            player.sendMessage("§e/weaponstats fishing §7- Получить шаблон отслеживания пойманных предметов");
        }
        if (player.hasPermission("weaponstats.command.arrows_shot")) {
            player.sendMessage("§e/weaponstats arrows §7- Получить шаблон отслеживания выпущенных стрел");
        }
        if (player.hasPermission("weaponstats.command.jumps")) {
            player.sendMessage("§e/weaponstats jumps §7- Получить шаблон отслеживания прыжков");
        }
        if (player.hasPermission("weaponstats.command.armor_damage")) {
            player.sendMessage("§e/weaponstats armor §7- Получить шаблон отслеживания полученного урона");
        }
        player.sendMessage("§7Наведите шаблон на соответствующий предмет в инвентаре для применения.");
        player.sendMessage("§7На один предмет можно наложить несколько шаблонов!");
    }
}
