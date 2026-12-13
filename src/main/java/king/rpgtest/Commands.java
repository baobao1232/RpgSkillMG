package king.rpgtest;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import king.rpgtest.PlayerData.Camfires.CampfireManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathGUI;
import king.rpgtest.PlayerGUI.PlayerGuiStats;
import king.rpgtest.PlayerGUI.PlayerTopGui;
import king.rpgtest.SkillSystem.Buff.SkillEffects;
import king.rpgtest.SkillSystem.Buff.StatusEffect;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillGui;
import king.rpgtest.SkillSystem.SkillManager;
import me.clip.placeholderapi.PlaceholderAPI;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

import static io.lumine.mythic.core.utils.RandomUtil.random;
import static king.rpgtest.PlayerData.PlayerDataManager.removePlayerSuffix;

public class Commands implements CommandExecutor {
    private final SkillManager skillManager;
    private long lastChatTime = 0;
    private Map<UUID, Integer> playerNPCs = new HashMap<>(); // Thêm field này

    public Commands(SkillManager skillManager) {
        this.skillManager = skillManager;

    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Hãy sử dụng lệnh trong trò chơi.");
            return true;
        }

        Player player = (Player) sender;

        if (cmd.getName().equalsIgnoreCase("rpg")) {
            if (args.length == 0) {
                player.sendMessage(PlayerDataManager.rpgprefix + "Vui lòng nhập một lệnh. Sử dụng /rpg help để xem danh sách các lệnh.");
                return true;
            }

            if (args[0].equalsIgnoreCase("status")) {
                king.rpgtest.SkillSystem.Buff.StatusLifecycle.command(player,args);
                return true;
            }
            if (args[0].equalsIgnoreCase("settings")) {
                king.rpgtest.effect.CombatHolograms.open(player);
                return true;
            }
            if (args[0].equalsIgnoreCase("hologram")) {
                if(player.hasPermission("rpgtest.rpg.admin")&&args.length>1&&args[1].equalsIgnoreCase("reload")){
                    king.rpgtest.effect.CombatHolograms.reload();
                    player.sendMessage("§aĐã reload hologram.yml");
                }else player.sendMessage("§e/rpg settings");
                return true;
            }
            if (args[0].equalsIgnoreCase("combat")) {
                if(king.rpgtest.CombatSystem.Statistics.CombatStatistics.command(player,args))return true;
                if(args.length>1&&(args[1].equalsIgnoreCase("info")||args[1].equalsIgnoreCase("clear"))) king.rpgtest.CombatSystem.CombatTag.command(player,args);
                else {
                    king.rpgtest.CombatSystem.DamageEngine.command(player, args);
                    if(args.length>1&&args[1].equalsIgnoreCase("reload")&&player.hasPermission("rpgtest.rpg.admin")) king.rpgtest.CombatSystem.CombatTag.reload();
                }
                return true;
            }
            if(args[0].equalsIgnoreCase("quest")){king.rpgtest.QuestsSystem.QuestManager.command(player,args);return true;}
            if (args[0].equalsIgnoreCase("mob")) {
                king.rpgtest.CombatSystem.Mobs.MobManager.command(player,args);
                return true;
            }
            if (args[0].equalsIgnoreCase("dummy")) {
                king.rpgtest.CombatSystem.Dummy.TrainingDummy.command(player, args);
                return true;
            }

            if (args[0].equalsIgnoreCase("help")) {

                // ==== DANH SÁCH HELP – CHỈ CẦN EDIT Ở ĐÂY ====
                List<String> help = Arrays.asList(
                        "§e★ §fLỆNH NGƯỜI CHƠI:",
                        "§b/rpg skills §7→ Mở GUI kỹ năng.",
                        "§b/rpg stats §7→ Xem chỉ số bản thân.",
                        "§b/rpg stats <player> §7→ Xem chỉ số người khác.",
                        "§b/rpg stats debug [player] §7→ Kiểm tra nguồn chỉ số.",

                        "§e★ §fCLASS:",
                        "§b/rpg class §7→ Mở GUI chọn class.",
                        "§b/rpg class set <player> <class> §7→ Set class.",

                        "§e★ §fCACHE & DỮ LIỆU:",
                        "§b/rpg saveallcache §7→ Lưu cache.",
                        "§b/rpg removeallcache §7→ Xoá cache.",
                        "§b/rpg load <player> §7→ Load dữ liệu.",
                        "§b/rpg updatecache <player> §7→ Update cache.",
                        "§b/rpg reset <player> <all/skill/points> §7→ Reset dữ liệu.",

                        "§e★ §fCHỈ SỐ:",
                        "§b/rpg add <player> <stat> <value> §7→ Cộng stat.",
                        "§b/rpg level <player> <value> §7→ Set level.",
                        "§b/rpg heal <player> §7→ Hồi máu & mana.",

                        "§e★ §fDEBUFF:",
                        "§b/rpg debuff <player> <buff> <time> §7→ Gây debuff.",

                        "§e★ §fTIỆN ÍCH:",
                        "§b/rpg show §7→ Xem CustomModelData.",
                        "§b/rpg suffix remove <player> §7→ Xoá suffix.",

                        "§e★ §fTOP & COSTUME:",
                        "§b/rpg top §7→ Bảng xếp hạng.",
                        "§b/rpg costume §7→ Tủ đồ trang phục.",
                        "§b/rpg costume give <player> <modelId> §7→ Cho costume.",

                        "§e★ §fTEST / DEBUG:",
                        "§b/rpg dummy <spawn/edit/reset/report/remove/removeall> §7→ Training Dummy.",
                        "§b/rpg combat <debug/reload> §7→ Combat Engine.",
                        "§b/rpg test §7→ Spawn model test.",
                        "§b/rpg model <...> §7→ Test ItemDisplay.",
                        "§b/rpg thor §7→ Bão sét.",
                        "§b/rpg phaobong §7→ Pháo bông.",
                        "§b/rpg luatrai §7→ Lửa trại."
                );

                int linesPerPage = 8; // số dòng mỗi trang
                int page = 1;

                if (args.length >= 2) {
                    try {
                        page = Integer.parseInt(args[1]);
                    } catch (NumberFormatException e) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "§cTrang phải là số!");
                        return true;
                    }
                }

                int totalPages = (int) Math.ceil((double) help.size() / linesPerPage);
                if (page < 1 || page > totalPages) {
                    player.sendMessage(PlayerDataManager.rpgprefix + "§cTrang không tồn tại! (§e1-" + totalPages + "§c)");
                    return true;
                }

                player.sendMessage(PlayerDataManager.rpgprefix +
                        "§b===== §6[RPG Plugin – Help " + page + "/" + totalPages + "] §b=====");

                int start = (page - 1) * linesPerPage;
                int end = Math.min(start + linesPerPage, help.size());

                for (int i = start; i < end; i++) {
                    player.sendMessage(PlayerDataManager.rpgprefix + help.get(i));
                }

                if (page < totalPages) {
                    player.sendMessage(PlayerDataManager.rpgprefix + "§7Gõ §e/rpg help " + (page + 1) + " §7để xem tiếp →");
                }

                return true;
            }



            if (args[0].equalsIgnoreCase("skills")) {
                if(player.hasPermission("rpgtest.rpg.member.skills")) {
                    CharacterData playerData = PlayerDataManager.getCharacterData(player);
                    if (playerData == null) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Không có dữ liệu kỹ năng cho bạn. Hãy kiểm tra lại sau.");
                        return true;
                    } else {
                        player.openInventory(SkillGui.createSkillGui(player, "Kỹ năng"));
                        return true;
                    }
                }
            }

            if (args[0].equalsIgnoreCase("level")) {
                if(player.hasPermission("rpgtest.rpg.admin")) {
                    if (args.length < 3) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Vui lòng sử dụng đúng lệnh §b/rpg level <tên player> <level>");
                        return true;
                    }

                    String playerName = args[1];
                    int level;
                    try {
                        level = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Vui lòng nhập một số nguyên cho cấp độ.");
                        return true;
                    }

                    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
                    if (offlinePlayer != null && offlinePlayer.hasPlayedBefore() && offlinePlayer.isOnline()) {
                        if (level >= 0) {
                            offlinePlayer.getPlayer().setLevel(level);
                            player.sendMessage(PlayerDataManager.rpgprefix + "Đã cập nhật cấp độ cho " + playerName + " thành " + level);
                        } else {
                            player.sendMessage(PlayerDataManager.rpgprefix + "Cấp độ phải lớn hơn hoặc bằng 0.");
                        }
                    } else {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Không tìm thấy người chơi có tên là §e" + playerName + "§f hoặc họ không đang trực tuyến.");
                    }
                    return true;
                }
            }

            if (args[0].equalsIgnoreCase("class")) {
                if (args.length >= 4 && args[1].equalsIgnoreCase("set")) {
                    // /rpg class set <player> <class>
                    if (player.hasPermission("rpgtest.rpg.admin")) {
                        String targetName = args[2];
                        String className = args[3].toUpperCase();
                        Player targetPlayer = Bukkit.getPlayerExact(targetName);

                        if (targetPlayer != null && targetPlayer.isOnline()) {
                            PlayerDataManager.setPlayerClass(targetPlayer, className);
                            player.sendMessage(ChatColor.GREEN + "Đã đặt class của " + targetPlayer.getName() + " thành: " + className);
                            targetPlayer.sendMessage(ChatColor.YELLOW + "Admin đã đặt class của bạn thành: " + className);
                        } else {
                            player.sendMessage(ChatColor.RED + "Không tìm thấy người chơi: " + targetName);
                        }
                    } else {
                        player.sendMessage(ChatColor.RED + "Bạn không có quyền thực hiện lệnh này.");
                    }
                    return true;
                } else if (args.length == 1) {
                    // /rpg class → Mở GUI chọn class
                    if (player.hasPermission("rpgtest.rpg.admin")) {
                        player.openInventory(SkillGui.createClassSelectionGui());
                    } else {
                        player.sendMessage(ChatColor.RED + "Bạn không có quyền thực hiện lệnh này.");
                    }
                    return true;
                }
            }


            if (args[0].equalsIgnoreCase("saveallcache")) {
                if(player.hasPermission("rpgtest.rpg.admin")) {
                    PlayerDataManager.saveAllPlayerDataToJson();
                    return true;
                }
            }

            if (args[0].equalsIgnoreCase("removeallcache")) {
                if(player.hasPermission("rpgtest.rpg.admin")) {
                    PlayerDataManager.getPlayerDataCache().clear();
                    player.sendMessage(PlayerDataManager.rpgprefix + "Đã xoá all player cache đang online");
                    return true;
                }
            }

            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                // Reload các file cấu hình
                ConfigManager.reload();                // config.yml
                ConfigManager.loadMessageConfig();     // message.yml
                ConfigManager.loadSkillConfigs();      // skills/*.yml

                // Clear kỹ năng cũ và tải lại từ file mới
                SkillManager.clearSkills();
                SkillManager.initializeSkills();       // Load lại kỹ năng từ file YAML

                // Remove cooldown cho tất cả người chơi online
                for (Player players : Bukkit.getOnlinePlayers()) {
                    skillManager.removeCooldown(players);
                }

                sender.sendMessage("§aĐã reload config.yml, message.yml và các file kỹ năng.");
                return true;
            }


            if (args[0].equalsIgnoreCase("stats") && args.length >= 2 && args[1].equalsIgnoreCase("debug")) {
                if (!player.hasPermission("rpgtest.rpg.admin")) {
                    player.sendMessage("§cKhông có quyền."); return true;
                }
                Player target = args.length >= 3 ? Bukkit.getPlayerExact(args[2]) : player;
                if (target == null || PlayerDataManager.getCharacterData(target) == null) {
                    player.sendMessage("§cKhông tìm thấy nhân vật online."); return true;
                }
                var snapshot = king.rpgtest.CombatSystem.Stats.StatEngine.snapshot(target);
                player.sendMessage("§6=== Stat Engine: " + target.getName() + " ===");
                player.sendMessage("§7Gộp cũ | Giáp/set | Vũ khí | Tổng combat");
                for (var type : king.rpgtest.CombatSystem.Stats.StatType.values()) {
                    player.sendMessage("§e" + type.name() + " §f" + snapshot.unclassified(type)
                        + " §7| §a" + snapshot.appliedEquipment(type) + " §7| §b"
                        + snapshot.weaponBonus(type) + " §7| §f" + snapshot.combat(type));
                }
                return true;
            }
            if (args[0].equalsIgnoreCase("stats")) {
                if (args.length == 1) {
                    // Nếu không có đối số thứ hai, mở GUI stats của chính người chơi gửi lệnh
                    PlayerGuiStats.openStatsGUI(player, player);
                    return true;
                } else if (args.length == 2) {
                    if(player.hasPermission("rpgtest.rpg.admin")){
                        // Nếu có một đối số thứ hai, mở GUI stats của người chơi có tên được chỉ định
                        Player targetPlayer = Bukkit.getPlayer(args[1]);
                        if (targetPlayer != null) {
                            PlayerGuiStats.openOtherPlayerGui(player, targetPlayer);
                        } else {
                            player.sendMessage(PlayerDataManager.rpgprefix + "Người chơi không tồn tại hoặc không trực tuyến!");
                        }
                        return true;
                    }
                } else {
                    player.sendMessage(PlayerDataManager.rpgprefix + "Sử dụng: §b/rpg stats");
                    return true;
                }
            }

            if(args[0].equalsIgnoreCase("add")) {
                if(player.hasPermission("rpgtest.rpg.admin")){
                    if(args.length < 4) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Sử dụng: §b/rpg add <tên_người_chơi> <loại chỉ số> <giá_trị>");
                        return true;
                    }

                    String playerName = args[1];
                    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
                    String statType = args[2];
                    int valueToAdd;

                    try {
                        valueToAdd = Integer.parseInt(args[3]); // Giá trị để thêm vào chỉ số
                    } catch (NumberFormatException e) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Giá trị chỉ số không hợp lệ.");
                        return true;
                    }


                    UUID playerUUID = offlinePlayer.getUniqueId();

                    PlayerDataManager.modifyStat(playerUUID, statType, valueToAdd, true);
                    player.setTotalExperience(0);

                    player.sendMessage(PlayerDataManager.rpgprefix+ "Đã thêm §a" + valueToAdd + " điểm §c" + statType.toUpperCase() + " cho người chơi §e" + playerName);
                    return true;
                }
            }

            if (args[0].equalsIgnoreCase("reset")) {
                if (player.hasPermission("rpgtest.rpg.admin")) {
                    if (args.length < 3) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Sử dụng: §b/rpg reset <tên_người_chơi> <all/skill/points>");
                        return true;
                    }

                    String resetPlayerName = args[1];
                    String resetType = args[2].toLowerCase();
                    OfflinePlayer resetOfflinePlayer = Bukkit.getOfflinePlayer(resetPlayerName);
                    UUID resetPlayerUUID = resetOfflinePlayer.getUniqueId();

                    switch (resetType) {
                        case "all":
                            PlayerDataManager.resetPlayerStats(resetPlayerUUID, player);
                            PlayerDataManager.resetPlayerSkills(resetPlayerName);
                            PlayerDataManager.resetPlayerPoints(resetPlayerName);
                            player.sendMessage(PlayerDataManager.rpgprefix + "Đã reset mọi thông số của người chơi §e" + resetPlayerName + " §fvề mặc định.");
                            break;
                        case "skill":
                            PlayerDataManager.resetPlayerSkills(resetPlayerName);
                            player.sendMessage(PlayerDataManager.rpgprefix + "Đã reset kỹ năng của người chơi §e" + resetPlayerName + "§f.");
                            break;
                        case "points":
                            PlayerDataManager.resetPlayerPoints(resetPlayerName);
                            player.sendMessage(PlayerDataManager.rpgprefix + "Đã reset điểm của người chơi §e" + resetPlayerName + "§f.");
                            break;
                        default:
                            player.sendMessage(PlayerDataManager.rpgprefix + "§cLựa chọn không hợp lệ! Sử dụng: §b/rpg reset <tên_người_chơi> <all/skill/points>");
                            return true;
                    }
                    return true;
                }
            }

            if (args[0].equalsIgnoreCase("load")) {
                if(player.hasPermission("rpgtest.rpg.admin")){
                    if (args.length < 2) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Sử dụng: §b/rpg load <tên_người_chơi>");
                        return true;
                    }
                    String playerName = args[1];
                    Player targetPlayer = Bukkit.getPlayer(playerName); // Lấy Player từ tên người chơi
                    if (targetPlayer == null) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Người chơi §e" + playerName + "§f không tồn tại hoặc không đang trực tuyến.");
                        return true;
                    }
                    PlayerDataManager.loadPlayerData(targetPlayer); // Load dữ liệu người chơi vào cache
                    PlayerDataListener.setNametag(player);
                    player.sendMessage(PlayerDataManager.rpgprefix + "Đã load dữ liệu của người chơi §e" + playerName + "§f vào cache.");
                    return true;
                }
            }

            if (args[0].equalsIgnoreCase("updatecache")) {
                if(player.hasPermission("rpgtest.rpg.admin")) {
                    if (args.length < 2) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Sử dụng: §b/rpg updatecache <tên_người_chơi>");
                        return true;
                    }
                    String cachePlayerName = args[1];
                    Player cacheTargetPlayer = Bukkit.getPlayer(cachePlayerName);
                    if (cacheTargetPlayer == null) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Người chơi §e" + cachePlayerName + "§f không tồn tại hoặc không đang online.");
                        return true;
                    }
                    PlayerDataManager.savePlayerDatainCache(cacheTargetPlayer);
                    // Lấy dữ liệu cache của người chơi đã cập nhật
                    CharacterData cachedPlayerData = PlayerDataManager.getCharacterData(cacheTargetPlayer);
                    int exp = cachedPlayerData.getEXP();
                    int expRequiredForNextLevel = cachedPlayerData.getExpRequirementForLevel();
                    float expPercent = (float) exp / expRequiredForNextLevel;
                    cacheTargetPlayer.setLevel(cachedPlayerData.getLEVEL());
                    cacheTargetPlayer.setExp(expPercent);

                    cacheTargetPlayer.setHealth(cachedPlayerData.getCURRENTHP());
                    cacheTargetPlayer.setMaxHealth(cachedPlayerData.getMAXHP());

                    if (cachedPlayerData != null) {
                        // Gửi tin nhắn chứa dữ liệu cache của người chơi
                        player.sendMessage(PlayerDataManager.rpgprefix + "Dữ liệu cache của người chơi " + cachePlayerName + ": " + cachedPlayerData.toString());
                    } else {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Không thể lấy dữ liệu cache của người chơi " + cachePlayerName);
                    }
                    return true;
                }
            }

            if (args[0].equalsIgnoreCase("heal")) {
                if (player.hasPermission("rpgtest.rpg.admin")) {
                    if (args.length < 2) {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Vui lòng nhập tên người chơi cần hồi máu và mana.");
                        return true;
                    }

                    String playerName = args[1];
                    Player target = Bukkit.getPlayerExact(playerName); // Lấy Player online

                    if (target != null) { // Kiểm tra nếu target không null (nghĩa là đang online)
                        CharacterData playerData = PlayerDataManager.getCharacterData(target);

                        // Cập nhật máu và mana cho Player
                        target.getAttribute(Attribute.MAX_HEALTH).setBaseValue(playerData.getMAXHP());
                        target.setHealth(playerData.getMAXHP()); // Giới hạn không vượt quá MAXHP
                        playerData.setSOUL(100);
                        playerData.setCURRENTMP(playerData.getMAXMP());
                        target.setFoodLevel(20);

                        // Thông báo
                        player.sendMessage(PlayerDataManager.rpgprefix + "Đã hồi máu và mana cho người chơi §e" + playerName + ".");
                    } else {
                        player.sendMessage(PlayerDataManager.rpgprefix + "Người chơi §e" + playerName + " §fkhông tồn tại hoặc không đang trực tuyến.");
                    }
                    return true;
                }
            }

            if (args[0].equalsIgnoreCase("test")) {
                test(player);
                return true;
            }

            if(args[0].equalsIgnoreCase("reload")){
                Main.getPlugin().reloadConfig();
                player.sendMessage("§aCấu hình đã được tải lại thành công!");
                return true;
            }

            if(args[0].equalsIgnoreCase("phaobong")){
                launchFireworks(player, 100, 20);
                return true;
            }

            if(args[0].equalsIgnoreCase("thor")){
                summonThor(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("test2")) {
                if (!(sender instanceof Player)) {
                    sender.sendMessage("Lệnh này chỉ dùng cho người chơi.");
                    return true;
                }

                // Lấy giá trị từ placeholder
                String papi = PlaceholderAPI.setPlaceholders(player, "%rpgtest_party_member_count%").trim();

                // So sánh chuỗi với "1"
                if (papi.compareTo("1") >= 0) {
                    player.sendMessage(ChatColor.GREEN + "✅ ĐÚNG: count >= 1 (giá trị = '" + papi + "')");
                } else {
                    player.sendMessage(ChatColor.RED + "❌ SAI: count < 1 (giá trị = '" + papi + "')");
                }

                return true;
            }

            if (args[0].equalsIgnoreCase("test3")) {

            }

            if (args[0].equalsIgnoreCase("show")) {
                ItemStack itemInHand = player.getInventory().getItemInMainHand(); // Lấy item trong tay
                if (itemInHand != null && itemInHand.getType() != Material.AIR) {
                    // Giả sử bạn có một phương thức để lấy ID model từ item
                    int modelId = getModelIdFromItem(itemInHand); // Phương thức tùy chỉnh để lấy ID model

                    player.sendMessage("Model ID của item đang cầm là: " + modelId);
                } else {
                    player.sendMessage("Bạn không cầm item nào.");
                }

                return true;
            }

            if (args[0].equalsIgnoreCase("top")) {
                PlayerTopGui.openTopGui(player);

                return true;

            }
            if (args[0].equalsIgnoreCase("costume")) {
                if (args.length == 4 && args[1].equalsIgnoreCase("give")) {
                    String playerName = args[2];
                    String modelId = args[3];

                    // Tìm kiếm người chơi theo tên
                    Player targetPlayer = Bukkit.getPlayer(playerName);
                    if (targetPlayer != null && targetPlayer.isOnline()) {
                        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(targetPlayer.getUniqueId());

                        if (playerData != null) {
                            // Lấy deathInventory hiện tại
                            Map<Integer, String> deathInventory = playerData.getDeathInventory();

                            // Thêm modelId vào danh sách
                            int newSlot = deathInventory.size(); // Lấy vị trí tiếp theo
                            deathInventory.put(newSlot, modelId);

                            // Cập nhật lại deathInventory
                            playerData.setDeathInventory(deathInventory);

                            // Thông báo thành công
                            targetPlayer.sendMessage("Bạn đã nhận được costume: " + modelId);
                            player.sendMessage("Bạn đã cho " + playerName + " costume: " + modelId);
                        } else {
                            player.sendMessage("Không tìm thấy dữ liệu người chơi.");
                        }
                    } else {
                        player.sendMessage("Người chơi không trực tuyến hoặc không tồn tại.");
                    }
                    return true;
                } else {
                    // Nếu không có tham số "give", mở GUI
                    PlayerDeathGUI.openDeathInventory(player);
                    return true;
                }
            }

            if (args.length == 8 && args[0].equalsIgnoreCase("model")) {
                try {
                    int startmodel = Integer.parseInt(args[1]); // Đọc startmodel từ args[1]
                    int endmodel = Integer.parseInt(args[2]);   // Đọc endmodel từ args[2]
                    int scale = Integer.parseInt(args[3]);      // Đọc scale từ args[3]
                    int trucX = Integer.parseInt(args[4]);      // Đọc trucX từ args[4]
                    int trucY = Integer.parseInt(args[5]);      // Đọc trucY từ args[5]
                    int trucZ = Integer.parseInt(args[6]);      // Đọc trucZ từ args[6]
                    int dura = Integer.parseInt(args[7]);
                    // Gọi hàm itemdisplaySkill với các tham số
                    SkillManager.itemdisplaySkill(player,null, Material.PAPER, startmodel, endmodel, scale, trucX, trucY, trucZ, dura);
                    player.sendMessage(ChatColor.GREEN + "Hiệu ứng item display đã được kích hoạt!");
                } catch (NumberFormatException e) {
                    // Nếu người dùng nhập sai định dạng số
                    player.sendMessage(ChatColor.RED + "Hãy nhập đúng định dạng số cho các giá trị (startmodel, endmodel, scale, trucX, trucY, trucZ)!");
                }
                return true; // Kết thúc xử lý cho lệnh "model"
            }

            if (args.length == 3 && args[0].equalsIgnoreCase("suffix")){
                if (args[1].equalsIgnoreCase("remove")){
                    Player target = Bukkit.getPlayerExact(args[2]);
                    if (target == null || !target.isOnline()){
                        player.sendMessage("Người dùng không tồn tại");
                        return true;
                    }

                    removePlayerSuffix(target);
                    sender.sendMessage(ChatColor.GREEN + "Đã xoá suffix của " + target.getName() + ".");
                    return true;
                }
                return true;
            }

            if (args.length == 4 && args[0].equalsIgnoreCase("debuff")) {
                String playerName = args[1];
                String buffName = args[2];
                String timeStr = args[3];

                // Tìm người chơi từ tên
                Player targetPlayer = Bukkit.getPlayer(playerName);
                if (targetPlayer == null) {
                    sender.sendMessage("§cNgười chơi không tồn tại hoặc không trực tuyến.");
                    return true;
                }

                // Chuyển đổi thời gian sang kiểu số nguyên
                int timeInSeconds;
                try {
                    timeInSeconds = Integer.parseInt(timeStr);
                    if (timeInSeconds <= 0) {
                        sender.sendMessage("§cThời gian phải là số lớn hơn 0.");
                        return true;
                    }
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cThời gian phải là một số hợp lệ.");
                    return true;
                }

                // Áp dụng hiệu ứng dựa trên tên buff
                switch (buffName.toLowerCase()) {
                    case "choang":
                        StatusEffect.apply(targetPlayer, timeInSeconds, SkillEffects.STUN);
                        sender.sendMessage("§aĐã áp dụng hiệu ứng choáng lên " + targetPlayer.getName() + " trong " + timeInSeconds + " giây.");
                        break;

                    case "dongbang":
                        StatusEffect.apply(targetPlayer, timeInSeconds, SkillEffects.FREEZE);
                        sender.sendMessage("§aĐã áp dụng hiệu ứng đóng băng lên " + targetPlayer.getName() + " trong " + timeInSeconds + " giây.");
                        break;

                    case "troichan":
                        StatusEffect.apply(targetPlayer, timeInSeconds, SkillEffects.TROICHAN);
                        sender.sendMessage("§aĐã áp dụng hiệu ứng trói chân lên " + targetPlayer.getName() + " trong " + timeInSeconds + " giây.");
                        break;
                    case "ngu":
                        StatusEffect.apply(targetPlayer, timeInSeconds, SkillEffects.NGU);
                        sender.sendMessage("§aĐã áp dụng hiệu ứng ngủ lên " + targetPlayer.getName() + " trong " + timeInSeconds + " giây.");
                        break;
                    default:
                        sender.sendMessage("§cBuff không hợp lệ: " + buffName);
                        break;
                }
                return true;
            }

            if (args[0].equalsIgnoreCase("luatrai")) {
                Player p = (Player) sender;
                CampfireManager.createCampfire(p, 20 * 60 * 1000L); // 20 phút
                return true;
            }



        }
        player.sendMessage(PlayerDataManager.rpgprefix + "Lệnh không hợp lệ. Sử dụng §b/rpg help §fđể xem danh sách các lệnh.");
        return false;
    }

    private int getModelIdFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return -1; // Trả về -1 nếu item không hợp lệ
        }

        ItemMeta meta = item.getItemMeta();
        if (meta.hasCustomModelData()) {
            return meta.getCustomModelData();
        }

        return -1; // Trả về -1 nếu item không có CustomModelData
    }

    private void launchFireworks(Player player, int totalCount, int rounds) {
        new BukkitRunnable() {
            int count = 0;
            int round = 0;

            @Override
            public void run() {
                if (round >= rounds || count >= totalCount) {
                    cancel(); // Dừng lại khi đã bắn đủ số đợt hoặc đủ số pháo bông
                    return;
                }

                for (int i = 0; i < totalCount / rounds; i++) {
                    // Tính toán vị trí để bắn pháo bông xung quanh người chơi
                    Vector offset = getRandomOffset();
                    // Tạo một pháo bông mới tại vị trí tính toán
                    Firework firework = player.getWorld().spawn(player.getLocation().add(offset), Firework.class);

                    // Tạo và thiết lập meta cho pháo bông
                    FireworkMeta meta = firework.getFireworkMeta();
                    meta.addEffect(getRandomFireworkEffect()); // Thêm hiệu ứng pháo bông ngẫu nhiên
                    meta.setPower(random.nextInt(3) + 1); // Cường độ của pháo bông từ 1 đến 3

                    firework.setFireworkMeta(meta);
                }

                count += totalCount / rounds;
                round++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // Thực hiện hàm mỗi 20 ticks (1 giây)
    }

    private Vector getRandomOffset() {
        // Tạo một vector ngẫu nhiên để xác định vị trí bắn pháo bông
        double x = (random.nextDouble() - 0.5) * 10; // Thay đổi giá trị để điều chỉnh khoảng cách
        double y = (random.nextDouble() - 0.5) * 5;  // Thay đổi giá trị để điều chỉnh độ cao
        double z = (random.nextDouble() - 0.5) * 10; // Thay đổi giá trị để điều chỉnh khoảng cách

        return new Vector(x, y, z);
    }

    private FireworkEffect getRandomFireworkEffect() {
        // Tạo hiệu ứng pháo bông ngẫu nhiên
        FireworkEffect.Type[] types = FireworkEffect.Type.values();
        Color[] colors = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.PURPLE, Color.ORANGE};
        Color[] fadeColors = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.PURPLE, Color.ORANGE};

        FireworkEffect.Type type = types[random.nextInt(types.length)];
        Color color = colors[random.nextInt(colors.length)];
        Color fadeColor = fadeColors[random.nextInt(fadeColors.length)];

        return FireworkEffect.builder()
                .with(type)
                .withColor(color)
                .withFade(fadeColor)
                .build();
    }

    public void summonThor(Player player) {
        final double radius = 10.0; // Bán kính 10 mét
        final int minHits = 10; // Số lần đánh tối thiểu
        final int maxHits = 20; // Số lần đánh tối đa
        final double particleRadius = 5.0; // Bán kính particles xoay tròn quanh người chơi

        // Tính số lần đánh ngẫu nhiên trong khoảng từ minHits đến maxHits
        final int hitCount = minHits + (int) (Math.random() * (maxHits - minHits + 1));

        // Lấy vị trí của người chơi
        Location playerLocation = player.getLocation();

        // Tạo một BukkitRunnable để thực hiện hành động lặp đi lặp lại
        new BukkitRunnable() {
            private int hits = 0;
            private int particleTick = 0; // Đếm ticks để tạo particles xoay tròn

            @Override
            public void run() {
                if (hits >= hitCount) {
                    cancel(); // Dừng nhiệm vụ sau khi đủ số lần đánh
                    return;
                }

                // Tạo particles xoay tròn quanh người chơi
                double angleStep = 2 * Math.PI / 20; // 20 particles trong một vòng tròn
                for (int i = 0; i < 20; i++) {
                    double angle = i * angleStep;
                    double x = particleRadius * Math.cos(angle);
                    double z = particleRadius * Math.sin(angle);
                    Location particleLocation = playerLocation.clone().add(x, 2, z); // Thay đổi y theo ý muốn

                    // Tạo particles
                    player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, particleLocation, 1);
                }

                // Tạo sét và nổ ngẫu nhiên xung quanh người chơi
                for (int i = 0; i < 5; i++) {
                    double x = Math.random() * radius * 2 - radius;
                    double z = Math.random() * radius * 2 - radius;
                    Location effectLocation = playerLocation.clone().add(x, 0, z);
                    effectLocation.getWorld().strikeLightning(effectLocation); // Tạo sét tại vị trí
                    effectLocation.getWorld().playSound(effectLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
                }

                hits++; // Tăng số lần đánh đã thực hiện
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // Chạy mỗi giây (20 ticks)
    }

    public void createAndRotateArmorStand(Player player) {
        // Tạo vị trí cho ArmorStand tại vị trí của người chơi
        Location location = player.getLocation();

        // Tạo ArmorStand tại vị trí đó
        ArmorStand armorStand = player.getWorld().spawn(location, ArmorStand.class);
        armorStand.setGravity(false);  // Để ArmorStand không bị rơi
        armorStand.setVisible(true);   // Để ArmorStand có thể nhìn thấy
        armorStand.setInvulnerable(true); // Để ArmorStand không bị phá hủy

        // Thay thế phương thức setPassenger bằng addPassenger
        player.addPassenger(armorStand);

        // Quay ArmorStand liên tục trong 10 giây
        new BukkitRunnable() {
            double angle = 0;
            final double increment = 5; // Góc quay mỗi lần cập nhật (độ)
            final int totalTime = 10 * 20; // 10 giây (20 tick = 1 giây)
            int time = 0;

            @Override
            public void run() {
                if (time >= totalTime) {
                    this.cancel(); // Dừng sau 10 giây
                    return;
                }

                // Tính toán hướng quay
                angle += increment;
                if (angle >= 360) {
                    angle = 0;
                }

                Vector direction = new Vector(Math.cos(Math.toRadians(angle)), 0, Math.sin(Math.toRadians(angle)));
                Location newLocation = armorStand.getLocation().setDirection(direction);
                armorStand.teleport(newLocation); // Đặt hướng quay mới cho ArmorStand

                time++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi 1 tick
    }

    public static void startParticles(Player player, String vitri, int size, int timeInSeconds) {
        // Tạo particles Redstone với màu đỏ
        Particle.DustOptions dust = new Particle.DustOptions(Color.RED, 0.7f); // Kích cỡ particle 1.0 (có thể điều chỉnh)

        // Lấy vị trí hiện tại của người chơi
        Location location = player.getLocation();

        switch (vitri.toLowerCase()) {
            case "lung":
                // Đặt particle phía sau lưng player
                Vector direction = player.getLocation().getDirection().normalize();
                location.add(direction.multiply(-1)); // Lùi ra phía sau lưng
                location.add(0, 1.5, 0); // Đặt particle ngang với lưng
                break;

            case "chan":
                // Đặt particle dưới chân player
                location.add(0, 0, 0); // Giảm chiều cao để đặt particle dưới chân
                break;

            default:
                // Nếu vị trí không hợp lệ, thoát khỏi hàm
                player.sendMessage("Vị trí không hợp lệ! Vui lòng chọn 'lung' hoặc 'chan'.");
                return;
        }

        // Tạo runnable để duy trì particles trong thời gian đã định
        new BukkitRunnable() {
            private int ticks = 0;
            private final int maxTicks = timeInSeconds * 20; // Chuyển đổi thời gian từ giây sang ticks (1 giây = 20 ticks)

            @Override
            public void run() {
                if (ticks >= maxTicks) {
                    cancel(); // Hủy runnable khi đã hết thời gian
                    return;
                }

                // Vẽ hình vuông với particles quanh vị trí đã xác định
                for (double x = -size; x <= size; x += 0.5) {
                    for (double z = -size; z <= size; z += 0.5) {
                        // Tạo particles trên các cạnh của hình vuông
                        player.getWorld().spawnParticle(Particle.DUST, location.clone().add(x, 0, size), 1, dust);
                        player.getWorld().spawnParticle(Particle.DUST, location.clone().add(x, 0, -size), 1, dust);
                        player.getWorld().spawnParticle(Particle.DUST, location.clone().add(size, 0, z), 1, dust);
                        player.getWorld().spawnParticle(Particle.DUST, location.clone().add(-size, 0, z), 1, dust);
                    }
                }

                ticks++; // Tăng số ticks đã trôi qua
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick (1L = 1 tick)
    }

    public static void startParticles2(Player player, int time) {
        int totalSteps = 100; // Tổng số bước trong hiệu ứng
        double stepHeight = 3.0 / totalSteps; // Chiều cao di chuyển mỗi bước (từ chân đến đầu)
        double radius = 1; // Bán kính vòng xoắn ốc
        int totalRotations = (int) (time * 2); // Tổng số vòng xoắn ốc dựa theo thời gian

        new BukkitRunnable() {
            int step = 0;

            @Override
            public void run() {
                if (step >= totalSteps || !player.isOnline()) {
                    cancel(); // Dừng lại khi hoàn thành hoặc khi người chơi rời mạng
                    return;
                }

                // Cập nhật vị trí bắt đầu của người chơi tại mỗi bước
                Location startLocation = player.getLocation().clone().subtract(0, 1, 0);
                double angle = Math.toRadians(step * (360.0 / totalSteps * totalRotations)); // Góc mỗi bước
                double x = radius * Math.cos(angle);
                double z = radius * Math.sin(angle);
                double y = startLocation.getY() + step * stepHeight;

                Location particleLocation = new Location(startLocation.getWorld(),
                        startLocation.getX() + x, y, startLocation.getZ() + z);

                player.getWorld().spawnParticle(Particle.DUST, particleLocation, 1, new Particle.DustOptions(Color.RED, 1)); // Hiển thị particles

                step++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, time * 20 / totalSteps); // Chạy theo thời gian đã cho
    }

    public static void drawHand(Player player, double scale) {
        World world = player.getWorld();
        Location eyeLoc = player.getEyeLocation();

        // Vị trí trung tâm (trước mặt người chơi)
        Location center = eyeLoc.clone().add(eyeLoc.getDirection().normalize().multiply(1.2 * scale));

        // Chiều dài mỗi ngón tay (scale tác động ở đây)
        double baseFingerLength = 0.6; // cơ bản
        double fingerLength = baseFingerLength * scale;
        int particlesPerFinger = (int) Math.max(20, 20 * scale); // mật độ particle cao hơn khi scale lớn

        // Vector gốc cho các ngón (đã phóng to theo scale)
        Vector[] fingerDirs = new Vector[]{
                new Vector(0.45 * scale, 0.12 * scale, 0.0 * scale),    // ngón cái (phía trái trong hệ to)
                new Vector(0.28 * scale, 0.2 * scale, 0.22 * scale),   // ngón trỏ
                new Vector(0.15 * scale, 0.24 * scale, 0.38 * scale),  // ngón giữa (dài nhất)
                new Vector(-0.08 * scale, 0.2 * scale, 0.28 * scale),  // ngón áp út
                new Vector(-0.28 * scale, 0.12 * scale, 0.14 * scale)  // ngón út
        };

        // Màu particle (màu da)
        Particle.DustOptions color = new Particle.DustOptions(Color.fromRGB(255, 210, 170), (float) (1.2f * scale));

        // Lớp particle để làm "dày" ngón (vẽ 2 layer với offset nhẹ)
        double thicknessOffset = 0.03 * scale;

        // Góc xoay từ hướng nhìn của player
        float yaw = eyeLoc.getYaw();
        float pitch = eyeLoc.getPitch();

        // Chuyển sang radian (hàm rotateVector dùng yawRad, pitchRad)
        double yawRad = Math.toRadians(-yaw - 90);
        double pitchRad = Math.toRadians(-pitch);

        // Vẽ từng ngón, với 2 layer để dày hơn
        for (Vector dir : fingerDirs) {
            Vector baseRotated = rotateVector(dir.clone(), yawRad, pitchRad);
            // layer chính
            for (int i = 0; i <= particlesPerFinger; i++) {
                double t = (double) i / particlesPerFinger;
                Location point = center.clone().add(baseRotated.clone().multiply(t * fingerLength));
                world.spawnParticle(Particle.DUST, point, 1, color);
            }
            // layer phụ (bên cạnh) tạo cảm giác dày - offset theo vector ngang
            Vector sideOffset = baseRotated.clone().crossProduct(new Vector(0, 1, 0)).normalize().multiply(thicknessOffset);
            for (int i = 0; i <= particlesPerFinger; i++) {
                double t = (double) i / particlesPerFinger;
                Location point = center.clone().add(baseRotated.clone().multiply(t * fingerLength)).add(sideOffset);
                world.spawnParticle(Particle.DUST, point, 1, color);
            }
        }

        // Lòng bàn tay: làm 2 vòng quanh center (ngoài + trong) để to hơn
        double palmRadius = 0.18 * scale;
        double palmInnerRadius = 0.09 * scale;
        int palmSteps = (int) Math.max(20, 20 * scale);
        for (int step = 0; step < palmSteps; step++) {
            double angle = (Math.PI * 2) * step / palmSteps;
            double x = Math.cos(angle) * palmRadius;
            double z = Math.sin(angle) * palmRadius;
            Vector circle = new Vector(x, -0.06 * scale, z);
            Vector rotated = rotateVector(circle, yawRad, pitchRad);
            Location palmPoint = center.clone().add(rotated);
            world.spawnParticle(Particle.DUST, palmPoint, 1, color);
        }
        for (int step = 0; step < palmSteps; step++) {
            double angle = (Math.PI * 2) * step / palmSteps;
            double x = Math.cos(angle) * palmInnerRadius;
            double z = Math.sin(angle) * palmInnerRadius;
            Vector circle = new Vector(x, -0.06 * scale, z);
            Vector rotated = rotateVector(circle, yawRad, pitchRad);
            Location palmPoint = center.clone().add(rotated);
            world.spawnParticle(Particle.DUST, palmPoint, 1, color);
        }

        // Một vài điểm ngẫu nhiên ở lòng tay để lấp đầy
        int fill = (int) (10 * scale);
        for (int i = 0; i < fill; i++) {
            double rx = (Math.random() - 0.5) * palmInnerRadius * 2;
            double rz = (Math.random() - 0.5) * palmInnerRadius * 2;
            Vector rand = new Vector(rx, -0.05 * scale, rz);
            Vector rotated = rotateVector(rand, yawRad, pitchRad);
            world.spawnParticle(Particle.DUST, center.clone().add(rotated), 1, color);
        }
    }

    // Hàm xoay vector theo yaw & pitch (giữ nguyên của bạn)
    private static Vector rotateVector(Vector v, double yaw, double pitch) {
        double cosYaw = Math.cos(yaw);
        double sinYaw = Math.sin(yaw);
        double cosPitch = Math.cos(pitch);
        double sinPitch = Math.sin(pitch);

        double x = v.getX();
        double y = v.getY();
        double z = v.getZ();

        // Xoay theo yaw (trục Y)
        double x1 = x * cosYaw - z * sinYaw;
        double z1 = x * sinYaw + z * cosYaw;

        // Xoay theo pitch (trục X)
        double y2 = y * cosPitch - z1 * sinPitch;
        double z2 = y * sinPitch + z1 * cosPitch;

        return new Vector(x1, y2, z2);
    }
    public void test(Player player){
        Location effectLoc = player.getLocation().add(0, 1.0, 0);

// ===== FIREWORK-LIKE BURST EFFECT =====
        int points = 60;
        double radius = 0.2;

//        for (int i = 0; i < 6; i++) {
//
//            double currentRadius = radius + (i * 0.25);
//
//            for (int j = 0; j < points; j++) {
//                double angle = 2 * Math.PI * j / points;
//
//                double x = Math.cos(angle) * currentRadius;
//                double z = Math.sin(angle) * currentRadius;
//
//                Location particleLoc = effectLoc.clone().add(x, 0, z);
//
//                player.getWorld().spawnParticle(
//                        Particle.DUST,
//                        particleLoc,
//                        1,
//                        new Particle.DustOptions(Color.WHITE, 1.5f)
//                );
//            }
//        }

// burst outward particles
        player.getWorld().spawnParticle(
                Particle.FIREWORK,
                effectLoc,
                10,
                0.2,
                0.2,
                0.2,
                0.20
        );

//        player.getWorld().spawnParticle(
//                Particle.ENCHANTED_HIT,
//                effectLoc,
//                25,
//                0.3,
//                0.3,
//                0.3,
//                0.2
//        );

    }
    //Test call mob
//    public void test(Player player, Location location) {
//        Pig pig = location.getWorld().spawn(location, Pig.class);
//        ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(pig);
//        ActiveModel activeModel = ModelEngineAPI.createActiveModel("lr_gryffin");
//        modeledEntity.addModel(activeModel, true);
//
//    }

}
