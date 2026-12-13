package king.rpgtest.PlayerDeathSystem;

import king.rpgtest.Main;
import king.rpgtest.NPCSystem.NPCManager;
import king.rpgtest.NPCSystem.NPCSkillUser;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.SoulSystem.SoulManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Cast.CastManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class PlayerDeathListener implements Listener {
    public static final Map<UUID, ArmorStand> armorStandMap = new HashMap<>();
    private final Map<UUID, Boolean> canRespawnMap = new HashMap<>();
    private final HashMap<UUID, UUID> lastDamagerMap = new HashMap<>();
    public static final Map<UUID, Integer> deathExpMap = new HashMap<>();
    private final NPCManager npcManager;

    public PlayerDeathListener(NPCManager npcManager) {
        this.npcManager = npcManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerTakeDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        double finalHealth = player.getHealth() - event.getFinalDamage();
        if (finalHealth > 0) return; // Chưa chết thì không xử lý

        event.setCancelled(true); // Hủy chết mặc định
        player.setHealth(1.0); // Đặt máu về 1 để ngăn chết ngay lập tức
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_DEATH, 1.0f, 1.0f);

        // Lấy người gây sát thương cuối cùng
        Player killer = null;
        if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
            killer = getDamager(damageByEntityEvent.getDamager());
            if (killer != null) {
                Bukkit.getLogger().info("✅ Người giết là: " + killer.getName());
            } else {
                Bukkit.getLogger().info("❌ Không tìm thấy kẻ giết!");
            }
        }

        // Xử lý khi người chơi chết
        handlePlayerDeath(player, killer);
        dropItemsOnDeath(player);
        CastManager.clearCastEvent(player.getName());
        CastManager.setCastingStatus(player.getName(), false);
        // Tăng số kill cho kẻ giết
        if (killer != null) {
            PlayerData killerData = PlayerDataManager.getPlayerDataCache().get(killer.getUniqueId());
            if (killerData != null) {
                int newKills = killerData.getKILLER() + 1;
                killerData.setKILLER(newKills);

//                if (newKills >= 5) {
//                    PlayerDataManager.setPlayerSuffix(killer, "&CKILLER");
//                }
            }
            player.sendMessage("1");
            Bukkit.getServer().broadcastMessage(ChatColor.RED + player.getName() + " đã bị " + killer.getName() + " giết!");
        } else {
            player.sendMessage("2");
            Bukkit.getServer().broadcastMessage(ChatColor.RED + player.getName() + " đã bị giết bởi "
                    + event.getCause().name().toLowerCase().replace("_", " ") + "!");
        }

        // Xóa khỏi map để tránh lỗi
        lastDamagerMap.remove(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        Player damager = getDamager(event.getDamager());
        if (damager != null && damager instanceof Player) {
            lastDamagerMap.put(player.getUniqueId(), damager.getUniqueId()); // Lưu lại ai gây sát thương cuối cùng
            Bukkit.getLogger().info("Người gây sát thương cuối cùng: " + damager.getName());
        }
    }

    private Player getDamager(Entity entity) {
        if (entity instanceof Player) return (Player) entity;

        if (entity instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter; // Nếu là cung, trứng, fireball, tuyết => lấy người bắn
        }

        if (npcManager.getNPC((LivingEntity) entity) != null) {
            NPCSkillUser npc = npcManager.getNPC((LivingEntity) entity);

            Bukkit.getLogger().info("⚔ NPC " + npc.getName() + " đã gây sát thương!");
            return null;
        }


        if (entity instanceof ItemDisplay itemDisplay) {
            NamespacedKey key = new NamespacedKey(Main.getPlugin(), "shooter_uuid");
            PersistentDataContainer container = itemDisplay.getPersistentDataContainer();

            if (container.has(key, PersistentDataType.STRING)) {
                String shooterUUIDString = container.get(key, PersistentDataType.STRING);
                Bukkit.getLogger().info("🔍 PDC của ItemDisplay có UUID: " + shooterUUIDString);

                try {
                    UUID shooterUUID = UUID.fromString(shooterUUIDString);
                    Player shooter = Bukkit.getPlayer(shooterUUID);
                    if (shooter != null) {
                        Bukkit.getLogger().info("✅ Người bắn là: " + shooter.getName());
                        return shooter; // Trả về người bắn thực sự
                    } else {
                        Bukkit.getLogger().info("❌ Không tìm thấy Player từ UUID!");
                    }
                } catch (IllegalArgumentException e) {
                    Bukkit.getLogger().warning("❌ UUID trong PDC không hợp lệ: " + shooterUUIDString);
                }
            } else {
                Bukkit.getLogger().info("❌ PDC không có UUID của người bắn!");
            }
        }

        return null;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true); // Ngăn chặn di chuyển khi đang ở chế độ SPECTATOR
        }
    }

    @EventHandler
    public void onUseCMD(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClickDeath(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    private void handlePlayerDeath(Player player, Player killer) {
        // Xóa buff khi chết
        if (Buff.hasAnyBuff(player)) {
            Buff.removeAllBuffs(player);
        }
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        king.rpgtest.CombatSystem.CombatTag.clear(player);
        king.rpgtest.SkillSystem.Buff.StatusLifecycle.clear(player);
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
        TakePlayerExp(player, killer);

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
        String mainWorld = Main.getPlugin().getConfig().getString("Main-World");
        Location safeLocation = new Location(Bukkit.getWorld(mainWorld), 932, 67, -1216);
        player.teleport(safeLocation);
        player.setGameMode(GameMode.SURVIVAL);
        player.setHealth(player.getMaxHealth() / 2.0);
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

    private static void TakePlayerExp(Player player, Player killer) {
        if (player == null) {
            Bukkit.getLogger().info("Người chơi không hợp lệ.");
            return;
        }
        UUID playerUUID = player.getUniqueId();
        if (!PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
            Bukkit.getLogger().info("Không tìm thấy dữ liệu của người chơi trong cache.");
            return;
        }
        CharacterData charData = PlayerDataManager.getCharacterData(player);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
        if (killer != null) {
            playerData.addEnemy(killer.getName());
            killer.sendMessage(ChatColor.RED + "Bạn đã được thêm vào danh sách kẻ thù của " + player.getName());
        }
        int currentExp = charData.getEXP();
        if (currentExp <= 0) {
            Bukkit.getLogger().info("⚠️ Người chơi " + player.getName() + " không có EXP để trừ.");
            return;
        }
        Bukkit.getLogger().info("EXP trước khi trừ của " + player.getName() + " là: " + currentExp);
        int expToSubtract = (int) (currentExp * 0.1); // Tỉ lệ trừ EXP có thể thay đổi
        // Lưu exp đã mất để chuộc lại sau
        deathExpMap.merge(playerUUID, expToSubtract, Integer::sum);

        // Trừ EXP thực tế
        int newExp = Math.max(0, currentExp - expToSubtract);
        charData.setEXP(newExp);

        // Cập nhật cache
        PlayerDataManager.getPlayerDataCache().put(playerUUID, playerData);

        // Thông báo
        player.sendMessage(ChatColor.RED + "Bạn đã mất " + expToSubtract + " exp sau khi chết.");
    }

    @EventHandler
    public void onPlayerQuitonDeath(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        // Kiểm tra nếu người chơi đang chết
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            respawnPlayer(player, null);
//            // Làm bất cứ điều gì cần thiết khi player chết và rời khỏi
//            // Ví dụ: loại bỏ ArmorStand, dọn dẹp dữ liệu liên quan đến cái chết
//
//            ArmorStand stand = armorStandMap.remove(player.getUniqueId());
//            if (stand != null && stand.isValid()) {
//                stand.remove(); // Gỡ bỏ ArmorStand đại diện cho người chết
//            }
//
//            // Xóa dữ liệu về cái chết của player
//            PlayerDeathManager.removeDeadPlayer(player.getUniqueId());
        }

        if (deathExpMap.containsKey(uuid)) {
            deathExpMap.remove(uuid);
            Bukkit.getLogger().info("❌ EXP của " + player.getName() + " đã bị xóa do logout khi chưa chuộc.");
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
        GameMode gameMode = player.getGameMode(); // Lưu trữ GameMode vào biến
        UUID playerId = player.getUniqueId(); // Lưu trữ UniqueId vào biến
        if (gameMode == GameMode.SPECTATOR && PlayerDeathManager.isPlayerDead(playerId)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "❌ Bạn không thể dịch chuyển khi đã chết!");
        }
    }

    public void dropItemsOnDeath(Player player) {
        int soul = SoulManager.currentSoul(player);
        int dropCount = getDropCountBasedOnSoul(soul);
        double playerMoney = PlayerDataManager.getPlayerMoney(player);
        int playerKiller = PlayerDataManager.getPlayerKiller(player);
        // Debug log
//        Bukkit.getLogger().info(player.getName() + " hiện có: " + playerMoney + " tiền.");

        // Lấy 10% số tiền của player (làm tròn 2 số thập phân)
        double moneyToDrop = Math.round(playerMoney * 0.1 * 100.0) / 100.0;
//        Bukkit.getLogger().info("Tiền dự kiến drop: " + moneyToDrop);

        List<ItemStack> droppableItems = new ArrayList<>();
        PlayerInventory inventory = player.getInventory();

        // Lấy danh sách item từ slot 18 trở đi
        for (int i = 18; i <= 35; i++) { // Chỉ lấy slot 18 -> 35
            ItemStack item = inventory.getItem(i);
            if (item != null && !item.getType().isAir()) {
                droppableItems.add(item);
            }
        }

        Location deathLocation = player.getLocation();

        // Drop item nếu có
        if (!droppableItems.isEmpty()) {
            Collections.shuffle(droppableItems);
            List<ItemStack> itemsToDrop = droppableItems.subList(0, Math.min(dropCount, droppableItems.size()));

            for (ItemStack item : itemsToDrop) {
                player.getWorld().dropItemNaturally(deathLocation, item);
                inventory.remove(item);
            }
        }

        if (playerKiller >= 5) {
            Random random = new Random();
            if (random.nextDouble() <= 1.0) { // 10% tỉ lệ drop
                Map<Integer, ItemStack> droppableItemsMap = new HashMap<>();

                // Kiểm tra 4 slot đầu tiên bên trái (0 - 3)
                for (int i = 9; i <= 12; i++) {
                    ItemStack item = inventory.getItem(i);
                    if (item != null && !item.getType().isAir()) {
                        droppableItemsMap.put(i, item);
                    }
                }

                // Kiểm tra 3 slot đầu hotbar (36 - 38)
                for (int i = 0; i < 3; i++) {
                    ItemStack item = inventory.getItem(i);
                    if (item != null && !item.getType().isAir()) {
                        droppableItemsMap.put(i, item);
                    }
                }

                // Kiểm tra giáp đang mặc
                ItemStack[] armorContents = inventory.getArmorContents();
                List<Integer> armorSlots = Arrays.asList(36, 37, 38, 39);
                for (int i = 0; i < armorContents.length; i++) {
                    if (armorContents[i] != null && !armorContents[i].getType().isAir()) {
                        droppableItemsMap.put(armorSlots.get(i), armorContents[i]);
                    }
                }

                if (!droppableItemsMap.isEmpty()) {
                    List<Map.Entry<Integer, ItemStack>> droppableList = new ArrayList<>(droppableItemsMap.entrySet());
                    Collections.shuffle(droppableList); // Trộn cả slot + item luôn

                    int itemDropCount = random.nextInt(2) + 1; // Drop ngẫu nhiên 1-2 món
                    List<Map.Entry<Integer, ItemStack>> selectedItems = droppableList.subList(0, Math.min(itemDropCount, droppableList.size()));

                    for (Map.Entry<Integer, ItemStack> entry : selectedItems) {
                        player.getWorld().dropItemNaturally(deathLocation, entry.getValue());
                        inventory.setItem(entry.getKey(), null); // Xóa đúng slot đã drop
                    }

                    player.sendMessage("🔥 Bạn đã bị mất thêm " + selectedItems.size() + " món do KILLER quá cao!");
                }
            }
        }

        // Drop 10% tiền
        if (moneyToDrop > 0) {
            player.sendMessage("💸 Bạn đã đánh rơi " + moneyToDrop + " tiền (10%)!");
            ItemStack moneyItem = createMoneyItem(moneyToDrop);
            player.getWorld().dropItemNaturally(deathLocation, moneyItem);

            // Giảm tiền của player (đảm bảo không giảm quá số tiền hiện có)
            double newMoney = Math.max(0, playerMoney - moneyToDrop);
            PlayerDataManager.setPlayerMoney(player, newMoney);
        }
    }

    private ItemStack createMoneyItem(double amount) {
        ItemStack money = new ItemStack(Material.GOLD_NUGGET);
        ItemMeta meta = money.getItemMeta();

        if (meta != null) {
            meta.setDisplayName("§6§l💰 Tiền: " + amount);
            List<String> lore = new ArrayList<>();
            lore.add("§eNhặt để nhận tiền!");
            meta.setLore(lore);

            // Gán số tiền vào PersistentDataContainer (PDC)
            PersistentDataContainer data = meta.getPersistentDataContainer();
            NamespacedKey key = new NamespacedKey(Main.getPlugin(), "money_value");
            data.set(key, PersistentDataType.DOUBLE, amount);

            // ✅ Thêm Model Data ID để nhận diện là "item tiền"
            meta.setCustomModelData(123456); // Đặt số ID tùy ý

            money.setItemMeta(meta);
        }
        return money;
    }

    @EventHandler
    public void onPickupMoney(PlayerPickupItemEvent event) {
        Item itemEntity = event.getItem(); // Item trong thế giới
        ItemStack itemStack = itemEntity.getItemStack();
        Player player = event.getPlayer();

        if (itemStack.getType() == Material.GOLD_NUGGET && itemStack.getItemMeta() != null) {
            ItemMeta meta = itemStack.getItemMeta();
            PersistentDataContainer data = meta.getPersistentDataContainer();
            NamespacedKey key = new NamespacedKey(Main.getPlugin(), "money_value");

            if (data.has(key, PersistentDataType.DOUBLE)) {
                double moneyAmount = data.get(key, PersistentDataType.DOUBLE);

                // Cộng tiền vào tài khoản của player
                double currentMoney = PlayerDataManager.getPlayerMoney(player);
                PlayerDataManager.setPlayerMoney(player, currentMoney + moneyAmount);

                // Xóa item sau khi nhặt
                itemEntity.remove();
                event.setCancelled(true);

                // Thông báo cho người chơi
                player.sendMessage("§aBạn đã nhặt được §6" + moneyAmount + "§a tiền!");
            }
        }
    }


    private int getDropCountBasedOnSoul(int soul) {
        if (soul < 20) return 7 + new Random().nextInt(2); // 7-8 món
        if (soul < 40) return 5 + new Random().nextInt(2); // 5-6 món
        if (soul < 70) return 3 + new Random().nextInt(2); // 3-4 món
        if (soul < 90) return 1 + new Random().nextInt(2); // 1-2 món
        return 0;
    }

    @EventHandler
    public void onClickDeathRecovery(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("Chuộc lại EXP")) return;

        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();
        UUID uuid = player.getUniqueId();

        int lostExp = deathExpMap.getOrDefault(uuid, 0);
        if (lostExp <= 0) {
            player.sendMessage(ChatColor.RED + "Không có EXP để chuộc lại!");
            player.closeInventory();
            return;
        }

        if (event.getSlot() == 3) {
            double cost = lostExp * 5.0;
            double currentMoney = PlayerDataManager.getPlayerMoney(player);

            if (currentMoney < cost) {
                player.sendMessage(ChatColor.RED + "Bạn không đủ tiền (" + cost + ") để chuộc lại EXP.");
            } else {
                PlayerDataManager.setPlayerMoney(player, currentMoney - cost);
                PlayerDataManager.getCharacterData(player).addEXP(lostExp / 2);
                player.sendMessage("§aChuộc thành công 50% EXP: +" + (lostExp / 2));
                deathExpMap.remove(uuid);
            }

        } else if (event.getSlot() == 5) {
            int points = PlayerDataManager.getPlayerPoints(player);
            int required = lostExp / 10;
            if (points < required) {
                player.sendMessage(ChatColor.RED + "Bạn cần " + required + " điểm để chuộc 100% EXP.");
            } else {
                PlayerDataManager.setPlayerPoints(player, points - required);
                PlayerDataManager.getCharacterData(player).addEXP(lostExp);
                player.sendMessage("§aChuộc thành công toàn bộ EXP: +" + lostExp);
                deathExpMap.remove(uuid);
            }
        }

        player.closeInventory();
    }


}