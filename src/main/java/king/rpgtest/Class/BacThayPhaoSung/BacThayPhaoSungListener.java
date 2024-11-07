package king.rpgtest.Class.BacThayPhaoSung;

import king.rpgtest.Class.BacThayPhaoSung.Skills.BatKich;
import king.rpgtest.Class.BacThayPhaoSung.Skills.PhaoChongTank;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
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
        double bonusDmg = playerSTR;
        int bonusDmgInt = (int) bonusDmg;

        // Kiểm tra nếu người chơi đang cầm cung và nhấp chuột trái
        if (item.getType() == Material.CROSSBOW && event.getAction().name().contains("LEFT_CLICK")) {
            if (playerData != null && playerData.getCLASS().equalsIgnoreCase("BACTHAYPHAOSUNG")) {
                if (canShoot.getOrDefault(playerUUID, true)) {
                    // Tạo một ItemStack với dữ liệu mô hình tùy chỉnh
                    ItemStack displayItem = new ItemStack(Material.FIREWORK_STAR);
                    ItemMeta meta = displayItem.getItemMeta();
                    if (meta != null) {
                        meta.setCustomModelData(123456);
                        displayItem.setItemMeta(meta);
                    }

                    // Spawn ItemDisplay
                    Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
                    ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
                    itemDisplay.setItemStack(displayItem);

                    // Tạo hiệu ứng particle ngọn lửa
                    player.getWorld().spawnParticle(Particle.FLAME, spawnLocation, 1);

                    // Thiết lập hướng bay và khoảng cách
                    Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.7);
                    final int maxDistance = 10;

                    // Sử dụng BukkitRunnable để di chuyển ItemDisplay
                    new BukkitRunnable() {
                        double distanceTravelled = 0;
                        LivingEntity target = null;

                        @Override
                        public void run() {
                            // Kiểm tra các thực thể gần
                            List<Player> partyMembers = PartyManager.getPartyMembers(player);
                            for (Entity entity : itemDisplay.getNearbyEntities(0.5, 0.5, 0.5)) {
                                if (entity instanceof LivingEntity && !entity.equals(player)) {
                                    if (!(entity instanceof Player && partyMembers.contains(entity))) {
                                        target = (LivingEntity) entity;
                                        continue;
                                    }
                                }
                            }

                            Location currentLocation = itemDisplay.getLocation();

                            // Kiểm tra va chạm với khối
                            if (currentLocation.getBlock().getType() != Material.AIR) {
                                player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, currentLocation, 1);
                                player.getWorld().playSound(currentLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
                                itemDisplay.remove();
                                cancel();
                                return;
                            }

                            if (target != null || distanceTravelled >= maxDistance || itemDisplay.isOnGround()) {
                                if(target instanceof Player && SkillManager.onPhanDmg((Player) target)){
                                    Vector direction = player.getLocation().toVector().subtract(currentLocation.toVector()).normalize().multiply(2.0);

                                    // Nếu đạn quay ngược và va chạm với người bắn, thì gây sát thương cho chính người bắn
                                    if (currentLocation.distance(player.getLocation()) < 1.0) {
                                        player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, currentLocation, 1);
                                        player.getWorld().playSound(currentLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

                                        int selfDamage = PlayerUntil.crit(playerSTR, playerDEX, bonusDmgInt, player, "attack");
                                        player.sendMessage("Bạn bị phản đòn! Sát thương nhận vào là " + selfDamage);
                                        player.damage(selfDamage);

                                        itemDisplay.remove();
                                        cancel();
                                        return;
                                    }
                                }

                                player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, currentLocation, 1);
                                player.getWorld().playSound(currentLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

                                if (target != null) {
                                    int basedmg = PlayerUntil.crit(playerSTR, playerDEX, 1,target,"attack");
                                    player.sendMessage("sát thương cơ bản là " + basedmg);
                                    target.damage(basedmg, player);
                                }

                                itemDisplay.remove();
                                cancel();
                            } else {
                                currentLocation.add(direction);
                                itemDisplay.teleport(currentLocation);
                                distanceTravelled += direction.length();

                                // Tạo particles redstone màu đỏ tại vị trí hiện tại của itemDisplay
                                player.getWorld().spawnParticle(
                                        Particle.REDSTONE,
                                        currentLocation,
                                        1,
                                        new Particle.DustOptions(Color.RED, 1)
                                );
                            }
                        }
                    }.runTaskTimer(Main.getPlugin(), 1L, 1L); // Kiểm tra và cập nhật mỗi tick


                    // Thiết lập trạng thái bắn thành false
                    canShoot.put(playerUUID, false);

                    // Bắt đầu đếm ngược để đặt lại trạng thái bắn
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            canShoot.put(playerUUID, true);
                        }
                    }.runTaskLater(Main.getPlugin(), 20L); // Chạy sau 1 giây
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
