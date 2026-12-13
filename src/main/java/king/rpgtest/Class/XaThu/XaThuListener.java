package king.rpgtest.Class.XaThu;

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
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.UUID;

public class XaThuListener implements Listener {

    public static Color xathu_Color = Color.fromRGB(46, 255, 102);
    public static net.md_5.bungee.api.ChatColor xathu_Color_chat = net.md_5.bungee.api.ChatColor.of("#2eff66");
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0;

    @EventHandler
    public void onXaThuAttack(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND) return;
        if (CastManager.isCasting(player.getName())) {
            event.setCancelled(true);
            return;
        }
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        CharacterData data = PlayerDataManager.getCharacterData(player);

        if (ItemManager.isWeaponItem(itemInHand) && event.getAction() == Action.RIGHT_CLICK_AIR) {
            if (data == null || !data.getCLASS().equalsIgnoreCase("XATHU")) return;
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
            player.playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1, 1);

            Location eyeLocation = player.getEyeLocation();
            Vector direction = eyeLocation.getDirection().normalize();
            double speed = 2.0;
            double maxDistance = 25;

            ItemDisplay arrow = player.getWorld().spawn(eyeLocation.add(direction.multiply(0.5)), ItemDisplay.class);
            ItemStack modelItem = new ItemStack(Material.PAPER);
            ItemMeta meta = modelItem.getItemMeta();
            if (meta != null) {
                meta.setCustomModelData(2770);
                modelItem.setItemMeta(meta);
            }

            arrow.setItemStack(modelItem);
            arrow.setGravity(false);
            arrow.setPersistent(true);

            new BukkitRunnable() {
                int ticks = 0;

                @Override
                public void run() {
                    if (ticks * speed >= maxDistance) {
                        arrow.remove();
                        this.cancel();
                        return;
                    }

                    Location newLoc = eyeLocation.clone().add(direction.clone().multiply(ticks * speed));
                    arrow.teleport(newLoc);

                    if (newLoc.getBlock().getType().isSolid()) {
                        SkillManager.itemdisplaySkill(player, arrow.getLocation(), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
                        arrow.remove();
                        this.cancel();
                        return;
                    }

                    for (Entity entity : newLoc.getWorld().getNearbyEntities(newLoc, 0.5, 0.5, 0.5)) {
                        if (entity instanceof ArmorStand){
                            continue;
                        }
                        if (entity instanceof LivingEntity && !entity.equals(player)) {
                            LivingEntity target = (LivingEntity) entity;
                            if (target instanceof Player && !WorldGuardHook.isPvPEnabled(target.getLocation())) {
                                player.sendMessage("Đối tượng trong khu vực an toàn");
                                continue;
                            }

                            DamageSystem.dealDamage(player, target, 0, false, false, 1.0);
                            Vector knockback = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(0.8);
                            knockback.setY(0.4);
                            target.setVelocity(knockback);

                            SkillManager.itemdisplaySkill(player, target.getLocation().add(0, 1, 0), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
                            arrow.remove();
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
