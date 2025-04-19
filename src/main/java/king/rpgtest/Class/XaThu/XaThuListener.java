package king.rpgtest.Class.XaThu;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class XaThuListener implements Listener {

    private HashMap<UUID, Boolean> canShoot = new HashMap<>();
    public static Color xathu_Color = Color.fromRGB(46, 255, 102);
    public static net.md_5.bungee.api.ChatColor xathu_Color_chat = net.md_5.bungee.api.ChatColor.of("#2eff66");
    private static final NamespacedKey SHOOTER_KEY = new NamespacedKey(Main.getPlugin(), "shooter_uuid");

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        UUID playerUUID = player.getUniqueId();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        // Kiểm tra nếu người chơi đang cầm nỏ và nhấp chuột trái
        if (ItemManager.isWeaponItem(item) && event.getAction().name().contains("LEFT_CLICK")) {
            if (playerData != null && playerData.getCLASS().equalsIgnoreCase("XATHU")) {
                if (!ItemManager.checkAndWarn(player, item)) return;

                if (CastManager.isCasting(player.getName())) {
                    event.setCancelled(true);
                    return;
                }

                if (canShoot.getOrDefault(playerUUID, true)) {
                    // Tạo một ItemStack hiển thị
                    ItemStack displayItem = new ItemStack(Material.PAPER);
                    ItemMeta meta = displayItem.getItemMeta();
                    if (meta != null) {
                        meta.setCustomModelData(90106);
                        displayItem.setItemMeta(meta);
                    }

                    // Spawn ItemDisplay
                    Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
                    ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
                    itemDisplay.setItemStack(displayItem);

                    // **Lưu UUID của người bắn vào PDC**
                    PersistentDataContainer container = itemDisplay.getPersistentDataContainer();
                    container.set(SHOOTER_KEY, PersistentDataType.STRING, player.getUniqueId().toString());

                    // Hiệu ứng khói lửa
                    player.getWorld().spawnParticle(Particle.FLAME, spawnLocation, 1);

                    // Bắt đầu di chuyển ItemDisplay
                    Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.7);
                    new BukkitRunnable() {
                        double distanceTravelled = 0;
                        final double maxDistance = 10;
                        final double explosionRadius = 0.5;
                        LivingEntity target = null;

                        @Override
                        public void run() {
                            Location currentLocation = itemDisplay.getLocation();
                            List<Player> partyMembers = PartyManager.getPartyMembers(player);

                            // Kiểm tra va chạm với thực thể
                            for (Entity entity : itemDisplay.getNearbyEntities(explosionRadius, explosionRadius, explosionRadius)) {
                                if (entity instanceof LivingEntity && !entity.equals(player)) {
                                    LivingEntity potentialTarget = (LivingEntity) entity;
                                    if (potentialTarget instanceof Player && partyMembers.contains(potentialTarget)) continue;

                                    target = potentialTarget;
                                    break;
                                }
                            }

                            // Va chạm hoặc đạt khoảng cách tối đa
                            if (target != null || distanceTravelled >= maxDistance || itemDisplay.isOnGround()) {
                                player.getWorld().spawnParticle(Particle.EXPLOSION_NORMAL, currentLocation, 1, 0, 0, 0, 0.1);
                                player.getWorld().playSound(currentLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

                                if (target != null) {
                                    // Tính toán vector knockback từ target ra xa player
                                    Vector knockbackDirect = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
                                    double knockbackStr = 0.5; // Độ mạnh của knockback
                                    knockbackDirect.multiply(knockbackStr);
                                    knockbackDirect.setY(0.2); // Thêm một chút lực đẩy lên cao

                                    // Áp dụng knockback cho target
                                    target.setVelocity(knockbackDirect);

                                    // Gây sát thương trực tiếp (không gọi sự kiện nữa)
                                    double finalDmg = PlayerDataManager.getPlayerDamage(player, 1, target);
                                    target.damage(finalDmg, player);  // Gây sát thương cho target

                                    itemDisplay.remove();
                                    this.cancel();
                                    return;
                                }

                                itemDisplay.remove();
                                this.cancel();
                                return;
                            }

                            // Di chuyển ItemDisplay
                            currentLocation.add(direction);
                            itemDisplay.teleport(currentLocation);
                            distanceTravelled += direction.length();

                            // Hiệu ứng trong khi bay
                            player.getWorld().spawnParticle(
                                    Particle.REDSTONE,
                                    currentLocation,
                                    1,
                                    new Particle.DustOptions(Color.RED, 1)
                            );
                        }
                    }.runTaskTimer(Main.getPlugin(), 1L, 1L);

                    // Đặt trạng thái bắn
                    canShoot.put(playerUUID, false);
                    double cooldownSeconds = PlayerDataManager.getAttackCooldown(player, 3.0);
                    long cooldownTicks = (long) (cooldownSeconds * 20);

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            canShoot.put(playerUUID, true);
                        }
                    }.runTaskLater(Main.getPlugin(), cooldownTicks);
                }
            } else {
                event.setCancelled(true);
            }
        }

        // Hủy sự kiện nhấp chuột phải khi cầm CROSSBOW
        if (item.getType() == Material.CROSSBOW && event.getAction().name().contains("RIGHT_CLICK")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBacThayPhaoSungDanhThuong(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            String playerCLASS = PlayerDataManager.getPlayerClass(player);

            if (playerCLASS.equalsIgnoreCase("XATHU")) {
                // Kiểm tra nếu không phải Crossbow
                if (player.getInventory().getItemInMainHand().getType() != Material.CROSSBOW) {
                    event.setCancelled(true); // Hủy sát thương
                    player.sendMessage(ChatColor.RED + "Bạn không thể sử dụng đòn đánh cận chiến!");
                    return;
                }

                // Kiểm tra khoảng cách giữa người chơi và mục tiêu (ví dụ: 3 mét)
                if (event.getEntity() instanceof LivingEntity target) {
                    double distance = player.getLocation().distance(target.getLocation());

                    // Nếu khoảng cách quá gần (dưới 3 mét), hủy sự kiện
                    if (distance < 1) {
                        event.setCancelled(true);
                        player.sendMessage(ChatColor.RED + "Không thể tấn công mục tiêu ở khoảng cách quá gần!");
                        return;
                    }
                }

                // Kiểm tra trạng thái bắn
                if (canShoot.getOrDefault(player.getUniqueId(), false)){
                    event.setCancelled(true); // Hủy sát thương
                    return;
                }
            }
        }
    }

}
