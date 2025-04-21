package king.rpgtest.Class.ThuatSi;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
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

public class ThuatSiListener implements Listener {
    public static Color thuatsi_Color = Color.fromRGB(186, 85, 211);
    public static net.md_5.bungee.api.ChatColor thuatsi_color_chat = net.md_5.bungee.api.ChatColor.of("#BA55D3");
    private boolean canShoot = true;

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
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        CharacterData data = PlayerDataManager.getCharacterData(player);

        if (ItemManager.isWeaponItem(itemInHand) && event.getAction().isLeftClick()) {
            event.setCancelled(true);
            return;
        }
        if (ItemManager.isWeaponItem(itemInHand) && event.getAction() == Action.RIGHT_CLICK_AIR) {

            if (data == null || !data.getCLASS().equalsIgnoreCase("THUATSI")) return;
            if (!ItemManager.checkAndWarn(player, itemInHand)) return;

            if (CastManager.isCasting(player.getName())) {
                event.setCancelled(true);
                return;
            }

            if (canShoot) {
                player.swingMainHand();
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 1);

                Location eyeLocation = player.getEyeLocation();
                Vector direction = eyeLocation.getDirection().normalize();
                double speed = 1.5;
                double maxDistance = 20;

                ItemDisplay itemDisplay = player.getWorld().spawn(eyeLocation.add(direction.multiply(0.5)), ItemDisplay.class);
                itemDisplay.setItemStack(new ItemStack(Material.SKELETON_SKULL));
                itemDisplay.setGravity(false);
                itemDisplay.setPersistent(true);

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

                        player.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, newLoc, 1);
                        player.getWorld().spawnParticle(Particle.SPELL_WITCH, newLoc, 1);

                        for (Entity entity : newLoc.getWorld().getNearbyEntities(newLoc, 0.5, 0.5, 0.5)) {
                            if (entity instanceof LivingEntity && !entity.equals(player)) {
                                LivingEntity target = (LivingEntity) entity;

                                double damage = PlayerDataManager.getPlayerDamage(player, 1, target);
                                SkillManager.gaydmgSkill(player, target, (int) damage);
                                player.sendMessage("so dmg la: " + (int) damage);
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

                canShoot = false;

                double cooldownSeconds = PlayerDataManager.getAttackCooldown(player, 3.0);
                player.setCooldown(itemInHand.getType(), (int)(cooldownSeconds * 20));
                long cooldownTicks = (long) (cooldownSeconds * 20);

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        canShoot = true;
                    }
                }.runTaskLater(Main.getPlugin(), cooldownTicks);
            }
        }
    }

}
