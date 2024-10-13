package king.rpgtest.Class.BacThayPhaoSung;

import king.rpgtest.Class.BacThayPhaoSung.Skills.BatKich;
import king.rpgtest.Class.BacThayPhaoSung.Skills.PhaoChongTank;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class BacThayPhaoSungListener implements Listener {

    private HashMap<UUID, Boolean> canShoot = new HashMap<>();

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        UUID playerUUID = player.getUniqueId();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);

        int playerDEX = playerData.getStats().getDEX();
        int playerSTR = playerData.getStats().getSTR();
        double bonusDmg = playerSTR * 0.6;
        int bonusDmgInt = (int) bonusDmg;

        // Check if the player is holding a crossbow and left-clicking
        if (item.getType() == Material.CROSSBOW && event.getAction().name().contains("LEFT_CLICK")) {
            if (playerData != null && playerData.getCLASS().equalsIgnoreCase("BACTHAYPHAOSUNG")) {
                if (canShoot.getOrDefault(playerUUID, true)) {
                    // Create an ItemStack with custom model data
                    ItemStack displayItem = new ItemStack(Material.FIREWORK_STAR);
                    ItemMeta meta = displayItem.getItemMeta();
                    if (meta != null) {
                        meta.setCustomModelData(123456);
                        displayItem.setItemMeta(meta);
                    }

                    // Spawn the ItemDisplay
                    Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
                    ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
                    itemDisplay.setItemStack(displayItem);

                    // Spawn flame particle effect
                    player.getWorld().spawnParticle(Particle.FLAME, spawnLocation, 1);

                    // Set flight direction and distance
                    Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.7);
                    final int maxDistance = 10;

                    // Use BukkitRunnable to move the item display
                    new BukkitRunnable() {
                        double distanceTravelled = 0;
                        LivingEntity target = null; // Target declaration

                        @Override
                        public void run() {
                            // Check for nearby entities
                            List<Player> partyMembers = PartyManager.getPartyMembers(player);
                            for (Entity entity : itemDisplay.getNearbyEntities(0.5, 0.5, 0.5)) {
                                if (entity instanceof LivingEntity && !entity.equals(player)) {
                                    // Set the target only if it is not a party member
                                    if (!(entity instanceof Player && partyMembers.contains(entity))) {
                                        target = (LivingEntity) entity;
                                        break; // Exit the loop after finding the first valid target
                                    }
                                }
                            }

                            // Check for block collision
                            Location currentLocation = itemDisplay.getLocation();
                            if (currentLocation.getBlock().getType() != Material.AIR) {
                                // Explode at item location
                                player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, currentLocation, 1);
                                player.getWorld().playSound(currentLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
                                itemDisplay.remove();
                                cancel();
                                return;
                            }

                            if (target != null || distanceTravelled >= maxDistance || itemDisplay.isOnGround()) {
                                // Explode at item location
                                player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, currentLocation, 1);
                                player.getWorld().playSound(currentLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

                                // Deal damage to target if available
                                if (target != null) {
                                    int basedmg = PlayerUntil.crit(playerSTR, playerDEX, bonusDmgInt, target);
                                    player.sendMessage("base dmg la " + basedmg);
                                    target.damage(basedmg);
                                }

                                itemDisplay.remove();
                                cancel();
                            } else {
                                // Move itemDisplay in the specified direction
                                currentLocation.add(direction);
                                itemDisplay.teleport(currentLocation);
                                distanceTravelled += direction.length();
                            }
                        }
                    }.runTaskTimer(Main.getPlugin(), 1L, 1L); // Check and update each tick

                    // Set shooting state to false
                    canShoot.put(playerUUID, false);

                    // Start countdown to reset shooting state
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            canShoot.put(playerUUID, true);
                        }
                    }.runTaskLater(Main.getPlugin(), 20L); // Run after 1 second
                }
            } else {
                event.setCancelled(true);
            }
        }

        // Kiểm tra nếu người chơi cầm cung và click chuột phải
        if (item.getType() == Material.CROSSBOW && event.getAction().name().contains("RIGHT_CLICK")) {
            event.setCancelled(true); // Hủy sự kiện chuột phải
        }
    }

}
