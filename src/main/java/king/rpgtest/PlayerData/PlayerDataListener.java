package king.rpgtest.PlayerData;

import eu.decentsoftware.holograms.api.holograms.Hologram;
import king.rpgtest.ItemSystem.ItemListener;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyGui;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerGUI.PlayerGuiStats;
import king.rpgtest.QuestsSystem.QuestsGui;
import king.rpgtest.QuestsSystem.QuestsGuiListener;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.effect.SlashEffect;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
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
    private final HashMap<UUID, Long> lastPressed = new HashMap<>(); // Lưu thời gian nhấn phím
    private final long DOUBLE_TAP_TIME = 300; // Thời gian tối đa để nhấn phím hai lần (millisecond)
    public static HashSet<UUID> phanDmg = new HashSet<>();

    public PlayerDataListener(JavaPlugin plugin, PartyManager partyManager, ItemManager itemManager) {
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

        UUID playerUUID = player.getUniqueId();

        if (PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);

            // Lấy giá trị từ cache và đặt cho người chơi
            int currentHP = playerData.getCURRENTHP();
            int maxHP = playerData.getMAXHP();

            int currentMP = playerData.getCURRENTMP();
            int maxMP = playerData.getMAXMP();

            int level = playerData.getLEVEL();
            int exp = playerData.getEXP();
            int expRequiredForNextLevel = playerData.getEXPRequiredForNextLevel();

            // Kiểm tra expRequiredForNextLevel
            float expPercent = 0;
            if (expRequiredForNextLevel > 0) {
                expPercent = (float) exp / expRequiredForNextLevel;
            }

            int speed = playerData.getStats().getSPD();

            // Cập nhật cấp độ và thanh EXP của người chơi
            player.setLevel(level);
            player.setExp(expPercent);
            player.setMaxHealth(maxHP);
            player.setHealth(currentHP);
            player.setHealthScale(20.0); // Đảm bảo rằng healthScale được thiết lập đúng để tránh các biểu tượng sức khỏe bị trùng lặp

            PlayerDataManager.setPlayerSpeed(player, speed);
            updateMP(player, currentMP, maxMP);
        }

        setNametag(player);
        updateActionBar(player);
    }


    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        QuestsGuiListener.removeScoreboard(player);
        ItemListener.clearhash(player);

        // Kiểm tra xem PlayerData của người chơi đã được tải lên hay không
        if (PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
            // Truy xuất PlayerData từ cache
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);

            // Sử dụng ExecutorService để thực hiện lưu trữ dữ liệu bất đồng bộ
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.submit(() -> {
                PlayerDataManager.savePlayerData(playerData); // Sử dụng PlayerData thay vì Player
                executor.shutdown();
            });
        }

    }

    // Phương thức cập nhật action bar với thông tin về máu và mana
    private void updateActionBar(Player player) {
        // Lấy thông tin từ cache của người chơi
        UUID playerUUID = player.getUniqueId();
        if (PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
            int currentHP = (int) player.getHealth();
            int maxHP = playerData.getMAXHP();
            int currentMP = playerData.getCURRENTMP();
            int maxMP = playerData.getMAXMP();
            int currentLevel = playerData.getLEVEL();
            int currentExp = playerData.getEXP();
            int expRequiredForNextLevel = playerData.getEXPRequiredForNextLevel();
            int str = playerData.getStats().getSTR();
            // Tạo chuỗi action bar với dòng mới
            String actionBarMessage = "STR: " + str + "§c❤ HP: §f" + currentHP + "/" + maxHP +
                    " §9❈ MP: §f" + currentMP + "/" + maxMP;
                    /*+ " §6Level: §f" + currentLevel +
                    " §bEXP: §f" + currentExp + "/" + expRequiredForNextLevel;*/

            // Gửi action bar cho người chơi
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(actionBarMessage));
        }
    }

    public static void startActionBarUpdateTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    // Lấy thông tin từ cache của người chơi
                    UUID playerUUID = player.getUniqueId();
                    if (PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
                        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
                        int currentHP = (int) player.getHealth();
                        int maxHP = playerData.getMAXHP();
                        int currentMP = playerData.getCURRENTMP();
                        int maxMP = playerData.getMAXMP();
                        int currentLevel = playerData.getLEVEL();
                        int currentExp = playerData.getEXP();
                        int expRequiredForNextLevel = playerData.getEXPRequiredForNextLevel();
                        int str = playerData.getStats().getSTR();
                        /// Tạo chuỗi action bar với dòng mới
                        String actionBarMessage = "STR: " + str + "§c❤ HP: §f" + currentHP + "/" + maxHP +
                                " §9❈ MP: §f" + currentMP + "/" + maxMP;
                                /*+ " §6Level: §f" + currentLevel +
                                " §bEXP: §f" + currentExp + "/" + expRequiredForNextLevel;*/

                        // Gửi action bar cho người chơi
                        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(actionBarMessage));
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 20, 20); // Chạy mỗi tick (mỗi giây)
    }

    public static void startMPRegenerationTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Lặp qua tất cả người chơi trực tuyến và hồi mana cho họ
                for (Player player : Bukkit.getOnlinePlayers()) {
                    // Lấy PlayerData từ cache
                    PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                    if (playerData != null) {
                        // Gọi phương thức consumeFoodToRestoreMP với foodLevel của người chơi
                        int foodLevel = player.getFoodLevel();
                        playerData.consumeFoodToRestoreMP(foodLevel, player);
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 60, 60); // Chạy mỗi tick (mỗi giây)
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
                for (Player player : Bukkit.getOnlinePlayers()) {
                    PlayerDataManager.saveAllPlayerDataToJson();
                }

                // Thông báo lưu xong
                Bukkit.broadcastMessage("Sao lưu dữ liệu của người chơi đã hoàn thành.");
            }
            }.runTaskTimerAsynchronously(Main.getPlugin(), 20 * 60 * 30, 20 * 60 * 30); // Chạy mỗi 30 phút
        //}.runTaskTimerAsynchronously(Main.getPlugin(), 20 * 60 * 10, 20 * 60 * 10); // Chạy mỗi 10 phút
        //}.runTaskTimerAsynchronously(Main.getPlugin(), 20 * 60, 20 * 60); // chạy mỗi 1p

    }

    @EventHandler
    public void onExpChange(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        int totalExpChange = event.getAmount();

        // Tính toán tỷ lệ exp cần chia cho mỗi thành viên trong nhóm
        double expPercentage = 0.10; // 2% exp
        int expToShare = (int) (totalExpChange * expPercentage); // Tính exp cần chia sẻ
        for (Player member : partyManager.getPartyMembers(player)) {
            // Loại bỏ việc chia sẻ exp cho chính người gửi
            if (member.equals(player)) {
                continue;
            }
            // Kiểm tra khoảng cách giữa người chơi gửi và thành viên trong nhóm
            double distance = player.getLocation().distance(member.getLocation());
            if (distance <= 30) { // Nếu khoảng cách nhỏ hơn hoặc bằng 30m
                // Gọi phương thức cập nhật kinh nghiệm và cấp độ của thành viên trong nhóm
                PlayerDataManager.updatePlayerExpAndLevel(member, expToShare);
                PlayerDataManager.showHologram(member, "exp", expToShare);
                // Gửi tin nhắn thông báo về số exp mà họ nhận được
                //member.sendMessage(ChatColor.GREEN + "Bạn đã nhận được " + expToShare + " exp.");
            } else {
                // Không chia sẻ exp nếu khoảng cách lớn hơn 30m
                //member.sendMessage(ChatColor.RED + "Bạn đang ở quá xa để nhận được exp từ thành viên " + player.getName());
            }
        }
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int xpBonus = playerData.getStats().getXPBONUS();
        if (xpBonus > 0){
            double xpBonusPercentage = xpBonus * 0.10 / 100.0;
            int bonusExp = (int) (totalExpChange * xpBonusPercentage);
            totalExpChange += bonusExp;
            PlayerDataManager.updatePlayerExpAndLevel(player, totalExpChange);
//            player.sendMessage("a");
//            player.sendMessage("Bonus: " + bonusExp);
        }else{
            PlayerDataManager.updatePlayerExpAndLevel(player, totalExpChange);
            //player.sendMessage("b");
        }
        PlayerDataManager.showHologram(player, "exp", totalExpChange);
    }

    @EventHandler
    public void onPlayerLevelup(PlayerLevelChangeEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

        // Cập nhật cấp độ của người chơi
        player.setLevel(playerData.getLEVEL());
        updateNametag(player);
        // Tính toán EXP yêu cầu cho cấp độ tiếp theo
        int requiredExp = playerData.getEXPRequiredForNextLevel();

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

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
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
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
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

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        // Nếu người gây sát thương là Player
        if (event.getDamager() instanceof Player) {
            handlePlayerDamage(event);
        }
        // Nếu thực thể bị tấn công là Player và kẻ tấn công không phải là Player
        else if (event.getEntity() instanceof Player) {
            handleNonPlayerDamage(event);
        }
    }

    private void handlePlayerDamage(EntityDamageByEntityEvent event) {
        Player damager = (Player) event.getDamager();
//        damager.sendMessage("1");
        LivingEntity victim = (LivingEntity) event.getEntity();

        // Lấy lượng sát thương và làm tròn số
        double rawDamage = event.getDamage();
        double adjustedDamage = PlayerDataManager.getPlayerDamage(damager, rawDamage, victim);
        BigDecimal roundedDamage = BigDecimal.valueOf(adjustedDamage).setScale(1, RoundingMode.HALF_UP);
        int displayDamage = roundedDamage.intValue();

        // Kiểm tra nếu nạn nhân có trong phanDmg không
        if (PlayerDataListener.phanDmg.contains(victim.getUniqueId())) {
            // Gây sát thương cho chính người gây sát thương
            damager.damage(adjustedDamage);
            PlayerDataManager.showHologram(damager, "attack", displayDamage);
            return; // Kết thúc hàm
        }

        // Nếu nạn nhân là một Player
        if (victim instanceof Player) {
            Player victimPlayer = (Player) victim;
            List<Player> partyMembers = PartyManager.getPartyMembers(damager);
            if (partyMembers.contains(victimPlayer)) {
                event.setCancelled(true); // Không gây sát thương
                return;
            }
        }

        // Hiển thị hologram và áp dụng sát thương cuối cùng
        if (!event.isCancelled()) {
            PlayerDataManager.showHologram(victim, "attack", displayDamage);
        }

        event.setDamage(roundedDamage.doubleValue());
        // Giảm độ bền của vật phẩm trong tay người chơi
        if (victim instanceof Player){
            itemManager.setDurabilityItem(damager, damager.getItemInHand());
            reduceArmorDurability((Player) victim);
        }

    }

    private void handleNonPlayerDamage(EntityDamageByEntityEvent event) {
        Player player = (Player) event.getEntity(); // Người chơi bị tấn công
        double rawDamage = event.getDamage();

        // Làm tròn sát thương
        BigDecimal roundedDamage = BigDecimal.valueOf(rawDamage).setScale(1, RoundingMode.HALF_UP);
        int displayDamage = roundedDamage.intValue();

        // Kiểm tra xem player có trong phanDmg không
        if (PlayerDataListener.phanDmg.contains(player.getUniqueId())) {
            // Gây sát thương cho kẻ tấn công (damager)
            if (event.getDamager() instanceof LivingEntity) {
                LivingEntity damager = (LivingEntity) event.getDamager();
                damager.damage(rawDamage); // Gây sát thương cho kẻ tấn công
                PlayerDataManager.showHologram(damager, "attack", displayDamage); // Hiển thị hologram cho kẻ tấn công
            }

            event.setCancelled(true); // Ngăn chặn sát thương từ player
            return; // Kết thúc hàm
        }

        // Hiển thị hologram sát thương
        if (!event.isCancelled()) {
            PlayerDataManager.showHologram(player, "attack", displayDamage);
        }

        reduceArmorDurability(player);
    }


    private void reduceArmorDurability(Player player) {
        ItemStack[] armorContents = player.getInventory().getArmorContents();
        Random random = new Random();

        // Giảm độ bền của từng món giáp
        for (int i = 0; i < armorContents.length; i++) {
            ItemStack armorItem = armorContents[i];
            if (armorItem != null && armorItem.getType() != Material.AIR) {
                // Kiểm tra xem item có phải là loại giáp không
                if (itemManager.isArmor(armorItem)) {
                    player.sendMessage("DEBUG PLDATAMANAGER: " + armorItem.getType().name());

                    // Giảm độ bền của item giáp
                    itemManager.setDurabilityItem(player, armorItem);

                    // Kiểm tra lại ItemMeta sau khi cập nhật độ bền
                    ItemMeta meta = armorItem.getItemMeta();
                    if (meta == null) {
                        player.sendMessage(ChatColor.RED + "ItemMeta của giáp null, không thể giảm độ bền.");
                        continue;
                    }

                    PersistentDataContainer container = meta.getPersistentDataContainer();
                    NamespacedKey duraKey = new NamespacedKey(plugin, "durability");

                    // Kiểm tra nếu giáp có độ bền tùy chỉnh
                    if (container.has(duraKey, PersistentDataType.INTEGER)) {
                        int dura = container.get(duraKey, PersistentDataType.INTEGER);

                        // Kiểm tra độ bền nhỏ hơn hoặc bằng 5
                        if (dura <= 5) {
                            itemManager.ThaoGiap(player, armorItem);
                            armorContents[i] = new ItemStack(Material.AIR); // Tháo giáp khỏi slot
                            player.getInventory().addItem(armorItem); // Thêm giáp vào inventory player
                            player.sendMessage(ChatColor.RED + "DEBUG PLDATAMANAGER: Giáp " + armorItem.getType().name() + " đã bị tháo và thêm vào túi đồ.");
                        }
                    }

                    player.sendMessage("DEBUG PLDATAMANAGER: Cập nhật độ bền cho giáp: " + armorItem.getType().name());
                }
            }
        }

        // Cập nhật lại giáp của người chơi
        player.getInventory().setArmorContents(armorContents);
    }

    public static void startInventoryCheckTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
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
            String formattedBalance = PlayerDataManager.formatBalance(PlayerDataManager.getPlayerMoney(player));
            if (currentItem == null || currentItem.getType() == Material.AIR) {
                ItemStack item = new ItemStack(Material.PAPER);

                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setDisplayName("Túi tiền: " + formattedBalance + "$");
                    List<String> lore = new ArrayList<>();
                    lore.add("GCoins: " + PlayerDataManager.getPlayerPoints(player));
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
                    lore.add("GCoins: " + PlayerDataManager.getPlayerPoints(player));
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
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();

        // Kiểm tra xem inventory đang được click có phải là inventory chính của người chơi hay không
        if (event.getClickedInventory() != null && event.getClickedInventory().equals(player.getInventory())) {
            int slot = event.getSlot();

            if (slot == 13 || slot == 17) {
                event.setCancelled(true);
            }

            if (slot == 14) {
                event.setCancelled(true);
                player.setItemOnCursor(null);
                player.closeInventory();
                PlayerGuiStats.openStatsGUI(player, player);
            }

            if (slot == 15) {
                event.setCancelled(true);
                player.setItemOnCursor(null);
                player.closeInventory();
                QuestsGui.openQuestGUI(player);
            }

            if (slot == 16) {
                event.setCancelled(true);
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage(PartyManager.prefix + "Bạn không ở trong party nào cả!");
                    return;
                }

                UUID leaderUUID = partyManager.getLeaderUUIDByPlayer(player);
                if (leaderUUID != null) {
                    Player leader = Bukkit.getPlayer(leaderUUID);
                    if (leader != null) {
                        List<Player> partyMembers = partyManager.getPartyLeader(leader);
                        player.setItemOnCursor(null);
                        player.closeInventory();
                        PartyGui.openPartyGui(player, partyMembers);
                    } else {
                        player.sendMessage(PartyManager.prefix + "Không tìm thấy thông tin về nhóm của bạn.");
                    }
                } else {
                    player.sendMessage(PartyManager.prefix + "Không tìm thấy thông tin về nhóm của bạn.");
                }
            }
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Hologram hologram = PlayerDataManager.getHologram(player);

        if (hologram != null) {
            // Cập nhật vị trí của hologram theo người chơi
            Location newLocation = player.getLocation().clone().add(0, 1.5, 0); // Điều chỉnh vị trí nếu cần
            hologram.setLocation(newLocation);
        }
    }

    @EventHandler
    public void onQuitKhiCoBuff(PlayerQuitEvent event){
        Player player = event.getPlayer();
        if(Buff.hasAnyBuff(player)){
            Buff.removeAllBuffs(player);
        }
    }

}
