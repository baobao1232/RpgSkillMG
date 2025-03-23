package king.rpgtest.PlayerDeathSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.SoulSystem.SoulManager;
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
import org.bukkit.event.player.*;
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
    private final Map<UUID, Boolean> canRespawnMap = new HashMap<>();

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerTakeDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

            // Tính lượng máu còn lại sau khi nhận sát thương
            double finalHealth = player.getHealth() - event.getFinalDamage();

            if (finalHealth <= 0) {
                event.setCancelled(true); // Hủy bỏ cái chết mặc định
                player.setHealth(1.0); // Đặt máu về 1 để ngăn người chơi chết ngay lập tức
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_DEATH, 1.0f, 1.0f);

                if (playerData == null) {
                    Bukkit.getLogger().warning("PlayerData is null for player: " + player.getName());
                    return;
                }

                // Kiểm tra nếu sát thương đến từ một thực thể (Entity)
                Player killer = null;
                if (event instanceof EntityDamageByEntityEvent entityEvent) {
                    if (entityEvent.getDamager() instanceof Player) {
                        killer = (Player) entityEvent.getDamager();
                    }
                }

                // Xử lý khi người chơi chết
                handlePlayerDeath(player, killer, playerData);

                // Thông báo về cái chết
                if (killer != null) {
                    Bukkit.getServer().broadcastMessage(ChatColor.RED + player.getName() + " đã bị " + killer.getName() + " giết!");
                } else {
                    Bukkit.getServer().broadcastMessage(ChatColor.RED + player.getName() + " đã bị giết bởi "
                            + event.getCause().name().toLowerCase().replace("_", " ") + "!");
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

    @EventHandler
    public void onClickDeath(PlayerInteractEvent event){
        Player player = event.getPlayer();
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())){
            event.setCancelled(true);
        }
    }

    private void handlePlayerDeath(Player player, Player killer, PlayerData playerData) {
        // Xóa buff khi chết
        if (Buff.hasAnyBuff(player)) {
            Buff.removeAllBuffs(player);
        }
        PlayerDeathManager.addDeadPlayer(player.getUniqueId());

        Location deathLocation = player.getLocation();

        // **Tạo ArmorStand đại diện cho người chết**
        ArmorStand armorStand = (ArmorStand) player.getWorld().spawnEntity(deathLocation, EntityType.ARMOR_STAND);
        armorStand.setCustomName(player.getName());
        armorStand.setCustomNameVisible(true);
        armorStand.setVisible(false);
        armorStand.setGravity(true);

        setArmorStandPlayerHead(armorStand, player);

        PersistentDataContainer container = armorStand.getPersistentDataContainer();
        container.set(new NamespacedKey(Main.getPlugin(), "player_uuid"), PersistentDataType.STRING, player.getUniqueId().toString());
        container.set(new NamespacedKey(Main.getPlugin(), "player_deadth_name"), PersistentDataType.STRING, player.getName());

        ItemStack item = new ItemStack(Material.PAPER);
        int currentDeathID = playerData.getCurrentDeathId();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(currentDeathID);
            item.setItemMeta(meta);
        }
        armorStand.getEquipment().setHelmet(item);
        armorStandMap.put(player.getUniqueId(), armorStand);

        // **Set chế độ Spectator**
        player.setGameMode(GameMode.SPECTATOR);
        player.setFlying(false);
        canRespawnMap.put(player.getUniqueId(), false); // Ban đầu không thể respawn

        // **Bắt đầu bộ đếm chờ hồi sinh**
        new BukkitRunnable() {
            private int countdown = 30;

            @Override
            public void run() {
                if (player.getGameMode() != GameMode.SPECTATOR) {
                    cancel();
                    return;
                }

                if (countdown > 0) {
                    player.sendTitle(ChatColor.RED + "Bạn đã chết!", ChatColor.YELLOW + "Hồi sinh sau " + countdown + " giây...", 10, 20, 10);

                    if (countdown == 20) {
                        player.sendMessage(ChatColor.YELLOW + "💀 Bạn có thể sử dụng /respawn để hồi sinh ngay lập tức!");
                        canRespawnMap.put(player.getUniqueId(), true); // Cho phép dùng lệnh /respawn
                    }
                    countdown--;
                } else {
                    respawnPlayer(player, killer);
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }

    // Xử lý hồi sinh người chơi
    private void respawnPlayer(Player player, Player killer) {
        int currentSoul = SoulManager.currentSoul(player);
        int newSoul = SoulManager.deductRandomSoulPoints(currentSoul);
        PlayerDeathManager.removeDeadPlayer(player.getUniqueId());
        Location safeLocation = new Location(Bukkit.getWorld("maprework"), 932, 67, -1216  );
        player.teleport(safeLocation);
        player.setGameMode(GameMode.SURVIVAL);
        player.setHealth(player.getMaxHealth() / 2.0);
        TakePlayerExp(player, killer);
        SoulManager.setSoul(player, newSoul);
        player.sendMessage(ChatColor.GREEN + "Bạn đã được đưa về thành dưỡng thương!");
        ArmorStand stand = armorStandMap.remove(player.getUniqueId());
        if (stand != null) {
            stand.remove();
        }
        canRespawnMap.remove(player.getUniqueId());
    }

    // Xử lý lệnh /respawn
    @EventHandler
    public void onRespawnCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (event.getMessage().equalsIgnoreCase("/respawn")) {
            if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                if (canRespawnMap.getOrDefault(player.getUniqueId(), false)) {
                    event.setCancelled(true);
                    respawnPlayer(player, null);
                } else {
                    player.sendMessage(ChatColor.RED + "❌ Bạn chưa thể sử dụng /respawn!");
                    event.setCancelled(true);
                }
            }
        }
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
            CharacterData charData = PlayerDataManager.getCharacterData(player);
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
            if(killer instanceof Player){
                if (killer != null) {
                    // Thêm người giết vào danh sách kẻ thù của người chơi bị giết
                    playerData.addEnemy(killer.getName());
                    killer.sendMessage(ChatColor.RED + "Bạn đã được thêm vào danh sách kẻ thù của " + player.getName());
                }
            }

            // Trừ exp khi chết
            int currentExp = charData.getEXP();
            int expToSubtract = (int) (currentExp * 0.1);
            int newExp = currentExp - expToSubtract;

            // Đảm bảo exp không âm
            if (newExp < 0) {
                newExp = 0;
            }

            // Cập nhật exp mới cho người chơi
            charData.setEXP(newExp);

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

    @EventHandler
    public void onSpectatorScroll(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR && PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "❌ Bạn không thể chọn người chơi khi đã chết!");
        }
    }

    // Chặn nhấn số hotbar để chọn người chơi
    @EventHandler
    public void onSpectatorHotbarSelect(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (player.getGameMode() == GameMode.SPECTATOR && PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "❌ Bạn không thể chọn người chơi khi đã chết!");
        }
    }

    // Chặn mở menu Spectator (F3 + N hoặc swap hand)
    @EventHandler
    public void onSpectatorSwapHand(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR && PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "❌ Bạn không thể mở menu Spectator khi đã chết!");
        }
    }

    // Chặn Spectator teleport qua Spectator menu
    @EventHandler
    public void onSpectatorTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR && PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "❌ Bạn không thể dịch chuyển khi đã chết!");
        }
    }

}
