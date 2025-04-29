package king.rpgtest.Class.Newbie;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Color;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

public class NewbieListener implements Listener {

    public static Color newbie_color = Color.fromRGB(3, 252, 169);
    public static net.md_5.bungee.api.ChatColor newbie_color_chat = net.md_5.bungee.api.ChatColor.of("#03fca9");
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0; // Thời gian cooldown

    @EventHandler
    public void onNewbieAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager)) return;
        UUID damagerUUID = damager.getUniqueId();

        CharacterData damagerData = PlayerDataManager.getCharacterData(damager);
        if (damagerData == null) return;

        boolean isNewbieDamager = "NEWBIE".equalsIgnoreCase(damagerData.getCLASS());

        // Kiểm tra nếu người bị tấn công là Player
        boolean isNewbieTarget = false;
        if (event.getEntity() instanceof Player target) {
            CharacterData targetData = PlayerDataManager.getCharacterData(target);
            if (targetData != null) {
                isNewbieTarget = "NEWBIE".equalsIgnoreCase(targetData.getCLASS());
            }
        }

        // Nếu cả người tấn công và mục tiêu đều là "NEWBIE", hủy sự kiện
        if (isNewbieDamager && isNewbieTarget) {
            event.setCancelled(true);
            damager.sendMessage("Bạn không thể tấn công người chơi khác khi đang là NEWBIE!");
            return;
        }

        // Nếu chỉ người tấn công là NEWBIE, kiểm tra cooldown
        if (isNewbieDamager) {

            ItemStack item = damager.getInventory().getItemInMainHand();
            if (!ItemManager.checkAndWarn(damager, item)) return;

            long currentTime = System.currentTimeMillis();

            double baseCooldown = 3.0; // cooldown cơ bản cho newbie
            double atkCooldown = PlayerDataManager.getAttackCooldown(damager, baseCooldown);

            if (attackTimestamps.containsKey(damagerUUID)) {
                long lastATK = attackTimestamps.get(damagerUUID);
                if (currentTime - lastATK < atkCooldown * 1000) {
                    event.setCancelled(true);
                    return;
                }
            }
            LivingEntity target = (LivingEntity) event.getEntity();
            event.setCancelled(true); // CANCEL Minecraft default damage luôn

            // Tính toán và tự gây damage theo hệ thống custom
            int finalDamage = DamageSystem.dealDamage(damager, target, 0, false, false, 1.0);

            // Cập nhật cooldown
            attackTimestamps.put(damagerUUID, currentTime);
            damager.setCooldown(damager.getItemInHand().getType(), (int) (atkCooldown * 20));
        }
    }


}
