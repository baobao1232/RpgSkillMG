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
        active=this;
    }

    private record PendingDeath(Location location, Player killer, String cause) {}
    private final Map<UUID,PendingDeath> pendingDeaths = new HashMap<>();
    private static PlayerDeathListener active;
    public static boolean managed(Player p) {
        return p != null && !p.hasMetadata("NPC")
                && !net.citizensnpcs.api.CitizensAPI.getNPCRegistry().isNPC(p)
                && PlayerDataManager.getCharacterData(p) != null;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerTakeDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !managed(player)) return;
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            event.setCancelled(true); return;
        }
        if (player.getGameMode()==GameMode.CREATIVE || player.getGameMode()==GameMode.SPECTATOR) return;
        // Normal melee is replaced by the RPG damage engine, never process its vanilla damage.
        if(event instanceof EntityDamageByEntityEvent hit && hit.getDamager() instanceof Player
                && event.getCause()==EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        if (player.getHealth() - event.getFinalDamage() > 0) return;
        event.setCancelled(true);
        Player killer=event instanceof EntityDamageByEntityEvent hit?getDamager(hit.getDamager()):null;
        beginDeath(player, killer, player.getLocation(), event.getCause().name());
    }

    // Used by damage paths that write health directly instead of firing a real damage event.
    public static boolean preventLethal(Player player, Player killer, double newHealth) {
        if(active==null || !managed(player))return false;
        if(PlayerDeathManager.isPlayerDead(player.getUniqueId()))return true;
        if(newHealth>0)return false;
        active.beginDeath(player,killer,player.getLocation(),"CUSTOM");
        return true;
    }

    private void beginDeath(Player player, Player killer, Location location, String cause) {
        if (!managed(player) || PlayerDeathManager.isPlayerDead(player.getUniqueId())) return;
        if (player.isDead()) return;
        if (killer!=null && (killer.equals(player)||!managed(killer))) killer=null;
        PlayerDeathManager.addDeadPlayer(player.getUniqueId());
        player.setHealth(Math.min(1.0,player.getMaxHealth()));
        CastManager.clearCastEvent(player.getName());
        CastManager.clearRequiredCast(player.getName());
        king.rpgtest.CombatSystem.CombatTag.clear(player);
        king.rpgtest.SkillSystem.Buff.StatusLifecycle.clear(player);
        player.playSound(player.getLocation(),Sound.ENTITY_PLAYER_DEATH,1f,1f);
        handlePlayerDeath(player,killer,location);
        dropItemsOnDeath(player,location);
        if(killer!=null){
            PlayerData account=PlayerDataManager.getPlayerDataCache().get(killer.getUniqueId());
            if(account!=null)account.setKILLER(account.getKILLER()+1);
        }
        Bukkit.broadcastMessage(ChatColor.RED+player.getName()+" đã chết bởi "+(killer==null?cause.toLowerCase(Locale.ROOT):killer.getName())+"!");
        lastDamagerMap.remove(player.getUniqueId());
        king.rpgtest.PlayerData.LastDamagerTracker.clear(player);
    }

    // Fallback for /kill and other plugins bypassing damage events. Preserve inventory
    // until the RPG death rules can run after the vanilla respawn, exactly once.
    @EventHandler(priority=EventPriority.HIGHEST)
    public void onVanillaDeath(org.bukkit.event.entity.PlayerDeathEvent event){
        Player p=event.getEntity();
        if(!managed(p))return;
        event.setKeepInventory(true);
        event.getDrops().clear();
        event.setKeepLevel(true);
        event.setDroppedExp(0);
        if(!PlayerDeathManager.isPlayerDead(p.getUniqueId())){
            pendingDeaths.putIfAbsent(p.getUniqueId(),new PendingDeath(p.getLocation().clone(),p.getKiller(),"CUSTOM"));
        }
        Bukkit.getScheduler().runTask(Main.getPlugin(),()->{if(p.isOnline()&&p.isDead())p.spigot().respawn();});
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onVanillaRespawn(PlayerRespawnEvent event){
        Player p=event.getPlayer();
        PendingDeath pending=pendingDeaths.get(p.getUniqueId());
        if(pending==null)return;
        Location at=pending.location();
        if(at.getWorld()!=null && at.getY()>=at.getWorld().getMinHeight())event.setRespawnLocation(at);
        Bukkit.getScheduler().runTask(Main.getPlugin(),()->{
            if(!p.isOnline()||p.isDead())return;
            if(pendingDeaths.remove(p.getUniqueId(),pending))beginDeath(p,pending.killer(),pending.location(),pending.cause());
        });
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onJoinPending(PlayerJoinEvent event){
        Player p=event.getPlayer();
        PendingDeath pending=pendingDeaths.get(p.getUniqueId());
        if(pending==null)return;
        Bukkit.getScheduler().runTask(Main.getPlugin(),()->{
            if(!p.isOnline())return;
            if(p.isDead()){p.spigot().respawn();return;}
            if(pendingDeaths.remove(p.getUniqueId(),pending))beginDeath(p,pending.killer(),pending.location(),pending.cause());
        });
    }

    private Player getDamager(Entity entity){
        if(entity instanceof Player p)return p;
        if(entity instanceof Projectile projectile && projectile.getShooter() instanceof Player p)return p;
        if(entity==null)return null;
        String owner=entity.getPersistentDataContainer().get(new NamespacedKey(Main.getPlugin(),"shooter_uuid"),PersistentDataType.STRING);
        if(owner!=null)try{return Bukkit.getPlayer(UUID.fromString(owner));}catch(IllegalArgumentException ignored){}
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
        if (PlayerDeathManager.isPlayerDead(player.getUniqueId()) && !event.getMessage().equalsIgnoreCase("/respawn")) {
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

    private void handlePlayerDeath(Player player, Player killer, Location deathLocation) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if(deathLocation.getWorld()==null || deathLocation.getY()<deathLocation.getWorld().getMinHeight())
            deathLocation=PlayerDataManager.resolveSpawn(player);
        ArmorStand old=armorStandMap.remove(player.getUniqueId());
        if(old!=null)old.remove();

        // **Tạo ArmorStand đại diện cho người chết**
        ArmorStand armorStand = (ArmorStand) deathLocation.getWorld().spawnEntity(deathLocation, EntityType.ARMOR_STAND);
        armorStand.setCustomName(player.getName());
        armorStand.setCustomNameVisible(true);
        armorStand.setVisible(false);
        armorStand.setGravity(false);
        armorStand.setInvulnerable(true);
        armorStand.setPersistent(false);
        armorStand.setMarker(true);

        setArmorStandPlayerHead(armorStand, player);

        PersistentDataContainer container = armorStand.getPersistentDataContainer();
        container.set(new NamespacedKey(Main.getPlugin(), "player_uuid"), PersistentDataType.STRING, player.getUniqueId().toString());
        container.set(new NamespacedKey(Main.getPlugin(), "player_deadth_name"), PersistentDataType.STRING, player.getName());

        ItemStack item = new ItemStack(Material.PAPER);
        int currentDeathID = playerData.getCurrentDeathId();
        if(currentDeathID<=0)currentDeathID=1000000;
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
                if (!player.isOnline() || !PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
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
        if(!PlayerDeathManager.isPlayerDead(player.getUniqueId()))return;
        int currentSoul = SoulManager.currentSoul(player);
        int newSoul = SoulManager.deductRandomSoulPoints(currentSoul);
        PlayerDeathManager.removeDeadPlayer(player.getUniqueId());
        Location safeLocation=PlayerDataManager.resolveSpawn(player);
        var cfg=Main.getPlugin().getConfig();
        String mainWorld=cfg.getString("death.respawn.world",cfg.getString("Main-World","world"));
        World world=Bukkit.getWorld(mainWorld);
        if(world!=null)safeLocation=new Location(world,cfg.getDouble("death.respawn.x",932),
                cfg.getDouble("death.respawn.y",67),cfg.getDouble("death.respawn.z",-1216));
        player.setFallDistance(0);
        player.setGameMode(GameMode.SURVIVAL);
        player.teleport(safeLocation);
        player.setHealth(player.getMaxHealth() / 2.0);
        SoulManager.setSoul(player, newSoul);
        player.sendMessage(ChatColor.GREEN + "Bạn đã được đưa về thành dưỡng thương!");
        ArmorStand stand = armorStandMap.remove(player.getUniqueId());
        if (stand != null) stand.remove();
        canRespawnMap.remove(player.getUniqueId());
        CharacterData character=PlayerDataManager.getCharacterData(player);
        if(character!=null)character.setCURRENTHP((int)player.getHealth());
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

    @EventHandler(priority=EventPriority.LOWEST)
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
            if (event.getRawSlot()>=0 && event.getRawSlot()<event.getView().getTopInventory().getSize() && clickedItem != null && clickedItem.hasItemMeta() && clickedItem.getItemMeta().hasCustomModelData()) {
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

    public void dropItemsOnDeath(Player player) { dropItemsOnDeath(player,player.getLocation()); }
    private void dropItemsOnDeath(Player player,Location deathLocation) {
        if(deathLocation.getWorld()==null||deathLocation.getY()<deathLocation.getWorld().getMinHeight())deathLocation=PlayerDataManager.resolveSpawn(player);
        int soul = SoulManager.currentSoul(player);
        int dropCount = getDropCountBasedOnSoul(soul);
        double playerMoney = PlayerDataManager.getPlayerMoney(player);
        int playerKiller = PlayerDataManager.getPlayerKiller(player);
        // Debug log
//        Bukkit.getLogger().info(player.getName() + " hiện có: " + playerMoney + " tiền.");

        // Lấy 10% số tiền của player (làm tròn 2 số thập phân)
        double moneyToDrop = Math.round(playerMoney * 0.1 * 100.0) / 100.0;
//        Bukkit.getLogger().info("Tiền dự kiến drop: " + moneyToDrop);

        List<Integer> droppableItems = new ArrayList<>();
        PlayerInventory inventory = player.getInventory();

        // Lấy danh sách item từ slot 18 trở đi
        for (int i = 18; i <= 35; i++) { // Chỉ lấy slot 18 -> 35
            ItemStack item = inventory.getItem(i);
            if (item != null && !item.getType().isAir()) {
                droppableItems.add(i);
            }
        }

        // Drop item nếu có
        if (!droppableItems.isEmpty()) {
            Collections.shuffle(droppableItems);
            List<Integer> itemsToDrop = droppableItems.subList(0, Math.min(dropCount, droppableItems.size()));

            for (int slot : itemsToDrop) {
                ItemStack item=inventory.getItem(slot);
                if(item==null||item.getType().isAir())continue;
                deathLocation.getWorld().dropItemNaturally(deathLocation,item.clone());
                inventory.setItem(slot,null);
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
                        deathLocation.getWorld().dropItemNaturally(deathLocation, entry.getValue().clone());
                        inventory.setItem(entry.getKey(), null); // Xóa đúng slot đã drop
                    }

                    player.sendMessage("🔥 Bạn đã bị mất thêm " + selectedItems.size() + " món do KILLER quá cao!");
                }
            }
        }

        // Drop 10% tiền
        if (moneyToDrop > 0 && PlayerDataManager.takePlayerMoney(player,moneyToDrop)) {
            player.sendMessage("💸 Bạn đã đánh rơi " + moneyToDrop + " tiền (10%)!");
            ItemStack moneyItem = createMoneyItem(moneyToDrop);
            deathLocation.getWorld().dropItemNaturally(deathLocation, moneyItem);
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

    @EventHandler(ignoreCancelled=true)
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
                if(!Double.isFinite(moneyAmount)||moneyAmount<=0||!PlayerDataManager.setPlayerMoney(player,currentMoney+moneyAmount*itemStack.getAmount())) {
                    event.setCancelled(true);return;
                }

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

        if(event.getRawSlot()<0 || event.getRawSlot()>=event.getView().getTopInventory().getSize() || PlayerDataManager.getCharacterData(player)==null)return;
        if (event.getSlot() == 3) {
            double cost = lostExp * 5.0;
            double currentMoney = PlayerDataManager.getPlayerMoney(player);

            if (currentMoney < cost) {
                player.sendMessage(ChatColor.RED + "Bạn không đủ tiền (" + cost + ") để chuộc lại EXP.");
            } else {
                if(!PlayerDataManager.takePlayerMoney(player,cost))return;
                PlayerDataManager.getCharacterData(player).addEXP(lostExp / 2);
                player.sendMessage("§aChuộc thành công 50% EXP: +" + (lostExp / 2));
                deathExpMap.remove(uuid);
            }

        } else if (event.getSlot() == 5) {
            int points = PlayerDataManager.getPlayerPoints(player);
            int required = lostExp / 10;
            if (Main.getPlayerPoints()==null || points < required) {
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


    @EventHandler
    public void protectGrave(PlayerArmorStandManipulateEvent event){
        if(armorStandMap.containsValue(event.getRightClicked()))event.setCancelled(true);
    }
    @EventHandler
    public void protectGraveDamage(EntityDamageEvent event){
        if(armorStandMap.containsValue(event.getEntity()))event.setCancelled(true);
    }
    @EventHandler
    public void protectDeathGui(org.bukkit.event.inventory.InventoryDragEvent event){
        String title=event.getView().getTitle();
        if(title.equals("Kho bia mộ")||title.equals("Chuộc lại EXP"))event.setCancelled(true);
    }
    public void shutdown(){
        for(Player p:Bukkit.getOnlinePlayers())if(PlayerDeathManager.isPlayerDead(p.getUniqueId()))respawnPlayer(p,null);
        for(ArmorStand stand:armorStandMap.values())stand.remove();
        armorStandMap.clear();canRespawnMap.clear();pendingDeaths.clear();deathExpMap.clear();active=null;
    }
}
