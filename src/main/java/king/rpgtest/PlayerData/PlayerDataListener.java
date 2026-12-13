package king.rpgtest.PlayerData;

import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import io.lumine.mythic.bukkit.events.MythicMobLootDropEvent;
import king.rpgtest.ItemSystem.ItemListener;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyGui;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.Camfires.CampfireData;
import king.rpgtest.PlayerData.Camfires.CampfireManager;
import king.rpgtest.PlayerGUI.PlayerGuiStats;
import king.rpgtest.QuestsSystem.QuestsGui;
import king.rpgtest.QuestsSystem.QuestsGuiListener;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.SkillListener;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.CircleEffect;
import king.rpgtest.effect.EffectManager;
import king.rpgtest.effect.SlashEffect;
import king.rpgtest.effect.VongTronBungRa;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlayerDataListener implements Listener {

    private final JavaPlugin plugin;
    private final PartyManager partyManager;
    private final ItemManager itemManager;

    private int hologramCounter = 0; // Đặt biến đếm ở mức độ lớp
    public static HashSet<UUID> phanDmg = new HashSet<>();
    private final Map<UUID, UUID> recentKillers = new HashMap<>();       // entityId -> killerId
    private final Map<UUID, UUID> dropOwnershipMap = new HashMap<>();    // itemId -> playerId
    private final Map<UUID, Long> parryWindow = new HashMap<>();


    public PlayerDataListener(Main plugin, PartyManager partyManager, ItemManager itemManager) {
        this.plugin = plugin;
        this.partyManager = partyManager;
        this.itemManager = itemManager;
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs(); // Tạo thư mục và các thư mục con nếu cần
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerDataManager.loadPlayerData(player);
        if (!player.isOnline()) return;
        if (king.rpgtest.SelectCharacter.CharacterListener.requiresSelection(player)) {
            Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
                if (player.isOnline() && king.rpgtest.SelectCharacter.CharacterListener.requiresSelection(player))
                    king.rpgtest.SelectCharacter.CharacterManager.openCharacterGUI(player);
            });
            return;
        }
        if (PlayerDataManager.getCharacterData(player) == null) {
            player.kickPlayer("Không thể tải dữ liệu nhân vật. Vui lòng liên hệ quản trị viên.");
            return;
        }

        UUID playerUUID = player.getUniqueId();

        if (PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
            CharacterData playerData = PlayerDataManager.getCharacterData(player);

            // Lấy giá trị từ cache và đặt cho người chơi
            int currentHP = playerData.getCURRENTHP();
            int maxHP = playerData.getMAXHP();

            int currentMP = playerData.getCURRENTMP();
            int maxMP = playerData.getMAXMP();

            int level = playerData.getLEVEL();
            int exp = playerData.getEXP();
            int expRequiredForNextLevel = playerData.getExpRequirementForLevel();

            // Kiểm tra expRequiredForNextLevel
            float expPercent = 0;
            if (expRequiredForNextLevel > 0) {
                expPercent = (float) exp / expRequiredForNextLevel;
            }

            int speed = playerData.getSTATS().getSPD();

            // Cập nhật cấp độ và thanh EXP của người chơi
            player.setLevel(level);
            player.setExp(expPercent);
            player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(maxHP);
            player.setHealth(Math.min(player.getMaxHealth(), currentHP));
            player.setHealthScale(20.0);
            player.setHealthScaled(true);

            PlayerDataManager.setPlayerSpeed(player, speed);
            updateMP(player, currentMP, maxMP);
        }

        setNametag(player);
//        updateActionBar(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        ItemListener.clearhash(player);

        // Kiểm tra xem PlayerData của người chơi đã được tải lên hay không
        if (PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
            // Truy xuất PlayerData từ cache
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
            int currentCharacterId = playerData.getLastCharacterSelect();

            // Inventory serialization must run on the server thread.
            PlayerDataManager.savePlayerData(playerData, currentCharacterId);
        }

    }

    public static void startMPRegenerationTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Lặp qua tất cả người chơi trực tuyến và hồi mana cho họ
                for (Player player : Bukkit.getOnlinePlayers()) {
                    // Lấy PlayerData từ cache
                    CharacterData playerData = PlayerDataManager.getCharacterData(player);
                    if (playerData != null) {
                        // Gọi phương thức consumeFoodToRestoreMP với foodLevel của người chơi
                        int foodLevel = player.getFoodLevel();
                        playerData.consumeFoodToRestoreMP(foodLevel, player, playerData);
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 20, 20); // Chạy mỗi 1 giây (20 ticks)
    }

    public static void startHPRegenTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    double currentHP = player.getHealth();
                    double maxHP = player.getAttribute(Attribute.MAX_HEALTH).getValue();

                    if (currentHP >= maxHP) continue;

                    CharacterData data = PlayerDataManager.getCharacterData(player);
                    if (data != null) {
                        data.autoRegenHP(player, data);
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 20L, 20L); // mỗi giây
    }



    // Phương thức cập nhật MP
    private void updateMP(Player player, int currentMP, int maxMP) {
        player.setSaturation((float) currentMP / maxMP); // Cập nhật saturation để hiển thị MP
    }

    public static void startAutoSaveTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Thông báo đang bắt đầu lưu
                Bukkit.broadcastMessage("Đang sao lưu dữ liệu của người chơi...");

                // Lưu dữ liệu của tất cả người chơi
                PlayerDataManager.saveAllPlayerDataToJson();

                // Thông báo lưu xong
                Bukkit.broadcastMessage("Sao lưu dữ liệu của người chơi đã hoàn thành.");
            }
            }.runTaskTimer(Main.getPlugin(), 20 * 60 * 30, 20 * 60 * 30); // Chạy mỗi 30 phút
        //}.runTaskTimerAsynchronously(Main.getPlugin(), 20 * 60 * 10, 20 * 60 * 10); // Chạy mỗi 10 phút
        //}.runTaskTimerAsynchronously(Main.getPlugin(), 20 * 60, 20 * 60); // chạy mỗi 1p
    }

    @EventHandler
    public void onExpChange(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        if(!PlayerDataManager.canReceiveRpgExp(player)){event.setAmount(0);return;}
        int baseExp = event.getAmount();
        if(baseExp<=0)return;
        boolean distributed=king.rpgtest.PartySystem.EncounterRewards.isDistributedExp(event);

        // ====== Party share ======
        double sharePercent = 0.10; // 10%
        int expToShare = (int) (baseExp * sharePercent);

        if(!distributed&&expToShare>0)for (Player member : PartyManager.getPartyMembers(player)) {
            if (PlayerDataManager.canReceiveRpgExp(member)&&!member.equals(player)
                    && member.getWorld().equals(player.getWorld())
                    && member.getLocation().distance(player.getLocation()) <= 30) {

                PlayerDataManager.updatePlayerExpAndLevel(member, expToShare);
                PlayerDataManager.showHologram(member, "exp", expToShare);
            }
        }

        // ====== Bonus cá nhân (XPBONUS) ======
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int xpBonus = playerData.getSTATS().getXPBONUS();
        int finalExp = baseExp;

        if (xpBonus > 0) {
            double bonusRate = xpBonus * 0.10 / 100.0; // 10 xpbonus = +1%
            int bonusExp = (int) (baseExp * bonusRate);
            finalExp += bonusExp;
        }

        // ====== Bonus từ lửa trại ======
        List<Player> partyMembers = PartyManager.getPartyMembers(player);
        double radius = 20.0;

        if (partyMembers == null || partyMembers.size() <= 1) {
            // --- Không có party: chỉ check campfire của chính chủ ---
            CampfireData campfire = CampfireManager.getCampfire(player.getUniqueId());
            if (campfire != null && campfire.getCampfireEntity() != null && campfire.getCampfireEntity().isValid()) {
                if (player.getWorld().equals(campfire.getCampfireEntity().getWorld())
                        && player.getLocation().distance(campfire.getCampfireEntity().getLocation()) <= radius) {

                    int campfireBonus = (int) (finalExp * 0.20); // +20%
                    finalExp += campfireBonus;
                    PlayerDataManager.showHologram(player, "exp", campfireBonus);
                }
            }
        } else {
            // --- Có party: chỉ cần 1 campfire active ---
            CampfireData activeCampfire = null;

            for (Player member : partyMembers) {
                CampfireData campfire = CampfireManager.getCampfire(member.getUniqueId());
                if (campfire != null && campfire.getCampfireEntity() != null && campfire.getCampfireEntity().isValid()) {
                    activeCampfire = campfire;
                    break;
                }
            }

            if (activeCampfire != null) {
                for (Player member : partyMembers) {
                    if (PlayerDataManager.canReceiveRpgExp(member)&&(member.equals(player)||!distributed)&&member.getWorld().equals(activeCampfire.getCampfireEntity().getWorld())
                            && member.getLocation().distance(activeCampfire.getCampfireEntity().getLocation()) <= radius) {

                        int campfireBonus = (int) (finalExp * 0.20); // +20%
                        if (member.equals(player)) {
                            finalExp += campfireBonus; // tăng cho người nhặt exp
                        } else {
                            PlayerDataManager.updatePlayerExpAndLevel(member, campfireBonus);
                        }
                        PlayerDataManager.showHologram(member, "exp", campfireBonus);
                    }
                }
            }
        }

        // set exp cuối cùng cho người nhặt
        event.setAmount(finalExp);
        PlayerDataManager.showHologram(player, "exp", finalExp);
    }


    @EventHandler
    public void onPlayerLevelup(PlayerLevelChangeEvent event) {
        Player player = event.getPlayer();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        if(!PlayerDataManager.canReceiveRpgExp(player)||playerData==null)return;
        // Cập nhật cấp độ của người chơi
        if(player.getLevel()!=playerData.getLEVEL())player.setLevel(playerData.getLEVEL());
        updateNametag(player);
        // Tính toán EXP yêu cầu cho cấp độ tiếp theo
        int requiredExp = playerData.getExpRequirementForLevel();

        // Tính toán tiến trình kinh nghiệm
        int currentExp = playerData.getEXP();

        // Tính toán tiến trình
        double progress;
        if (requiredExp == 0) {
            progress = 1.0; // Hoàn thành cấp độ nếu không yêu cầu kinh nghiệm thêm
        } else {
            progress = (double) currentExp / requiredExp;
        }

// Đảm bảo giá trị tiến trình nằm trong khoảng từ 0.0 đến 1.0
        if (progress < 0.0) {
            progress = 0.0;
        } else if (progress > 1.0) {
            progress = 1.0;
        }

// Thiết lập tiến trình kinh nghiệm
        player.setExp((float) progress);
    }

    public static void setNametag(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = scoreboard.getTeam(player.getName());
        if (team == null) {
            team = scoreboard.registerNewTeam(player.getName());
            team.addEntry(player.getName());
        }

        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if (playerData == null) return;
        int level = playerData.getLEVEL(); // Lấy cấp độ của người chơi
        String playerClass = playerData.getCLASS(); // Lấy lớp của người chơi

        // Thêm màu vào cấp độ
        String coloredLevel = PlayerDataManager.ColorLevel(level);

        // Tạo prefix với màu lớp và cấp độ
        String prefix = ChatColor.translateAlternateColorCodes('&', "&7[" + PlayerDataManager.displayClass(playerClass) + "&7] [" + coloredLevel + "&7] ");
        team.setPrefix(prefix);

        // Đảm bảo rằng người chơi không va chạm với nhau
        team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
    }

    public static void updateNametag(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        Team team = player.getScoreboard().getTeam(player.getName());

        if (team == null) return; // Đảm bảo team tồn tại

        int newLevel = playerData.getLEVEL();
        String newClass = playerData.getCLASS();
        String coloredLevel = PlayerDataManager.ColorLevel(newLevel);

        // Tạo prefix mới
        String newPrefix = ChatColor.translateAlternateColorCodes('&', "&7[" + PlayerDataManager.displayClass(newClass) + "&7] [" + coloredLevel + "&7] ");

        // Chỉ cập nhật nếu có thay đổi
        if (!team.getPrefix().equals(newPrefix)) {
            team.setPrefix(newPrefix);
        }
    }

    @EventHandler
    public void onHPRegen(EntityRegainHealthEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            int amountHealed = (int) event.getAmount(); // Corrected variable name

            // Sử dụng hàm showHologram
            PlayerDataManager.showHologram(player, "buff", amountHealed);
        }
    }

    @EventHandler
    public void onDropItem(PlayerDropItemEvent event){
        event.setCancelled(true);
    }
    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager)) return;
        if (event.getCause()!=EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        if (!CastManager.isCasting(damager.getName())) return;
        event.setCancelled(true);
        king.rpgtest.SkillSystem.Cast.CastInput.accept(damager,"L","attack");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAnyPlayerAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;

        Player player = (Player) event.getDamager();

        // Ngăn toàn bộ đánh thường của player (chỉ giữ lại skill hoặc custom damage nếu có phân biệt)
        if (event.getDamager() instanceof Player && event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK) {
            event.setCancelled(true);
//            player.sendMessage("§cĐánh thường bị vô hiệu hóa. Sử dụng kỹ năng!");
        }
    }

    public static void startInventoryCheckTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (PlayerDataManager.getCharacterData(player) == null) continue;
                    Inventory inventory = player.getInventory();
                    if (inventory.getType() == InventoryType.PLAYER) {
                        checkAndPlaceItem(inventory, 13, player); // Checking slot 13 (14th slot, 0-based index)
                        checkAndPlaceItem(inventory, 14, player);
                        checkAndPlaceItem(inventory, 15, player);
                        checkAndPlaceItem(inventory, 16, player);
                        checkAndPlaceItem(inventory, 17, player);
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // Runs every second (20 ticks)
    }

    public static void checkAndPlaceItem(Inventory inventory, int slot, Player player) {
        ItemStack currentItem = inventory.getItem(slot);
        String warn = "Vui lòng không cầm item rồi ấn vào";
        if (slot == 13) {
            String formattedBalance = Main.getEconomy() == null ? "N/A" : PlayerDataManager.formatBalance(PlayerDataManager.getPlayerMoney(player));
            if (currentItem == null || currentItem.getType() == Material.AIR) {
                ItemStack item = new ItemStack(Material.PAPER);

                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("Túi tiền: " + formattedBalance + "$");
                    List<String> lore = new ArrayList<>();
                    lore.add("GCoins: " + (Main.getPlayerPoints() == null ? "N/A" : PlayerDataManager.getPlayerPoints(player)));
                    lore.add("");
                    lore.add(warn);
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
                inventory.setItem(slot, item);
            } else {
                ItemMeta meta = currentItem.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("Túi tiền: " + formattedBalance + "$");
                    List<String> lore = new ArrayList<>();
                    lore.add("GCoins: " + (Main.getPlayerPoints() == null ? "N/A" : PlayerDataManager.getPlayerPoints(player)));
                    lore.add("");
                    lore.add(warn);
                    meta.setLore(lore);
                    currentItem.setItemMeta(meta);
                }
            }
        } else if (slot == 14) {
            if (currentItem == null || currentItem.getType() == Material.AIR) {
                ItemStack item = new ItemStack(Material.PAPER);

                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("Thông tin cá nhân");
                    List<String> lore = new ArrayList<>();
                    lore.add("");
                    lore.add(warn);
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
                inventory.setItem(slot, item);
            }
        } else if (slot == 15) {
            if (currentItem == null || currentItem.getType() == Material.AIR) {
                ItemStack item = new ItemStack(Material.PAPER);

                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("Nhiệm vụ");
                    List<String> lore = new ArrayList<>();
                    lore.add("");
                    lore.add(warn);
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
                inventory.setItem(slot, item);
            }
        } else if (slot == 16) {
            if (currentItem == null || currentItem.getType() == Material.AIR) {
                ItemStack item = new ItemStack(Material.PAPER);

                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("Party");
                    List<String> lore = new ArrayList<>();
                    lore.add("");
                    lore.add(warn);
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
                inventory.setItem(slot, item);
            }
        }else if (slot == 17) {
            if (currentItem == null || currentItem.getType() == Material.AIR) {
                ItemStack item = new ItemStack(Material.PAPER);

                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("Bang hội");
                    List<String> lore = new ArrayList<>();
                    lore.add("");
                    lore.add(warn);
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
                inventory.setItem(slot, item);
            }
        }
    }

    @EventHandler
    public void onClickInventoryCuaPlayer(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();

        if (event.getClickedInventory() != null && event.getClickedInventory().equals(player.getInventory())) {
            int slot = event.getSlot();

            // Chỉ xử lý khi slot thuộc [13..17]
            if (slot < 13 || slot > 17) return;

            event.setCancelled(true);
            ItemStack cursor = event.getCursor();

            // Nếu đang cầm item → trả lại inventory
            if (cursor != null && cursor.getType() != Material.AIR) {
                HashMap<Integer, ItemStack> leftovers = player.getInventory().addItem(cursor);
                event.setCursor(null);
                leftovers.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
            } else {
                // Không cầm item → xoá item "ảo" nếu có
                event.setCursor(null);
            }

            // Xử lý từng slot
            switch (slot) {
                case 13:
                    return;

                case 14:
                    player.closeInventory();
                    PlayerGuiStats.openStatsGUI(player, player);
                    return;

                case 15:
                    player.closeInventory();
                    player.performCommand("quests");
                    return;

                case 16:
                    if (!partyManager.isPlayerInAnyParty(player)) {
                        player.sendMessage(PartyManager.prefix + "Bạn không ở trong party nào cả!");
                        return;
                    }

                    UUID leaderUUID = partyManager.getLeaderUUIDByPlayer(player);
                    if (leaderUUID != null) {
                        Player leader = Bukkit.getPlayer(leaderUUID);
                        if (leader != null) {
                            List<Player> partyMembers = partyManager.getPartyLeader(leader);
                            player.closeInventory();
                            PartyGui.openPartyGui(player, partyMembers);
                        } else {
                            player.sendMessage(PartyManager.prefix + "Không tìm thấy thông tin về nhóm của bạn.");
                        }
                    } else {
                        player.sendMessage(PartyManager.prefix + "Không tìm thấy thông tin về nhóm của bạn.");
                    }
                    return;

                case 17:
                    player.closeInventory();
                    boolean success = player.performCommand("g info");
                    return;
            }
        }
    }

    @EventHandler
    public void onQuitKhiCoBuff(PlayerQuitEvent event){
        Player player = event.getPlayer();
        if(Buff.hasAnyBuff(player)){
            Buff.removeAllBuffs(player);
        }
    }

    @EventHandler
    public void onSneakParry(PlayerToggleSneakEvent e) {
        if (!e.isSneaking()) return;

        Player player = e.getPlayer();
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        //player.sendMessage("§7[DEBUG] Sneak detected at: " + now);

        if (parryWindow.containsKey(uuid)) {
            long expireTime = parryWindow.get(uuid);

            //player.sendMessage("§7[DEBUG] Existing parry expire at: " + expireTime);

            if (expireTime > now) {
               //player.sendMessage("§c[DEBUG] Parry still active. Remaining: "
                 //       + (expireTime - now) + "ms");
                return;
            }
        }

        // ⚠ FIX: nếu muốn 0.3s thì phải là 300ms
        long parryDuration = 500;
        long expireAt = now + parryDuration;

        parryWindow.put(uuid, expireAt);

        //player.sendMessage("§a[DEBUG] Parry window OPEN until: " + expireAt);

//        player.getWorld().spawnParticle(
//                Particle.SWEEP_ATTACK,
//                player.getLocation().add(0, 1.0, 0),
//                1, 0, 0, 0, 0
//        );

//        player.getWorld().spawnParticle(
//                Particle.CRIT,
//                player.getLocation().add(0, 1.2, 0),
//                6, 0.25, 0.25, 0.25, 0
//        );

//        player.playSound(player.getLocation(),
//                Sound.ITEM_ARMOR_EQUIP_IRON, 0.6f, 1.6f);
    }


    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onParryAnyDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        long now = System.currentTimeMillis();

        // ===== CHECK PARRY WINDOW =====
        Long until = parryWindow.get(player.getUniqueId());
        if (until == null || now > until) return; // không parry thì bỏ qua

        // ===== CHECK VŨ KHÍ =====
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType() == Material.AIR || !ItemManager.checkAndWarn(player, item)) {
            player.sendMessage("§c[PARRY FAIL] Không cầm vũ khí hợp lệ");
            parryWindow.remove(player.getUniqueId());
            return;
        }

        boolean parrySuccess = false;

        /* ================= PROJECTILE ================= */
        if (event.getDamager() instanceof Projectile proj) {

            org.bukkit.util.Vector projDir = proj.getVelocity().normalize();
            org.bukkit.util.Vector toPlayer = player.getLocation().toVector()
                    .subtract(proj.getLocation().toVector())
                    .normalize();

            double dot = projDir.dot(toPlayer);

            if (dot >= 0.6) {
                // ===== SUCCESS =====
                parrySuccess = true;

                event.setCancelled(true);
                event.setDamage(0);

                proj.setVelocity(proj.getVelocity().multiply(-1.1));
                proj.setShooter(player);

                Location effectLoc = player.getLocation().add(0, 1.0, 0);
                EffectManager.VongTronBungRa(
                        player,
                        effectLoc,
                        1.6,
                        0.35,
                        32,
                        Color.AQUA,
                        10
                );
                //player.sendMessage("§e[DAMAGE EVENT FIRED]");
                player.playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1f, 2f);
            }
        }

        /* ================= MELEE ================= */
        else if (event.getDamager() instanceof LivingEntity mob && !(mob instanceof Player)) {

            if (PlayerDataManager.isInFront(player, mob, 1.5)) {
                // ===== SUCCESS =====
                parrySuccess = true;

                event.setCancelled(true);
                event.setDamage(0);

                // knockback nhẹ nhưng rõ ràng
                Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {

                    org.bukkit.util.Vector direction = mob.getLocation().toVector()
                            .subtract(player.getLocation().toVector())
                            .normalize();

                    org.bukkit.util.Vector knockback = direction.multiply(0.6); // lực ngang
                    knockback.setY(0.25); // lực bật lên nhẹ

                    mob.setVelocity(new org.bukkit.util.Vector(0, 0, 0)); // reset trước
                    mob.setVelocity(knockback);

                }, 1L);

                Location effectLoc = player.getLocation().add(0, 1.0, 0);
                player.getWorld().spawnParticle(
                        Particle.FIREWORK,
                        effectLoc,
                        10,
                        0.2,
                        0.2,
                        0.2,
                        0.20
                );

                player.playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1f, 1.6f);
            }
        }
//
//        // ===== KẾT QUẢ CUỐI =====
//        if (parrySuccess) {
//            player.sendMessage("§a[PARRY SUCCESS]");
//        } else {
//            player.sendMessage("§c[PARRY FAIL]");
//        }

        // parry chỉ dùng 1 lần
        parryWindow.remove(player.getUniqueId());
    }


    @EventHandler
    public void onMythicDamage(io.lumine.mythic.bukkit.events.MythicDamageEvent e) {
        if (!(e.getTarget() instanceof Player player)) return;

        Long until = parryWindow.get(player.getUniqueId());
        if (until == null || System.currentTimeMillis() > until) return;

        e.setCancelled(true);
    }

}
