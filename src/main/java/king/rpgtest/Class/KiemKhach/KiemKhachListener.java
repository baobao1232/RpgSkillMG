package king.rpgtest.Class.KiemKhach;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

public class KiemKhachListener implements Listener {

    // HashMap để lưu thời gian đánh cuối cùng của mỗi người chơi
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0; // Thời gian cooldown
    public static Color kiemkhach_Color = Color.fromRGB(184, 53, 44);
//    public static net.md_5.bungee.api.ChatColor kiemkhach_Color_chat = net.md_5.bungee.api.ChatColor.of("#ff691f");
    public static net.md_5.bungee.api.ChatColor kiemkhach_Color_chat = net.md_5.bungee.api.ChatColor.of("#b8352c");

    @EventHandler
    public void onKiemKhachAtk(EntityDamageByEntityEvent event) {
        if(event.getDamager() instanceof Player) {
            Player player = (Player) event.getDamager();
            UUID playerUUID = player.getUniqueId();
            String playerCLASS = PlayerDataManager.getPlayerClass(player);
            ItemStack item = player.getInventory().getItemInMainHand();
            if(playerCLASS.equals("KIEMKHACH")) {

                if (!ItemManager.checkAndWarn(player, item)) return;

                long currentTime = System.currentTimeMillis();
                double atkCooldown = PlayerDataManager.getAttackCooldown(player, baseCooldown);

                // Kiểm tra thời gian tấn công
                if(attackTimestamps.containsKey(playerUUID)) {
                    long lastATK = attackTimestamps.get(playerUUID);
                    if (currentTime - lastATK < atkCooldown * 1000) {
                        event.setCancelled(true);
                        //player.sendMessage("Vui lòng đợi");
                        return;
                    }
                }
                // Cập nhật thời gian tấn công
                attackTimestamps.put(playerUUID, currentTime);
                //player.sendMessage("Bạn đã tấn công");
            }
        }
    }
}
