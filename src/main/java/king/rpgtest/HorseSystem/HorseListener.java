package king.rpgtest.HorseSystem;

import io.lumine.mythic.api.adapters.AbstractLocation;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import io.lumine.mythic.core.mobs.ActiveMob;
import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.spigotmc.event.entity.EntityMountEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class HorseListener implements Listener {
    private HorseManager horseManager;

    public HorseListener(HorseManager horseManager) {
        this.horseManager = horseManager;
    }

    // Lưu mob đã spawn của từng player
    private final Map<UUID, ActiveMob> summonedMounts = new HashMap<>();

    @EventHandler
    public void onHorseGUIClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        if (!event.getView().getTitle().equals("HorseInventory")) return;

        event.setCancelled(true); // Không cho lấy item ra
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta()) return;

        ItemMeta meta = clickedItem.getItemMeta();
        if (meta == null || meta.getLore() == null) return;

        // Lấy horseKey từ lore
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

        // Nếu đã có mob được triệu hồi trước đó
        if (summonedMounts.containsKey(player.getUniqueId())) {
            ActiveMob oldMob = summonedMounts.get(player.getUniqueId());

            // Nếu đang click lại đúng con đang spawn → huỷ triệu hồi
            if (oldMob.getType().getInternalName().equalsIgnoreCase(horseKey)) {
                if (oldMob.getEntity().isValid()) oldMob.getEntity().remove();
                summonedMounts.remove(player.getUniqueId());
                player.sendMessage("Đã huỷ triệu hồi ngựa: " + mob.getDisplayName());
                player.closeInventory();
                return;
            }

            // Nếu là con khác thì xoá con cũ để spawn mới
            if (oldMob.getEntity().isValid()) oldMob.getEntity().remove();
            summonedMounts.remove(player.getUniqueId());
        }

        // Spawn mob mới
        AbstractLocation mythicLocation = BukkitAdapter.adapt(player.getLocation());
        ActiveMob spawned = mob.spawn(mythicLocation, 1.0);
        if (spawned != null) {
            spawned.setOwner(player.getUniqueId());
            summonedMounts.put(player.getUniqueId(), spawned);

            player.sendMessage("Đã triệu hồi ngựa: " + mob.getDisplayName());
            player.closeInventory();
        } else {
            player.sendMessage("Lỗi khi triệu hồi ngựa.");
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityInteract(PlayerInteractAtEntityEvent event) {
        Entity entity = event.getRightClicked();
        if (MythicBukkit.inst().getMobManager().isMythicMob(entity)) {
            Optional<ActiveMob> optionalMob = MythicBukkit.inst().getMobManager().getActiveMob(entity.getUniqueId());
            if (optionalMob.isPresent()) {
                ActiveMob activeMob = optionalMob.get();
                UUID owner = activeMob.getOwner().orElse(null);
                if (owner != null && !event.getPlayer().getUniqueId().equals(owner)) {
                    event.setCancelled(true);
                    event.getPlayer().sendMessage("Bạn không phải chủ nhân của sinh vật này!");
                    return; // Kết thúc hàm ngay sau khi hủy sự kiện
                }
            }
        }
    }

    @EventHandler
    public void onMountDeath(MythicMobDeathEvent event) {
        ActiveMob deadMob = event.getMob();
        UUID owner = deadMob.getOwner().orElse(null);

        if (owner != null && summonedMounts.containsKey(owner)) {
            ActiveMob current = summonedMounts.get(owner);

            // Đảm bảo đó chính là mob hiện tại đang triệu hồi
            if (current.getUniqueId().equals(deadMob.getUniqueId())) {
                summonedMounts.remove(owner);

                Player player = Bukkit.getPlayer(owner);
                if (player != null && player.isOnline()) {
                    player.sendMessage("Ngựa của bạn đã chết và bị xoá khỏi triệu hồi.");
                }
            }
        }
    }

//    @EventHandler
//    public void onPlayerInteract(PlayerInteractEvent event) {
//        Player player = event.getPlayer();
//        ItemStack item = event.getItem();
//        if (item != null && item.getType() == Material.SADDLE) {
//            Action action = event.getAction();
//            if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
//                ItemMeta meta = item.getItemMeta();
//                if (meta != null) {
//                    PersistentDataContainer container = meta.getPersistentDataContainer();
//                    if (container.has(new NamespacedKey(Main.getPlugin(), "horseKey"), PersistentDataType.STRING)) {
//                        String horseKey = container.get(new NamespacedKey(Main.getPlugin(), "horseKey"), PersistentDataType.STRING);
//                        //player.sendMessage("Item chứa horseKey: " + horseKey);
//                        // Debug message to show the UUID
//                        if (container.has(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING)) {
//                            String horseUUID = container.get(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING);
//                            //player.sendMessage("Item chứa horseUUID: " + horseUUID);
//                        }
//                        horseManager.summonHorse(player, item, horseKey);
//                    } else {
//                        player.sendMessage("Không tìm thấy horseKey trong item meta!");
//                    }
//                } else {
//                    player.sendMessage("Item meta là null!");
//                }
//            }
//        }
//    }
//
//    @EventHandler
//    public void CuoiNgua(PlayerInteractEntityEvent e) {
//        Entity entity = e.getRightClicked();
//        Player player = e.getPlayer();
//
//        // Kiểm tra nếu entity là con ngựa
//        if (entity instanceof Horse) {
//            Horse horse = (Horse) entity;
//
//            // Lấy UUID của chủ sở hữu từ PersistentDataContainer
//            String ownerUUID = horse.getPersistentDataContainer().get(new NamespacedKey(Main.getPlugin(), "horseOwner"), PersistentDataType.STRING);
//
//            // Gửi thông tin cho player để kiểm tra
////            player.sendMessage("OwnerUUID: " + ownerUUID);
////            player.sendMessage("UUID của bạn: " + player.getUniqueId());
//
//            // Nếu UUID của chủ sở hữu không khớp với UUID của player, hủy sự kiện
//            if (ownerUUID != null && !ownerUUID.equals(player.getUniqueId().toString())) {
//                e.setCancelled(true);
//                player.sendMessage("Bạn không thể cưỡi con ngựa của người khác!");
//            } else {
//                // Người chơi có quyền cưỡi con ngựa của chính mình
//                if (horse.getPassenger() == null) {
//                    horse.setPassenger(player);
//                    //player.sendMessage("Bạn đang cưỡi con ngựa của bạn!");
//                } else {
//                    player.sendMessage("Con ngựa đã có người cưỡi!");
//                }
//            }
//        }
//    }
//
////    @EventHandler
////    public void XoaNgua(PlayerInteractEntityEvent event) {
////        Player player = event.getPlayer();
////        Entity entity = event.getRightClicked();
////        ItemStack item = player.getInventory().getItemInMainHand(); // Lấy item trong tay của người chơi
////
////        // Kiểm tra nếu entity là một con ngựa và item là saddle
////        if (entity instanceof Horse && item.getType() == Material.SADDLE) {
////            Horse horse = (Horse) entity;
////            if (horse.getPassenger() != null) {
////                event.setCancelled(true);
////            }
////            // Kiểm tra metadata của item saddle
////            ItemMeta meta = item.getItemMeta();
////            if (meta != null && meta.getPersistentDataContainer().has(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING)) {
////                String itemHorseUUID = meta.getPersistentDataContainer().get(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING);
////
////                // Kiểm tra metadata của ngựa
////                PersistentDataContainer horseContainer = horse.getPersistentDataContainer();
////                if (horseContainer.has(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING)) {
////                    String horseUUID = horseContainer.get(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING);
////
////                    // Nếu UUID trùng khớp, hủy sự kiện và xóa ngựa
////                    if (itemHorseUUID.equals(horseUUID)) {
////                        horse.remove(); // Xóa ngựa khỏi thế giới
////                        //player.sendMessage("Ngựa của bạn đã bị xóa!");
////                        horseManager.unregisterHorse(player);
////                    }
////                }
////            }
////        }
////    }
//
//    @EventHandler
//    public void onMount(EntityMountEvent event) {
//        Entity entity = event.getMount();
//        Entity entityMount = event.getEntity();
//
//        // Kiểm tra nếu entity là con ngựa và entityMount là người chơi
//        if (entity instanceof Horse && entityMount instanceof Player) {
//            Horse horse = (Horse) entity;
//            Player player = (Player) entityMount;
//
//            // Kiểm tra nếu ngựa có metadata
//            PersistentDataContainer horseContainer = horse.getPersistentDataContainer();
//            if (horseContainer.has(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING)) {
//                String horseUUID = horseContainer.get(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING);
//
//                // Kiểm tra nếu item cầm trên tay người chơi là saddle
//                ItemStack item = player.getInventory().getItemInMainHand();
//                ItemMeta meta = item.getItemMeta();
//                if (meta != null && meta.getPersistentDataContainer().has(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING)) {
//                    String itemHorseUUID = meta.getPersistentDataContainer().get(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING);
//
//                    // Nếu UUID trùng khớp, xử lý xóa ngựa
//                    if (itemHorseUUID.equals(horseUUID)) {
//                        event.setCancelled(true);
//
//                        // Xóa ngựa khỏi thế giới
//                        horse.remove();
//                        player.sendMessage("Ngựa của bạn đã bị xóa!");
//                        horseManager.unregisterHorse(player);
//                    }
//                }
//            }
//        }
//    }
//
//
//
//    @EventHandler
//    public void onHorseDeath(EntityDeathEvent event) {
//        if (event.getEntity() instanceof Horse) {
//            Horse horse = (Horse) event.getEntity();
//            PersistentDataContainer container = horse.getPersistentDataContainer();
//
//            // Kiểm tra metadata của ngựa
//            if (container.has(new NamespacedKey(Main.getPlugin(), "horseUUID"), PersistentDataType.STRING)) {
//                event.getDrops().clear();
//                event.setDroppedExp(0);
//                // Có thể gửi tin nhắn cho người chơi nếu cần
//                // Player owner = (Player) horse.getOwner();
//                // if (owner != null) {
//                //     owner.sendMessage("Con ngựa của bạn đã bị tiêu diệt mà không rơi đồ.");
//                // }
//            }
//        }
//    }
//
//    @EventHandler
//    public void onInventoryClick(InventoryClickEvent event) {
//        // Kiểm tra nếu người chơi là người thực hiện hành động
//        if (event.getWhoClicked() instanceof Player) {
//            Player player = (Player) event.getWhoClicked();
//            Inventory inventory = event.getInventory();
//            ItemStack currentItem = event.getCurrentItem();
//
//            // Kiểm tra nếu inventory là của ngựa
//            if (inventory.getHolder() instanceof Horse) {
//                Horse horse = (Horse) inventory.getHolder();
//
//                // Kiểm tra nếu item hiện tại là saddle
//                if (currentItem != null && currentItem.getType() == Material.SADDLE) {
//                    // Ngăn không cho người chơi lấy saddle ra khỏi inventory
//                    event.setCancelled(true);
//                    //player.sendMessage("Bạn không thể lấy yên ngựa ra khỏi inventory!");
//                    return;
//                }
//            }
//        }
//    }

}
