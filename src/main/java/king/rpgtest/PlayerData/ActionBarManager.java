package king.rpgtest.PlayerData;

import king.rpgtest.Main;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ActionBarManager {
    private static String castText = ChatColor.YELLOW + "Cast: Không có"; // Mặc định không có cast
    private static String titleText = ""; // Tiêu đề mặc định
    private static String hpMpText = "";

    public static void updateHPMP(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        // Chuyển double thành int để không có số thập phân
        int currentHP = (int) player.getHealth();
        int maxHP = playerData.getMAXHP();
        int currentMP = playerData.getCURRENTMP();
        int maxMP = playerData.getMAXMP();

        hpMpText = ChatColor.RED + "❤ HP: " + ChatColor.WHITE + currentHP + "/" + maxHP +
                ChatColor.BLUE + " ❈ MP: " + ChatColor.WHITE + currentMP + "/" + maxMP;

        titleText = "Soul: " + playerData.getSOUL();
    }


    public static void updateCast(String newCast) {
        castText = ChatColor.YELLOW + newCast;
    }

    public static void updateTitle(String newTitle) {
        titleText = ChatColor.GOLD + newTitle;
    }

    public static void startGlobalActionBarTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!player.isOnline()) continue;

                    // Cập nhật HP/MP mỗi giây
                    updateHPMP(player);

                    // Gộp tất cả vào một action bar
                    String actionBarMessage = castText + ChatColor.GRAY + " | " + hpMpText + ChatColor.GRAY + " | " + titleText;

                    // Gửi action bar
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(actionBarMessage));
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // Cập nhật mỗi giây
    }

}
