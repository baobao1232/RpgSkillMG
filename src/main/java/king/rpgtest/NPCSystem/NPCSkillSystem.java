package king.rpgtest.NPCSystem;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;

public class NPCSkillSystem implements CommandExecutor {
    private final NPCManager npcManager;

    public NPCSkillSystem() {
        this.npcManager = NPCManager.getInstance();
        setupCleanupTask();
        CompanionAI.start();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Chỉ người chơi mới có thể sử dụng lệnh này!");
            return true;
        }

        Player player = (Player) sender;

        if(!player.hasPermission("rpgtest.rpg.admin")){player.sendMessage("§cKhông có quyền.");return true;}
        if(args.length==2&&(args[0].equalsIgnoreCase("remove")||args[0].equalsIgnoreCase("inspect")||args[0].equalsIgnoreCase("equip")||args[0].equalsIgnoreCase("maxskills"))){
            Player bot=CompanionAI.lookup(args[1]);if(bot==null){player.sendMessage("§cKhông tìm thấy Bot.");return true;}
            if(args[0].equalsIgnoreCase("remove"))npcManager.removeNPC(bot);
            else if(args[0].equalsIgnoreCase("maxskills")){npcManager.learnClassSkills(npcManager.getNPC(bot));player.sendMessage("§aĐã nâng toàn bộ kỹ năng Bot lên MAX.");}
            else if(args[0].equalsIgnoreCase("equip")){CompanionAI.equip(bot,npcManager.getNPC(bot));player.sendMessage("§eWeapon: "+bot.getInventory().getItemInMainHand().getType());}
            else {NPCSkillUser u=npcManager.getNPC(bot);player.sendMessage("§e"+u.getName()+" "+u.getClassName()+" HP "+bot.getHealth()+"/"+bot.getMaxHealth()+" MP "+u.getMana()+" | Weapon "+bot.getInventory().getItemInMainHand().getType()+" | Learned "+u.getCharacterData().getSKILLS().size()+" | "+CompanionAI.status(bot));}
            return true;
        }
        if (args.length < 2) {
            showUsage(player);
            return true;
        }

        String className = args[0].toUpperCase();
        String npcName = args[1];
        int level = 10; // default level

        // Xử lý level parameter
        if (args.length > 2) {
            try {
                level = Integer.parseInt(args[2]);
                if (level < 1 || level > 100) {
                    player.sendMessage("§cLevel phải từ 1 đến 100!");
                    return true;
                }
            } catch (NumberFormatException e) {
                player.sendMessage("§cLevel phải là số!");
                return true;
            }
        }

        if (!NPCClassSkills.isValidClass(className)) {
            player.sendMessage("§cClass không hợp lệ! Các class có sẵn: " +
                    String.join(", ", NPCClassSkills.getAvailableClasses()));
            return true;
        }

        // Kiểm tra tên NPC không được trống
        if (npcName.trim().isEmpty()) {
            player.sendMessage("§cTên NPC không được để trống!");
            return true;
        }

        if(!npcName.matches("[A-Za-z0-9_]{1,16}")||Bukkit.getPlayerExact(npcName)!=null||CompanionAI.lookup(npcName)!=null){player.sendMessage("§cTên Bot không hợp lệ hoặc đã tồn tại.");return true;}
        Location spawnLocation = player.getLocation().add(3, 0, 3);
        NPCSkillUser npc = npcManager.spawnNPC(spawnLocation, className, npcName, level);

        if (npc != null) {
            CompanionAI.own(npc,player);
            player.sendMessage("§aĐã spawn NPC §e" + npcName + " §7(" + className + ") level §6" + level);
        } else {
            player.sendMessage("§cKhông thể spawn NPC!");
        }

        return true;
    }

    private void showUsage(Player player) {
        player.sendMessage("§6=== NPC Spawn System ===");
        player.sendMessage("§e/spawnnpc <class> <name> [level]");
        player.sendMessage("§7- class: " + String.join(", ", NPCClassSkills.getAvailableClasses()));
        player.sendMessage("§7- name: Tên của NPC");
        player.sendMessage("§7- level: Level của NPC (1-100, mặc định: 10)");
        player.sendMessage("§6Ví dụ: §e/spawnnpc kiemkhach BotKiemKhach 15");
    }

    private void setupCleanupTask() {
        // Cleanup dead NPCs every minute
        Bukkit.getScheduler().runTaskTimer(Main.getPlugin(), () -> {
            try {
                npcManager.cleanup();
            } catch (Exception e) {
                Bukkit.getLogger().warning("Error in NPC cleanup task: " + e.getMessage());
            }
        }, 1200L, 1200L); // Every minute
    }

    public void onDisable() {
        // Cleanup all NPCs khi plugin disable
        try {
            Collection<NPCSkillUser> npcs = new ArrayList<>(npcManager.getAllNPCs());
            for (NPCSkillUser npc : npcs) {
                if (npc != null && npc.getEntity() != null) {
                    npcManager.removeNPC(npc.getEntity());
                }
            }
            Bukkit.getLogger().info("Cleaned up " + npcs.size() + " NPCs on disable");
        } catch (Exception e) {
            Bukkit.getLogger().warning("Error cleaning up NPCs on disable: " + e.getMessage());
        }
    }
}