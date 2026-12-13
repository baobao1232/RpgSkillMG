package king.rpgtest.HorseSystem;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import com.ticxo.modelengine.api.model.bone.manager.BehaviorManager;
import com.ticxo.modelengine.api.model.bone.manager.MountManager;
import com.ticxo.modelengine.api.model.bone.type.Mount;
import com.ticxo.modelengine.api.mount.controller.MountControllerTypes;
import io.lumine.mythic.api.adapters.AbstractLocation;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.core.mobs.ActiveMob;
import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class HorseListener implements Listener {
    private HorseManager horseManager;
    private JavaPlugin plugin;
    private final NamespacedKey horseOwnerKey;

    public HorseListener(HorseManager horseManager, JavaPlugin plugin) {
        this.horseManager = horseManager;
        this.plugin = plugin;
        this.horseOwnerKey = new NamespacedKey(plugin, "horseOwner");
    }

    // Lưu mob đã spawn của từng player
    public static Map<UUID, ActiveMob> summonedMounts = new HashMap<>();

    @EventHandler
    public void onHorseGUIClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        if (!event.getView().getTitle().equals("HorseInventory")) return;

        event.setCancelled(true);
        if (king.rpgtest.CombatSystem.CombatTag.deny(player,"summon-horse")) return;
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta()) return;

        ItemMeta meta = clickedItem.getItemMeta();
        if (meta == null || meta.getLore() == null) return;

        String horseKey = null;
        for (String line : meta.getLore()) {
            if (line.startsWith("§7ID: ")) {
                horseKey = line.replace("§7ID: ", "").trim();
                break;
            }
        }

        if (horseKey == null) return;

        Optional<MythicMob> optionalMob = MythicBukkit.inst().getMobManager().getMythicMob(horseKey);
        if (optionalMob.isEmpty()) {
            player.sendMessage("Không thể triệu hồi ngựa: ID không hợp lệ!");
            return;
        }

        MythicMob mob = optionalMob.get();

        // Kiểm tra và xóa ngựa cũ
        if (summonedMounts.containsKey(player.getUniqueId())) {
            ActiveMob oldMob = summonedMounts.get(player.getUniqueId());
            removeHorse(oldMob, player);
            summonedMounts.remove(player.getUniqueId());
        }

        // Spawn ngựa mới
        AbstractLocation mythicLocation = BukkitAdapter.adapt(player.getLocation());
        ActiveMob spawned = mob.spawn(mythicLocation, 1.0);

        if (spawned != null) {
            summonedMounts.put(player.getUniqueId(), spawned);
            Entity entity = spawned.getEntity().getBukkitEntity();

            // ĐÁNH DẤU OWNER BẰNG PERSISTENT DATA
            setHorseOwner(entity, player.getUniqueId());

            //player.sendMessage("§aĐã spawn ngựa, đang chuẩn bị mount...");

            // Sử dụng method mount với retry
            attemptMountWithRetry(entity, player, mob, 0);

            player.closeInventory();
        } else {
            player.sendMessage("Lỗi khi triệu hồi ngựa.");
        }
    }

    /**
     * Event khi player xuống xe/ngựa - XOÁ HORSE KHI XUỐNG
     * Hoạt động cho cả horse thường và ModelEngine mounts
     */
    @EventHandler
    public void onVehicleExit(VehicleExitEvent event) {
        if (event.getExited() instanceof Player) {
            final Player player = (Player) event.getExited();
            Entity vehicle = event.getVehicle();

            // Kiểm tra xem vehicle có phải là horse của player không
            if (isHorseOwner(vehicle, player)) {
                // Tìm ActiveMob tương ứng
                final ActiveMob mobToRemove = findPlayerHorse(player);

                if (mobToRemove != null) {
                    // Xoá horse sau 1 tick để tránh lỗi
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        removeHorse(mobToRemove, player);
                        summonedMounts.remove(player.getUniqueId());
                        //player.sendMessage("§6Đã xuống ngựa, ngựa đã biến mất.");
                    }, 1L);
                }
            }
        }
    }

    /**
     * Event khi player thoát game - XOÁ HORSE
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        final ActiveMob mob = summonedMounts.get(player.getUniqueId());
        if (mob != null) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                removeHorse(mob, player);
                summonedMounts.remove(player.getUniqueId());
            }, 1L);
        }
    }

    /**
     * Đánh dấu owner của horse bằng PersistentDataContainer
     */
    private void setHorseOwner(Entity entity, UUID ownerUUID) {
        entity.getPersistentDataContainer().set(horseOwnerKey, PersistentDataType.STRING, ownerUUID.toString());
    }

    /**
     * Lấy owner của horse từ PersistentDataContainer
     */
    private UUID getHorseOwner(Entity entity) {
        String ownerUUIDString = entity.getPersistentDataContainer().get(horseOwnerKey, PersistentDataType.STRING);
        if (ownerUUIDString != null) {
            return UUID.fromString(ownerUUIDString);
        }
        return null;
    }

    /**
     * Kiểm tra xem player có phải là owner của horse không
     */
    private boolean isHorseOwner(Entity entity, Player player) {
        UUID ownerUUID = getHorseOwner(entity);
        return ownerUUID != null && ownerUUID.equals(player.getUniqueId());
    }

    /**
     * Helper method để tìm horse của player
     */
    private ActiveMob findPlayerHorse(Player player) {
        for (Map.Entry<UUID, ActiveMob> entry : summonedMounts.entrySet()) {
            if (entry.getKey().equals(player.getUniqueId())) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * Thử mount với retry mechanism - ĐÃ THÊM KIỂM TRA OWNER
     */
    private void attemptMountWithRetry(Entity entity, Player owner, MythicMob mob, int attempt) {
        if (attempt >= 5) { // Max 5 lần thử
            owner.sendMessage("§cKhông thể mount ngựa sau nhiều lần thử!");
            return;
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!owner.isOnline() || !entity.isValid()) return;
            if (king.rpgtest.CombatSystem.CombatTag.deny(owner,"summon-horse")) {
                ActiveMob active=summonedMounts.get(owner.getUniqueId());
                if(active!=null&&active.getEntity().getBukkitEntity().equals(entity)){
                    removeHorse(active,owner);summonedMounts.remove(owner.getUniqueId());
                }
                return;
            }
            ModeledEntity modeledEntity = ModelEngineAPI.getModeledEntity(entity);

            if (modeledEntity != null) {
                // Kiểm tra xem model có active models không
                if (!modeledEntity.getModels().isEmpty()) {
                    for (ActiveModel model : modeledEntity.getModels().values()) {
                        Optional<? extends BehaviorManager<? extends Mount>> mountManagerOpt = model.getMountManager();

                        if (mountManagerOpt.isPresent()) {
                            BehaviorManager<? extends Mount> behaviorManager = mountManagerOpt.get();

                            if (behaviorManager instanceof MountManager mountManager) {
                                // KIỂM TRA OWNER TRƯỚC KHI MOUNT
                                Entity currentDriver = mountManager.getDriver();

                                // Nếu có driver khác owner -> đá xuống
                                if (currentDriver != null && !isHorseOwner(entity, (Player) currentDriver)) {
                                    mountManager.dismountDriver();
                                    currentDriver = null;
                                }

                                // Nếu đã mount thành công cho owner
                                if (currentDriver != null && currentDriver.getUniqueId().equals(owner.getUniqueId())) {
                                    //owner.sendMessage("§aĐã mount thành công!");
                                    return;
                                }

                                // Chỉ cho owner mount
                                if (isHorseOwner(entity, owner)) {
                                    boolean mounted = mountManager.mountDriver(owner, MountControllerTypes.WALKING);

                                    if (mounted) {
                                        //owner.sendMessage("§aĐã mount thành công ngựa: " + mob.getDisplayName());
                                    } else {
                                        owner.sendMessage("§eThử mount lần " + (attempt + 1) + " thất bại, thử lại...");
                                        attemptMountWithRetry(entity, owner, mob, attempt + 1);
                                    }
                                } else {
                                    owner.sendMessage("§cBạn không phải chủ sở hữu của ngựa này!");
                                }
                                return;
                            }
                        }
                        break;
                    }
                }

                // Nếu đến đây mà chưa mount được, thử lại
                owner.sendMessage("§eModel chưa sẵn sàng, thử lại lần " + (attempt + 1));
                attemptMountWithRetry(entity, owner, mob, attempt + 1);

            } else if (entity instanceof Horse) {
                // Xử lý horse thông thường với kiểm tra owner
                handleRegularHorseMount((Horse) entity, owner, mob);
            } else {
                // Model chưa load xong, thử lại
                owner.sendMessage("§eModel chưa load xong, thử lại lần " + (attempt + 1));
                attemptMountWithRetry(entity, owner, mob, attempt + 1);
            }
        }, 10L * (attempt + 1)); // Delay tăng dần: 10, 20, 30, 40, 50 ticks
    }

    /**
     * Xử lý mount cho horse thông thường với kiểm tra owner
     */
    private void handleRegularHorseMount(Horse horse, Player owner, MythicMob mob) {
        // KIỂM TRA OWNER
        if (!isHorseOwner(horse, owner)) {
            owner.sendMessage("§cBạn không phải chủ sở hữu của ngựa này!");
            return;
        }

        Map<String, Double> options = HorseManager.extractDoubleOptions(mob);
        double speed = options.getOrDefault("Speed", 0.1);
        double jump = options.getOrDefault("JumpStrength", 0.1);
        double maxHealth = options.getOrDefault("MaxHealth", 10.0);

        horse.setTamed(true);
        horse.setOwner(owner);
        horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));

        horse.setJumpStrength(jump);
        horse.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(speed);
        horse.getAttribute(Attribute.MAX_HEALTH).setBaseValue(maxHealth);
        horse.setHealth(maxHealth);

        // Đảm bảo chỉ owner được cưỡi - ĐÁ NGƯỜI LẠ XUỐNG
        List<Entity> passengersToRemove = new ArrayList<>();
        for (Entity passenger : horse.getPassengers()) {
            if (!passenger.getUniqueId().equals(owner.getUniqueId())) {
                passengersToRemove.add(passenger);
            }
        }
        for (Entity passenger : passengersToRemove) {
            horse.removePassenger(passenger);
            if (passenger instanceof Player) {
                ((Player) passenger).sendMessage("§cBạn bị đá xuống ngựa vì không phải chủ sở hữu!");
            }
        }

        // Cho owner cưỡi
        if (!horse.getPassengers().contains(owner)) {
            horse.addPassenger(owner);
        }

        //owner.sendMessage("§aĐã triệu hồi và cưỡi ngựa: " + mob.getDisplayName());
    }

    /**
     * Method xóa ngựa an toàn
     */
    private void removeHorse(ActiveMob mob, Player player) {
        if (mob != null && mob.getEntity() != null && mob.getEntity().isValid()) {
            Entity entity = mob.getEntity().getBukkitEntity();

            ModeledEntity modeledEntity = ModelEngineAPI.getModeledEntity(entity);
            if (modeledEntity != null) {
                for (ActiveModel model : modeledEntity.getModels().values()) {
                    Optional<? extends BehaviorManager<? extends Mount>> mountManagerOpt = model.getMountManager();
                    if (mountManagerOpt.isPresent()) {
                        BehaviorManager<? extends Mount> behaviorManager = mountManagerOpt.get();
                        if (behaviorManager instanceof MountManager mountManager) {
                            mountManager.dismountDriver();
                        }
                    }
                    break;
                }
            }

            entity.remove();
        }
    }

    @SuppressWarnings("unchecked")
    public static void startMountMonitorTask(JavaPlugin plugin) {
        new BukkitRunnable() {
            @Override
            public void run() {
                List<UUID> toRemove = new ArrayList<>();

                for (Map.Entry<UUID, ActiveMob> entry : summonedMounts.entrySet()) {
                    UUID playerUUID = entry.getKey();
                    ActiveMob mob = entry.getValue();
                    Player player = Bukkit.getPlayer(playerUUID);

                    // Kiểm tra player offline
                    if (player == null || !player.isOnline()) {
                        removeMountSafe(mob);
                        toRemove.add(playerUUID);
                        continue;
                    }

                    // Kiểm tra mount
                    Entity entity = mob.getEntity().getBukkitEntity();
                    if (!entity.isValid()) {
                        toRemove.add(playerUUID);
                        continue;
                    }

                    // KHÔNG làm gì cả - để events xử lý việc xuống ngựa
                }

                // Xóa các mount không còn valid
                for (UUID uuid : toRemove) {
                    summonedMounts.remove(uuid);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    /**
     * Remove mount an toàn
     */
    private static void removeMountSafe(ActiveMob mob) {
        if (mob != null && mob.getEntity() != null && mob.getEntity().isValid()) {
            Entity entity = mob.getEntity().getBukkitEntity();

            ModeledEntity modeledEntity = ModelEngineAPI.getModeledEntity(entity);
            if (modeledEntity != null) {
                for (ActiveModel model : modeledEntity.getModels().values()) {
                    Optional<? extends BehaviorManager<? extends Mount>> mountManagerOpt = model.getMountManager();
                    if (mountManagerOpt.isPresent()) {
                        BehaviorManager<? extends Mount> behaviorManager = mountManagerOpt.get();
                        if (behaviorManager instanceof MountManager mountManager) {
                            mountManager.dismountDriver();
                        }
                    }
                    break;
                }
            }

            entity.remove();
        }
    }
}