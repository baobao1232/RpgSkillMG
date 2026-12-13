package king.rpgtest.Class.Newbie;

import king.rpgtest.Hook.WorldGuardHook;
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
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

public class NewbieListener implements Listener {

    public static Color newbie_color = Color.fromRGB(3, 252, 169);
    public static net.md_5.bungee.api.ChatColor newbie_color_chat = net.md_5.bungee.api.ChatColor.of("#03fca9");
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0; // Thời gian cooldown

    @EventHandler
    public void onNEWBIEATK(EntityDamageByEntityEvent event) {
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

            if (playerCLASS.equals("NEWBIE")) {
                if (!ItemManager.checkAndWarn(player, item)) return;
                if (!event.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK)) return;

                if (!WorldGuardHook.isPvPEnabled(player.getLocation())) {
                    player.sendMessage(org.bukkit.ChatColor.RED + "Bạn không thể tấn công trong khu vực an toàn!");
                    event.setCancelled(true);
                    return;
                }


                // Check nếu target là NEWBIE player thì không gây damage
                if (event.getEntity() instanceof Player targetPlayer) {
                    String targetClass = PlayerDataManager.getPlayerClass(targetPlayer);
                    if (targetClass.equalsIgnoreCase("NEWBIE")) {
                        event.setCancelled(true);
                        player.sendMessage("Bạn không thể tấn công người chơi NEWBIE khác!");
                        return;
                    }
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

                DamageSystem.dealDamage(player, target, 0, false, false, 1.0);
                player.sendMessage("côldown: " + atkCooldown * 20);
                player.sendMessage("default cooldown: " + atkCooldown);

                attackTimestamps.put(playerUUID, currentTime);
                king.rpgtest.CombatSystem.AttackSwingGuard.record(player,currentTime,atkCooldown);
                player.setCooldown(player.getItemInHand().getType(), (int) (atkCooldown * 20));
            }
        }
    }

}
