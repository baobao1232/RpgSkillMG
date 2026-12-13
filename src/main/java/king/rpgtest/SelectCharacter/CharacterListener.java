package king.rpgtest.SelectCharacter;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.*;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.effect.EffectManager;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

import static king.rpgtest.Class.ThuatSi.ThuatSiListener.thuatsi_Color;

public class CharacterListener implements Listener {

    @EventHandler
    public void onClickGuiCharacter(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        UUID playerUUID = player.getUniqueId();

        if (!event.getView().getTitle().equals(CharacterManager.SELECT_GUI_TITLE)) return;
        event.setCancelled(true);
        if (king.rpgtest.CombatSystem.CombatTag.deny(player,"character-switch")) return;

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
        if (playerData == null) {
            player.sendMessage(ChatColor.RED + "Lỗi: Không tìm thấy dữ liệu nhân vật.");
            return;
        }

        if (event.getRawSlot() < 0 || event.getRawSlot() >= event.getView().getTopInventory().getSize()) return;
        int slot = event.getRawSlot();
        ItemStack clicked = event.getCurrentItem();

        // ===== CLICK SLOT LOCKED (PAPER) → MỞ SLOT =====
        if (clicked != null && clicked.getType() == Material.PAPER) {
            ItemMeta meta = clicked.getItemMeta();
            if (meta != null && meta.hasCustomModelData() && meta.getCustomModelData() == 123) {

                int slotIndex = slot + 1; // ✅ OK
                unlockSlot(player, playerData, slotIndex);
                return;
            }
        }

        boolean isShiftClick = event.isShiftClick();
        boolean isRightClick = event.isRightClick();
        boolean isLeftClick = event.isLeftClick();

        // ✅ Tạo nhân vật
        if (clicked != null && clicked.getType() == Material.NETHER_STAR) {
            createNewCharacter(player, playerData, slot + 1);
            return;
        }

        // ✅ Chọn / xóa nhân vật
        if (playerData.getCharacters().containsKey(slot + 1)) {
            int selectedCharacterId = slot + 1;

            if (selectedCharacterId == playerData.getLastCharacterSelect()) {
                player.sendMessage(ChatColor.YELLOW + "❌ Bạn đã chọn nhân vật này rồi!");
                return;
            }

            if (isShiftClick && isRightClick) {
                if (requiresSelection(player)) return;
                if (selectedCharacterId == playerData.getLastCharacterSelect()) {
                    player.sendMessage(ChatColor.RED + "❌ Bạn không thể xóa nhân vật đang sử dụng!");
                    return;
                }
                openDeleteConfirmationGUI(player, selectedCharacterId);
            } else if (isLeftClick) {
                selectCharacter(player, selectedCharacterId);
            }
        }
    }


    private void createNewCharacter(Player player, PlayerData playerData, int newId) {

        int currentCharacters = playerData.getCharacters().size();
        int unlockedSlots = playerData.getUnlockedSlots();
        int maxSlots = player.getOpenInventory().getTopInventory().getSize();

        // ❌ Chưa mở slot
        if (currentCharacters >= unlockedSlots) {
            player.sendMessage(ChatColor.RED + "❌ Slot này chưa được mở!");
            return;
        }

        if (currentCharacters >= maxSlots) {
            player.sendMessage(ChatColor.RED + "❌ Bạn đã đạt số lượng nhân vật tối đa.");
            return;
        }

        if (newId < 1 || newId > unlockedSlots || newId > maxSlots || playerData.getCharacters().containsKey(newId)) return;

        // ===== TẠO NHÂN VẬT (KHÔNG TRỪ POINT) =====
        Stats defaultStats = new Stats(
                1, 1, 1, 1, 1, 1, 1, 1, 1,
                0, 0, 0, 0, 0, 0, 0, 0
        );

        Location spawnLocation = PlayerDataManager.resolveSpawn(player);
        String defaultInvBase64 = playerData.getCharacters().isEmpty() ? InventoryUtils.toBase64(player.getInventory()) : InventoryUtils.emptyBase64(player.getInventory());
        if (defaultInvBase64 == null) { player.sendMessage("§cKhông thể tạo dữ liệu túi đồ."); return; }

        CharacterData newCharacter = new CharacterData(
                player.getName(),
                "NEWBIE",
                new ArrayList<>(),
                1, 0, 100,
                defaultStats,
                new HashMap<>(),
                10, 5, 10, 5,
                new HashMap<>(),
                new HashMap<>(),
                0, 100,
                spawnLocation,
                defaultInvBase64
        );

        playerData.getCharacters().put(newId, newCharacter);
        PlayerDataManager.saveAccountOnly(playerData);
        player.sendMessage(ChatColor.GREEN + "✅ Nhân vật mới đã được tạo!");
        CharacterManager.openCharacterGUI(player);
    }

    private void unlockSlot(Player player, PlayerData playerData, int slotIndex) {

        int unlockedSlots = playerData.getUnlockedSlots();

        if (slotIndex != unlockedSlots + 1) {
            player.sendMessage(ChatColor.RED + "❌ Bạn phải mở slot theo thứ tự!");
            return;
        }

        // ❌ Đã mở rồi
        if (slotIndex <= unlockedSlots) {
            player.sendMessage(ChatColor.YELLOW + "Slot này đã được mở.");
            return;
        }

        int cost = CharacterManager.getSlotPointCost(slotIndex);
        int playerPoints = PlayerDataManager.getPlayerPoints(player);

        if (playerPoints < cost) {
            player.sendMessage(ChatColor.RED + "❌ Bạn cần " + cost + " Point để mở slot này!");
            return;
        }

        PlayerDataManager.takePlayerPoints(player, cost);
        playerData.setUnlockedSlots(unlockedSlots + 1);

        player.sendMessage(ChatColor.GREEN + "🔓 Đã mở slot nhân vật thứ " + slotIndex + "!");
        CharacterManager.openCharacterGUI(player);
    }


    private void selectCharacter(Player player, int characterId) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) return;

        int currentCharacterId = playerData.getLastCharacterSelect();
        if (requiresSelection(player)) {
            playerData.setLastCharacterSelect(characterId);
            PlayerDataManager.loadPlayerData(player);
            if (!player.isOnline() || PlayerDataManager.getCharacterData(player) == null) return;
            PlayerDataManager.saveAccountOnly(playerData);
            PlayerDataListener.setNametag(player);
            player.closeInventory();
            player.sendMessage("§aĐã chọn nhân vật!");
            return;
        }

        // Lưu nhân vật hiện tại
        if (playerData.getCharacters().containsKey(currentCharacterId)) {
            CharacterData currentCharacter = playerData.getCharacters().get(currentCharacterId);
            if (currentCharacter != null) {
                currentCharacter.setLocation(player.getLocation());
                String encoded = InventoryUtils.toBase64(player.getInventory());
                if (encoded == null) return;
                currentCharacter.setInventoryBase64(encoded);
                currentCharacter.setCURRENTHP((int) player.getHealth());
                currentCharacter.setCURRENTMP(currentCharacter.getCURRENTMP());
            }
        }

        // Gửi title đếm ngược và khóa chuyển động
        player.closeInventory();
        player.setMetadata("locked", new FixedMetadataValue(Main.getPlugin(), true));
        player.setWalkSpeed(0f);
        player.setFlySpeed(0f);
        Location headLocation = player.getLocation().clone().add(0, 0.2, 0);
        EffectManager.VongTronBungRa(player, headLocation, 1, 0.2, 30, thuatsi_Color, 5);
        EffectManager.VongTronBungRa(player, player.getLocation(), 1, 0.2, 30, thuatsi_Color, 5);
        new BukkitRunnable() {
            int countdown = 5;

            @Override
            public void run() {
                if (!player.isOnline()) { this.cancel(); return; }
                if (king.rpgtest.CombatSystem.CombatTag.deny(player,"character-switch")) { this.cancel(); unlockPlayer(player,playerData); return; }
                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    this.cancel();
                    unlockPlayer(player, playerData);
                    return;
                }



                if (countdown <= 0) {
                    this.cancel();

                    unlockPlayer(player, playerData);

                    // Load nhân vật
                    king.rpgtest.SkillSystem.Buff.StatusLifecycle.clear(player);
                    playerData.setLastCharacterSelect(characterId);
                    PlayerDataManager.savePlayerData(playerData, currentCharacterId);
                    PlayerDataManager.loadPlayerData(player);
                    if (!player.isOnline() || PlayerDataManager.getCharacterData(player) == null) return;

                    CharacterData newChar = playerData.getCharacters().get(characterId);
                    if (newChar != null) {
                        player.setLevel(newChar.getLEVEL());
                        player.setExp((float) newChar.getEXP() / newChar.getEXP_REQUIRED_FOR_NEXT_LEVEL());
                        player.setHealth(Math.min(newChar.getCURRENTHP(), player.getMaxHealth()));
                        player.setFoodLevel(newChar.getCURRENTMP());
                    }

                    player.sendTitle(ChatColor.GREEN + "Đã chuyển!", "", 10, 40, 10);
                    player.removeMetadata("locked", Main.getPlugin());
                    return;
                }

                // Hiệu ứng chuyển cảnh và title
                player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 100, 0.5, 1, 0.5, 0.1);
                player.sendTitle(ChatColor.YELLOW + "Đang chuyển trong " + countdown + "s", "", 0, 20, 0);
                countdown--;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 20); // Mỗi 1 giây
    }

    public static void unlockPlayer(Player player, PlayerData data) {
        player.removeMetadata("locked", Main.getPlugin());

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int currentCharacterId = playerData.getLastCharacterSelect();

        CharacterData currentCharacter = playerData.getCharacters().get(currentCharacterId);

        int speed = currentCharacter.getSTATS().getSPD();
        PlayerDataManager.setPlayerSpeed(player, speed);
        player.setFlySpeed(0.1f);
    }


    private void openDeleteConfirmationGUI(Player player, int characterId) {
        Inventory confirmGUI = Bukkit.createInventory(null, 9, ChatColor.RED + "Xác nhận xóa?");

        ItemStack confirmItem = new ItemStack(Material.GREEN_WOOL);
        ItemMeta confirmMeta = confirmItem.getItemMeta();
        confirmMeta.setDisplayName(ChatColor.GREEN + "✔ Đồng ý");
        confirmItem.setItemMeta(confirmMeta);
        confirmGUI.setItem(3, confirmItem);

        ItemStack cancelItem = new ItemStack(Material.RED_WOOL);
        ItemMeta cancelMeta = cancelItem.getItemMeta();
        cancelMeta.setDisplayName(ChatColor.RED + "✖ Hủy");
        cancelItem.setItemMeta(cancelMeta);
        confirmGUI.setItem(5, cancelItem);

        player.openInventory(confirmGUI);
        player.setMetadata("delete_character", new FixedMetadataValue(Main.getPlugin(), characterId));
    }

    @EventHandler
    public void onConfirmDelete(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        if (!ChatColor.stripColor(event.getView().getTitle()).equals("Xác nhận xóa?")) return;
        event.setCancelled(true);

        int slot = event.getSlot();
        if (player.hasMetadata("delete_character")) {
            int characterId = player.getMetadata("delete_character").get(0).asInt();
            player.removeMetadata("delete_character", Main.getPlugin());

            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
            if (playerData == null || !playerData.getCharacters().containsKey(characterId)) {
                player.sendMessage(ChatColor.RED + "Lỗi: Không tìm thấy nhân vật.");
                return;
            }

            if (slot == 3) { // ✔ Đồng ý
                playerData.getCharacters().remove(characterId);
                player.sendMessage(ChatColor.GREEN + "Nhân vật đã bị xóa!");
                CharacterManager.openCharacterGUI(player);
            } else if (slot == 5) { // ✖ Hủy
                player.sendMessage(ChatColor.YELLOW + "Đã hủy xóa nhân vật.");
                CharacterManager.openCharacterGUI(player);
            }
        }
    }

    public static boolean requiresSelection(Player player) {
        PlayerData data = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        return data != null && PlayerDataManager.getCharacterData(player) == null;
    }

    @EventHandler
    public void onSelectionClose(org.bukkit.event.inventory.InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player) || !requiresSelection(player)) return;
        Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
            if (player.isOnline() && requiresSelection(player)
                    && !player.getOpenInventory().getTitle().equals(CharacterManager.SELECT_GUI_TITLE))
                CharacterManager.openCharacterGUI(player);
        });
    }
    @EventHandler
    public void onSelectionDrag(org.bukkit.event.inventory.InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player && requiresSelection(player)) event.setCancelled(true);
    }
    @EventHandler
    public void onSelectionInteract(org.bukkit.event.player.PlayerInteractEvent event) {
        if (requiresSelection(event.getPlayer())) event.setCancelled(true);
    }
    @EventHandler
    public void onSelectionDrop(org.bukkit.event.player.PlayerDropItemEvent event) {
        if (requiresSelection(event.getPlayer())) event.setCancelled(true);
    }
    @EventHandler
    public void onSelectionPickup(org.bukkit.event.entity.EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && requiresSelection(player)) event.setCancelled(true);
    }
    @EventHandler
    public void onSelectionDamage(org.bukkit.event.entity.EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && requiresSelection(player)) event.setCancelled(true);
        if (event instanceof org.bukkit.event.entity.EntityDamageByEntityEvent hit
                && hit.getDamager() instanceof Player player && requiresSelection(player)) event.setCancelled(true);
    }
    @EventHandler
    public void onSelectionCommand(org.bukkit.event.player.PlayerCommandPreprocessEvent event) {
        if (requiresSelection(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§cBạn phải chọn nhân vật trước.");
            CharacterManager.openCharacterGUI(event.getPlayer());
        }
    }
    @EventHandler
    public void onMoveKhiSelectCharacter(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        // Nếu đang locked thì chặn di chuyển
        if (player.hasMetadata("locked") || requiresSelection(player)) {
            Location from = event.getFrom();
            Location to = event.getTo();

            // Chỉ cancel nếu thực sự di chuyển vị trí (tránh lag khi nhìn)
            if (from.getX() != to.getX() || from.getZ() != to.getZ() || from.getY() != to.getY()) {
                event.setTo(from); // Khoá tại chỗ, không cho đi/jump
            }
        }
    }

}