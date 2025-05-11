package king.rpgtest.PlayerData;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Cast.CastManager;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ActionBarManager {

    public static void startGlobalActionBarTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!player.isOnline()) continue;
                    if (!CastManager.isCasting(player.getName())) continue;

                    String input = CastManager.getCast(player.getName());
                    String required = CastManager.getRequiredCast(player.getName());

                    StringBuilder display = new StringBuilder();
                    for (int i = 0; i < required.length(); i++) {
                        char requiredChar = required.charAt(i);
                        if (i < input.length()) {
                            char inputChar = input.charAt(i);
                            if (inputChar == requiredChar) {
                                display.append("§a").append(requiredChar); // Đúng -> xanh lá
                            } else {
                                display.append("§c").append(requiredChar); // Sai -> đỏ
                            }
                        } else {
                            display.append("§7").append(requiredChar); // Chưa nhập -> xám
                        }

                        if (i < required.length() - 1) {
                            display.append(" §8- ");
                        }
                    }

                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(display.toString()));
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Cập nhật mỗi 2 tick (0.1 giây)
    }
}
