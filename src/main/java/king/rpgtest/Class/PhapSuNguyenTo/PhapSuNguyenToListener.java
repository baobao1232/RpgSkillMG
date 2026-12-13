package king.rpgtest.Class.PhapSuNguyenTo;

import king.rpgtest.Hook.WorldGuardHook;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.HashMap;
import java.util.Random;
import java.util.UUID;

public class PhapSuNguyenToListener implements Listener {
    private static final int BASE_DAMAGE = 1;
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0;
    public static Color phapsu_Color = Color.fromRGB(3, 252, 169);
    public static net.md_5.bungee.api.ChatColor phapsu_color_chat = net.md_5.bungee.api.ChatColor.of("#03fca9");

    @EventHandler
    public void onLeftClick(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        Player player = (Player) event.getDamager();
        LivingEntity target = (LivingEntity) event.getEntity();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        String playerClass = PlayerDataManager.getPlayerClass(player);
        CharacterData data = PlayerDataManager.getCharacterData(player);
        if (data == null || !data.getCLASS().equalsIgnoreCase("PHAPSUNGUYENTO")) return;

        // Kiểm tra nếu đang cầm WOODEN_HOE
        if (ItemManager.isWeapon(itemInHand) && playerClass.equals("PHAPSUNGUYENTO")) {
            double distance = player.getLocation().distance(target.getLocation());
            if (distance <= 3) {
                event.setCancelled(true);
               // player.sendMessage(ChatColor.RED + "Bạn không thể đánh cận chiến bằng gậy phép!");
            }
        }
    }

    @EventHandler
    public void onMageListener(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND) return;
        if (CastManager.isCasting(player.getName())) {
            event.setCancelled(true);
            return;
        }
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        CharacterData data = PlayerDataManager.getCharacterData(player);

        // Nếu là vũ khí và click trái thì huỷ
        if (ItemManager.isWeapon(itemInHand) &&
                (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK)) {
            event.setCancelled(true);
            return;
        }

        // Nếu là vũ khí và click phải thì bắt đầu xử lý
        if (ItemManager.isWeapon(itemInHand) && event.getAction() == Action.RIGHT_CLICK_AIR) {

            if (data == null || !data.getCLASS().equalsIgnoreCase("PHAPSUNGUYENTO")) return;
            if (!ItemManager.checkAndWarn(player, itemInHand)) return;
            if (CastManager.isCasting(player.getName())) {
                event.setCancelled(true);
                return;
            }

            if (!WorldGuardHook.isPvPEnabled(player.getLocation())) {
                player.sendMessage(ChatColor.RED + "Bạn không thể tấn công trong khu vực an toàn!");
                event.setCancelled(true);
                return;
            }

            UUID playerUUID = player.getUniqueId();
            long currentTime = System.currentTimeMillis();
            double cooldownSeconds = PlayerDataManager.getAttackCooldown(player, baseCooldown);

            if (attackTimestamps.containsKey(playerUUID)) {
                long lastAttack = attackTimestamps.get(playerUUID);
                if (currentTime - lastAttack < cooldownSeconds * 1000) {
                    event.setCancelled(true);
                    return;
                }
            }

            player.swingMainHand();

            Location location = player.getEyeLocation();
            Vector direction = location.getDirection().normalize();

            new BukkitRunnable() {
                private int ticks = 0;
                private final double speed = 1.5;
                private final double distance = 15;
                private final double amplitude = 0.3;
                private final Random random = new Random();

                @Override
                public void run() {
                    Location particleLocation = location.clone().add(direction.clone().multiply(speed * ticks));
                    if (ticks * speed >= distance) {
                        this.cancel();
                        return;
                    }


                    double offsetY = amplitude * (random.nextDouble() - 0.5);
                    particleLocation.add(0, offsetY, 0);

                    player.getWorld().spawnParticle(
                            Particle.DUST,
                            particleLocation,
                            10,
                            new Particle.DustOptions(phapsu_Color, 1)
                    );

                    for (Entity entity : particleLocation.getWorld().getNearbyEntities(particleLocation, 0.5, 0.5, 0.5)) {
                        if (entity instanceof LivingEntity && !entity.equals(player)) {
                            LivingEntity target = (LivingEntity) entity;

                            if (target instanceof Player && !WorldGuardHook.isPvPEnabled(target.getLocation())) {
                                player.sendMessage("Đối tượng trong khu vực an toàn");
                                continue; // Bỏ qua target này nếu PvP bị cấm
                            }

                            DamageSystem.dealDamage(player, target, 0, false, false, 1.0);
                            SkillManager.itemdisplaySkill(player, target.getLocation().add(0, 1, 0), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);

//                                Vector knockback = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
//                                knockback.multiply(0.5);
//                                knockback.setY(0.3);
//                                target.setVelocity(knockback);
                            //PlayerDataManager.showHologram(target, "attack", intbdDamage);
                            //ItemManager.setDurabilityItem(player, player.getItemInHand());

                            this.cancel();
                            return;
                        }
                    }

                    ticks++;
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 1L);

            attackTimestamps.put(playerUUID, currentTime);
            king.rpgtest.CombatSystem.AttackSwingGuard.record(player,currentTime,cooldownSeconds);
            player.setCooldown(player.getItemInHand().getType(), (int) (cooldownSeconds * 20));
        }
    }


}
