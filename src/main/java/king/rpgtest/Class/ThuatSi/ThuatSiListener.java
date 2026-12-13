package king.rpgtest.Class.ThuatSi;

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
import java.util.HashMap;
import java.util.UUID;

public class ThuatSiListener implements Listener {
    public static Color thuatsi_Color = Color.fromRGB(186, 85, 211);
    public static net.md_5.bungee.api.ChatColor thuatsi_color_chat = net.md_5.bungee.api.ChatColor.of("#BA55D3");
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0;

    @EventHandler
    public void onThuatSiClick(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        Player player = (Player) event.getDamager();
        LivingEntity target = (LivingEntity) event.getEntity();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        String playerClass = PlayerDataManager.getPlayerClass(player);
        CharacterData data = PlayerDataManager.getCharacterData(player);
        if (data == null || !data.getCLASS().equalsIgnoreCase("THUATSI")) return;

        if (ItemManager.isWeaponItem(itemInHand) && playerClass.equals("THUATSI")) {
            double distance = player.getLocation().distance(target.getLocation());
            if (distance <= 3) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onThuatSiListener(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND) return;
        if (CastManager.isCasting(player.getName())) {
            event.setCancelled(true);
            return;
        }
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        CharacterData data = PlayerDataManager.getCharacterData(player);

        if (ItemManager.isWeaponItem(itemInHand)) {
            Action action = event.getAction();
            if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
                event.setCancelled(true);
                return;
            }
        }

        if (ItemManager.isWeaponItem(itemInHand) && event.getAction() == Action.RIGHT_CLICK_AIR) {

            if (data == null || !data.getCLASS().equalsIgnoreCase("THUATSI")) return;
            if (!ItemManager.checkAndWarn(player, itemInHand)) return;

            if (CastManager.isCasting(player.getName())) {
                event.setCancelled(true);
                return;
            }

            if (!WorldGuardHook.isPvPEnabled(player.getLocation())) {
                player.sendMessage(org.bukkit.ChatColor.RED + "Bạn không thể tấn công trong khu vực an toàn!");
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
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 1);

            Location eyeLocation = player.getEyeLocation();
            Vector direction = eyeLocation.getDirection().normalize();
            double speed = 1.2;
            double maxDistance = 20;

//            ItemDisplay itemDisplay = player.getWorld().spawn(eyeLocation.add(direction.multiply(0.5)), ItemDisplay.class);
//            itemDisplay.setItemStack(new ItemStack(Material.SKELETON_SKULL));
//            itemDisplay.setGravity(false);
//            itemDisplay.setPersistent(true);

            Location frontLoc = player.getEyeLocation().add(player.getEyeLocation().getDirection().normalize().multiply(1.0));

            ItemDisplay itemDisplay = SkillManager.createItemDisplay(
                    frontLoc,
                    Material.LEATHER_HORSE_ARMOR,
                    1007,
                    1.0f,
                    false,
                    null,
                    0f, 0f, 0f
            );



            new BukkitRunnable() {
                int ticks = 0;

                @Override
                public void run() {
                    if (ticks * speed >= maxDistance) {
                        itemDisplay.remove();
                        this.cancel();
                        return;
                    }

                    Location newLoc = eyeLocation.clone().add(direction.clone().multiply(ticks * speed));
                    itemDisplay.teleport(newLoc);

                    if (newLoc.getBlock().getType().isSolid()) {
                        SkillManager.itemdisplaySkill(player, itemDisplay.getLocation(), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
                        itemDisplay.remove();
                        this.cancel();
                        return;
                    }

                    player.getWorld().spawnParticle(Particle.ENCHANT, newLoc, 1);
                    player.getWorld().spawnParticle(Particle.WITCH, newLoc, 1);

                    for (Entity entity : newLoc.getWorld().getNearbyEntities(newLoc, 0.5, 0.5, 0.5)) {
                        if (entity instanceof LivingEntity && !entity.equals(player)) {
                            LivingEntity target = (LivingEntity) entity;

                            if (target instanceof Player && !WorldGuardHook.isPvPEnabled(target.getLocation())) {
                                player.sendMessage("Đối tượng trong khu vực an toàn");
                                continue;
                            }

                            DamageSystem.dealDamage(player, target, 0, false, false, 1.0);

                            Vector knockback = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(0.5);
                            knockback.setY(0.4);
                            target.setVelocity(knockback);

//                                BigDecimal bdDamage = BigDecimal.valueOf(damage).setScale(1, RoundingMode.HALF_UP);
//                                PlayerDataManager.showHologram(target, "attack", bdDamage.intValue());

                            SkillManager.itemdisplaySkill(player, target.getLocation().add(0, 1, 0), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);

                            itemDisplay.remove();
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
