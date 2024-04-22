package king.rpgtest.PlayerData;

import king.rpgtest.Main;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

public class PlayerDataListener implements Listener {

    private final JavaPlugin plugin;

    public PlayerDataListener(JavaPlugin plugin) {
        this.plugin = plugin;
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs(); // Tạo thư mục và các thư mục con nếu cần
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerDataManager.loadPlayerData(player);

        // Lấy UUID của người chơi
        UUID playerUUID = player.getUniqueId();

        // Kiểm tra xem người chơi có trong cache không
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
            float expPercent = (float) exp / expRequiredForNextLevel;

            // Cập nhật cấp độ và thanh EXP của người chơi
            player.setLevel(level);
            player.setExp(expPercent);
            player.setMaxHealth(maxHP);
            player.setHealthScale(20.0); // Giới hạn hiển thị của thanh HP là 20
            player.setHealth(currentHP);
            updateMP(player, currentMP, maxMP);
        }

        // Cập nhật action bar cho người chơi
        updateActionBar(player);
    }


    // Phương thức cập nhật action bar với thông tin về máu và mana
    private void updateActionBar(Player player) {
        // Lấy thông tin từ cache của người chơi
        UUID playerUUID = player.getUniqueId();
        if (PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
            int currentHP = playerData.getCURRENTHP();
            int maxHP = playerData.getMAXHP();
            int currentMP = playerData.getCURRENTMP();
            int maxMP = playerData.getMAXMP();
            int currentLevel = playerData.getLEVEL();
            int currentExp = playerData.getEXP();
            int expRequiredForNextLevel = playerData.getEXPRequiredForNextLevel();

            // Tạo chuỗi action bar với dòng mới
            String actionBarMessage = "§c❤ HP: §f" + currentHP + "/" + maxHP +
                    " §9❈ MP: §f" + currentMP + "/" + maxMP +
                    " §6Level: §f" + currentLevel +
                    " §bEXP: §f" + currentExp + "/" + expRequiredForNextLevel;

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
                        int currentHP = playerData.getCURRENTHP();
                        int maxHP = playerData.getMAXHP();
                        int currentMP = playerData.getCURRENTMP();
                        int maxMP = playerData.getMAXMP();
                        int currentLevel = playerData.getLEVEL();
                        int currentExp = playerData.getEXP();
                        int expRequiredForNextLevel = playerData.getEXPRequiredForNextLevel();

                        /// Tạo chuỗi action bar với dòng mới
                        String actionBarMessage = "§c❤ HP: §f" + currentHP + "/" + maxHP +
                                " §9❈ MP: §f" + currentMP + "/" + maxMP +
                                " §6Level: §f" + currentLevel +
                                " §bEXP: §f" + currentExp + "/" + expRequiredForNextLevel;

                        // Gửi action bar cho người chơi
                        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(actionBarMessage));
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 20, 20); // Chạy mỗi tick (mỗi giây)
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
            //}.runTaskTimerAsynchronously(Main.getPlugin(), 20 * 60 * 30, 20 * 60 * 30); // Chạy mỗi 30 phút
        }.runTaskTimerAsynchronously(Main.getPlugin(), 20 * 60 * 10, 20 * 60 * 10); // Chạy mỗi 10 phút
    }

    @EventHandler
    public void onExpChange(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        int expReceived = event.getAmount();

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) {
            player.sendMessage("Không tìm thấy dữ liệu của bạn, vui lòng liên hệ admin");
            return;
        }
        player.setLevel(playerData.getLEVEL());
        PlayerDataManager.updatePlayerExpAndLevel(player, expReceived);
        player.setTotalExperience(playerData.getEXP());
        //player.sendMessage("A du: " + player.getTotalExperience());
        //player.setLevel(playerData.getLEVEL());
        //float expPercent = (float) playerData.getEXP() / playerData.getEXPRequiredForNextLevel();
        //player.setExp(expPercent);
    }


}
