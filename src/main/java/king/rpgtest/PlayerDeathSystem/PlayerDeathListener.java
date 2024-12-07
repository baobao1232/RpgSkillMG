package king.rpgtest.PlayerDeathSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDeathListener implements Listener {
    public static final Map<UUID, ArmorStand> armorStandMap = new HashMap<>();

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerChet(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player player) {
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

            // Tính lượng máu cuối cùng sau khi bị đánh
            double finalHealth = player.getHealth() - event.getFinalDamage();

            if (finalHealth <= 0) {
                event.setCancelled(true); // Hủy bỏ sự kiện chết
                player.setHealth(1.0); // Đặt máu về 1 để ngăn người chơi chết ngay lập tức
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_DEATH, 1.0f, 1.0f);

                if (playerData == null) {
                    Bukkit.getLogger().warning("PlayerData is null for player: " + player.getName());
                    return; // Nếu không có dữ liệu của người chơi, dừng tại đây
                }

                // Lấy kẻ tấn công (nếu có)
                Player killer = null;
                if (event.getDamager() instanceof Player) {
                    killer = (Player) event.getDamager();
                }

                // Xử lý logic cái chết
                handlePlayerDeath(player, killer, playerData);

                // Thông báo ai đã giết
                if (killer != null) {
                    Bukkit.getServer().broadcastMessage(ChatColor.RED + player.getName() + " đã bị " + killer.getName() + " giết!");
                } else {
                    Bukkit.getServer().broadcastMessage(ChatColor.RED + player.getName() + " đã bị giết!");
                }
            }
        }
    }


    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true); // Ngăn chặn di chuyển khi đang ở chế độ SPECTATOR
        }
    }

    @EventHandler
    public void onUseCMD(PlayerCommandPreprocessEvent event){
        Player player = event.getPlayer();
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())){
            event.setCancelled(true);
        }
    }

    private void handlePlayerDeath(Player player, Player killer, PlayerData playerData) {
        // Xóa tất cả buff của người chơi khi chết
        if (Buff.hasAnyBuff(player)) {
            Buff.removeAllBuffs(player);
        }
        PlayerDeathManager.addDeadPlayer(player.getUniqueId());

        Location deathLocation = player.getLocation();

        ArmorStand armorStand = (ArmorStand) player.getWorld().spawnEntity(deathLocation, EntityType.ARMOR_STAND);
        // Set player to spectator mode
        player.setGameMode(GameMode.SPECTATOR);
        player.setFlying(false);

        // Spawn armor stand at the death location
        armorStand.setCustomName(player.getName());
        armorStand.setCustomNameVisible(true);
        armorStand.setVisible(false); // Make the armor stand invisible
        armorStand.setGravity(true); // Bật trọng lực cho armor stand

        setArmorStandPlayerHead(armorStand, player);

        PersistentDataContainer container = armorStand.getPersistentDataContainer();
        container.set(new NamespacedKey(Main.getPlugin(), "player_uuid"), PersistentDataType.STRING, player.getUniqueId().toString());
        container.set(new NamespacedKey(Main.getPlugin(), "player_deadth_name"), PersistentDataType.STRING, player.getName());

        // Give the armor stand an item
        ItemStack item = new ItemStack(Material.PAPER); // Có thể thay đổi loại item
        int currentDeathID = playerData.getCurrentDeathId();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(currentDeathID); // Set model data ID
            item.setItemMeta(meta); // Gán lại item meta đã cập nhật
        }
        armorStand.getEquipment().setHelmet(item);

        // Save the ArmorStand to the map
        armorStandMap.put(player.getUniqueId(), armorStand);

        // Không cần dịch chuyển ArmorStand, để nó rơi tự do

        // Schedule a task to check if the player has been revived
        new BukkitRunnable() {
            private int countdown = 15;

            @Override
            public void run() {
                if (countdown > 0) {
                    player.sendTitle(ChatColor.RED + "You are dead!", ChatColor.YELLOW + "Respawning in " + countdown + " seconds...", 10, 20, 10);
                    countdown--;
                } else {
                    if (player.getGameMode() == GameMode.SPECTATOR) {
                        // If still in spectator mode after 10 seconds, teleport to the designated safe location
                        Location safeLocation = new Location(Bukkit.getWorld("rpg"), 1110, 96.5, -723); // Replace with your safe location
                        player.teleport(safeLocation);
                        player.setGameMode(GameMode.SURVIVAL);
                        double maxHealth = player.getMaxHealth();
                        player.setHealth(maxHealth / 2.0);
                        TakePlayerExp(player, killer);
                        player.sendMessage(ChatColor.GREEN + "Bạn đã được đưa về thành dưỡng thương!");
                        PlayerDeathManager.removeDeadPlayer(player.getUniqueId());
                        // Remove the ArmorStand
                        ArmorStand stand = armorStandMap.remove(player.getUniqueId());
                        if (stand != null) {
                            stand.remove();
                        }
                    }
                    cancel(); // Stop the task
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // Schedule to run every second (20 ticks)
    }


    public static void setArmorStandPlayerHead(ArmorStand armorStand, Player player) {
        ItemStack playerHead = getPlayerHead(player);
        armorStand.getEquipment().setHelmet(playerHead);
    }

    private static ItemStack getPlayerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(player);
            head.setItemMeta(meta);
        }
        return head;
    }

    private static void TakePlayerExp(Player player, Player killer){
        UUID playerUUID = player.getUniqueId();
        if (PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);

            if(killer instanceof Player){
                if (killer != null) {
                    // Thêm người giết vào danh sách kẻ thù của người chơi bị giết
                    playerData.addEnemy(killer.getName());
                    killer.sendMessage(ChatColor.RED + "Bạn đã được thêm vào danh sách kẻ thù của " + player.getName());
                }
            }

            // Trừ exp khi chết
            int currentExp = playerData.getEXP();
            int expToSubtract = (int) (currentExp * 0.1);
            int newExp = currentExp - expToSubtract;

            // Đảm bảo exp không âm
            if (newExp < 0) {
                newExp = 0;
            }

            // Cập nhật exp mới cho người chơi
            playerData.setEXP(newExp);

            // Cập nhật lại cache
            PlayerDataManager.getPlayerDataCache().put(playerUUID, playerData);

            // Thông báo cho người chơi về việc mất exp
            player.sendMessage(ChatColor.RED + "Bạn đã mất " + expToSubtract + " exp sau khi chết.");
        } else {
            // Người chơi không có trong cache
            Bukkit.getLogger().info("Không tìm thấy dữ liệu của người chơi trong cache.");
        }
    }

    @EventHandler
    public void onClickGuiCostume(InventoryClickEvent event) {
        // Kiểm tra xem người chơi có đang tương tác với Death Inventory hay không
        if (event.getView().getOriginalTitle().equals("Kho bia mộ")) {
            Player player = (Player) event.getWhoClicked();
            event.setCancelled(true); // Ngăn chặn hành động mặc định

            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null && clickedItem.getType() != Material.AIR) {
                // Lấy model data ID
                int modelDataId = clickedItem.getItemMeta().getCustomModelData();

                // Cập nhật currentDeathId
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                if (playerData != null) {
                    playerData.setCurrentDeathId(modelDataId);
                    event.getWhoClicked().sendMessage(ChatColor.GREEN + "Đã cập nhật Current Death ID thành: " + modelDataId);
                }
            }
        }
    }
}
