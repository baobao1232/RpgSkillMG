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
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class HorseListener implements Listener {
    private HorseManager horseManager;

    public HorseListener(HorseManager horseManager) {
        this.horseManager = horseManager;
    }

    // Lưu mob đã spawn của từng player
    public static Map<UUID, ActiveMob> summonedMounts = new HashMap<>();

    @EventHandler
    public void onHorseGUIClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        if (!event.getView().getTitle().equals("HorseInventory")) return;

        event.setCancelled(true);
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

        if (summonedMounts.containsKey(player.getUniqueId())) {
            ActiveMob oldMob = summonedMounts.get(player.getUniqueId());
            if (oldMob.getType().getInternalName().equalsIgnoreCase(horseKey)) {
                if (oldMob.getEntity().isValid()) oldMob.getEntity().remove();
                summonedMounts.remove(player.getUniqueId());
//                player.sendMessage("Đã huỷ triệu hồi ngựa: " + mob.getDisplayName());
                player.closeInventory();
                return;
            }
            if (oldMob.getEntity().isValid()) oldMob.getEntity().remove();
            summonedMounts.remove(player.getUniqueId());
        }

        AbstractLocation mythicLocation = BukkitAdapter.adapt(player.getLocation());
        ActiveMob spawned = mob.spawn(mythicLocation, 1.0);
        if (spawned != null) {
            spawned.setOwner(player.getUniqueId());
            summonedMounts.put(player.getUniqueId(), spawned);
            Entity entity = spawned.getEntity().getBukkitEntity();

            // Nếu là ModelEngine model
            new BukkitRunnable() {
                @Override
                public void run() {
                    ModeledEntity modeledEntity = ModelEngineAPI.getModeledEntity(entity);
                    if (modeledEntity != null) {
                        for (ActiveModel model : modeledEntity.getModels().values()) {
                            model.getMountManager().ifPresent(mountManager -> {
                                if (mountManager != null) {
                                    mountManager.mountDriver(player, MountControllerTypes.WALKING);
                                }
                            });
                            break;
                        }
                    } else if (entity instanceof org.bukkit.entity.Horse horse) {
                    Map<String, Double> options = HorseManager.extractDoubleOptions(mob);
                    double speed = options.getOrDefault("Speed", 0.1);
                    double jump = options.getOrDefault("JumpStrength", 0.1);
                    double maxHealth = options.getOrDefault("MaxHealth", 10.0);

                    horse.setTamed(true);
                    horse.setOwner(player);
                    horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));

                    horse.setJumpStrength(jump);
                    horse.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(speed);
                    horse.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHealth);
                    horse.setHealth(maxHealth);

                    horse.addPassenger(player);
//                    player.sendMessage("§aĐã triệu hồi và cưỡi ngựa thuần Minecraft.");
                } else {
//                        player.sendMessage("⚠️ Không phải model hay ngựa thuần.");
                    }
                }
            }.runTaskLater(JavaPlugin.getProvidingPlugin(getClass()), 2L);

//            player.sendMessage("Đã triệu hồi ngựa: " + mob.getDisplayName());
            player.closeInventory();
        } else {
            player.sendMessage("Lỗi khi triệu hồi ngựa.");
        }
    }


    @SuppressWarnings("unchecked")
    public static void startMountMonitorTask(JavaPlugin plugin) {
        new BukkitRunnable() {
            @Override
            public void run() {
                List<UUID> toRemove = new ArrayList<>(); // Danh sách tạm thời để lưu UUID cần xóa
                for (Map.Entry<UUID, ActiveMob> entry : summonedMounts.entrySet()) {
                    UUID uuid = entry.getKey();
                    ActiveMob mob = entry.getValue();
                    Player player = Bukkit.getPlayer(uuid);
                    // Kiểm tra xem người chơi có còn online không
                    if (player == null || !player.isOnline()) {
                        // Nếu người chơi offline, xoá mount
                        Entity entity = mob.getEntity().getBukkitEntity();
                        if (entity.isValid()) entity.remove();
                        toRemove.add(uuid); // Thêm UUID vào danh sách cần xóa
//                        Bukkit.getLogger().info("Removed mount for offline player: " + uuid);
                        continue;
                    }
                    // Kiểm tra mount
                    Entity entity = mob.getEntity().getBukkitEntity();
                    ModeledEntity modeled = ModelEngineAPI.getModeledEntity(entity);
                    if (modeled != null) {
                        for (ActiveModel model : modeled.getModels().values()) {
                            Optional<? extends BehaviorManager<? extends Mount>> optBehavior = model.getMountManager();
                            if (optBehavior.isPresent()) {
                                BehaviorManager<? extends Mount> behavior = optBehavior.get();
                                if (behavior instanceof MountManager mountManager) {
                                    Entity driverEntity = mountManager.getDriver();  // Lấy Entity
                                    if (driverEntity instanceof LivingEntity driver) {  // Kiểm tra và ép kiểu
                                        // Kiểm tra xem driver có phải là Player và UUID có khớp không
                                        if (!(driver instanceof Player) || !driver.getUniqueId().equals(uuid)) {
                                            // Không có ai cưỡi, hoặc không phải player, hoặc player khác → xoá mount
                                            if (entity.isValid()) entity.remove();
                                            toRemove.add(uuid); // Thêm UUID vào danh sách cần xóa
//                                            Bukkit.getLogger().info("Removed mount for player " + uuid + " because of invalid driver.");
//                                            // Gửi thông báo nếu player còn online
//                                            if (player.isOnline()) {
//                                                player.sendMessage("§cBạn đã xuống ngựa. Ngựa đã biến mất.");
//                                            }
                                        }
                                    } else {
                                        // Nếu driverEntity không phải là LivingEntity (có thể là null hoặc loại khác)
                                        if (entity.isValid()) entity.remove();
                                        toRemove.add(uuid); // Thêm UUID vào danh sách cần xóa
                                        //Bukkit.getLogger().info("Removed mount for player " + uuid + " because driver is not a LivingEntity.");
                                        // Gửi thông báo nếu player còn online
//                                        if (player.isOnline()) {
//                                            player.sendMessage("§cNgựa đã biến mất vì không có người cưỡi.");
//                                        }
                                    }
                                }
                            }
                        }
                    }else if (entity instanceof Horse) {
                        ActiveMob activeMob = MythicBukkit.inst().getMobManager().getMythicMobInstance(entity);
                        if (activeMob != null) {
                            // Kiểm tra xem player có đang cưỡi con mob này không
                            if (!(entity.getPassengers().contains(player))) {
                                // Nếu player KHÔNG cưỡi, thì xoá
                                if (entity.isValid()) entity.remove();
                                toRemove.add(uuid);
//                                Bukkit.getLogger().info("Removed MythicMobs horse for player " + uuid + " (not being ridden)");
//                                if (player != null && player.isOnline()) {
//                                    player.sendMessage("§cNgựa MythicMobs đã biến mất vì không có người cưỡi.");
//                                }
                            }
                        }
                    }
                }
                // Xóa các mục đã lưu trong danh sách tạm thời
                for (UUID uuid : toRemove) {
                    summonedMounts.remove(uuid);
//                    Bukkit.getLogger().info("Successfully removed player " + uuid + " from summonedMounts.");
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }
}
