package king.rpgtest.Class.KiSi;

import king.rpgtest.Hook.WorldGuardHook;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.SkillManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Color;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KiSiListener implements Listener {

    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0; // giây
    public static final Map<Player, Long> blockCooldowns = new HashMap<>();
    public static Color kiSi_color = Color.fromRGB(255, 223, 0);
    public static ChatColor kiSi_color_chat = ChatColor.of("#FFDF00");

    @EventHandler
    public void onKiSiAttack(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            Player player = (Player) event.getDamager();
            if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
            if (king.rpgtest.SkillSystem.Cast.CastManager.isCasting(player.getName())) {
                event.setCancelled(true);
                return;
            }
            if (!(event.getEntity() instanceof LivingEntity)) return;
            UUID playerUUID = player.getUniqueId();
            String playerCLASS = PlayerDataManager.getPlayerClass(player);
            ItemStack item = player.getInventory().getItemInMainHand();

            if (playerCLASS.equals("KISI")) {
                if (!ItemManager.checkAndWarn(player, item)) return;
                if (!event.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)) return;

                if (!WorldGuardHook.isPvPEnabled(player.getLocation())) {
                    player.sendMessage(org.bukkit.ChatColor.RED + "Bạn không thể tấn công trong khu vực an toàn!");
                    event.setCancelled(true);
                    return;
                }

                long currentTime = System.currentTimeMillis();
                double atkCooldown = PlayerDataManager.getAttackCooldown(player, baseCooldown);

                if (attackTimestamps.containsKey(playerUUID)) {
                    long lastATK = attackTimestamps.get(playerUUID);
                    if (currentTime - lastATK < atkCooldown * 1000) {
                        event.setCancelled(true);
                        return;
                    }
                }
                LivingEntity target = (LivingEntity) event.getEntity();

                if (target instanceof Player && !WorldGuardHook.isPvPEnabled(target.getLocation())) {
                    player.sendMessage("Đối tượng trong khu vực an toàn");
                    return;
                }

                event.setCancelled(true); // CANCEL Minecraft default damage luôn

                // Tính toán và tự gây damage theo hệ thống custom
                DamageSystem.dealDamage(player, target, 0, false, false, 1.0);

                // Cập nhật cooldown
                attackTimestamps.put(playerUUID, currentTime);
                king.rpgtest.CombatSystem.AttackSwingGuard.record(player,currentTime,atkCooldown);
                player.setCooldown(player.getItemInHand().getType(), (int) (atkCooldown * 20));
            }
        }
    }
}