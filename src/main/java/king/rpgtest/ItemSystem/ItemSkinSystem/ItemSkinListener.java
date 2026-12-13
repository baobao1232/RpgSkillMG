package king.rpgtest.ItemSystem.ItemSkinSystem;

import king.rpgtest.ItemSystem.ItemManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ItemSkinListener implements Listener {
    private final JavaPlugin plugin;
    private final ItemSkinGui skinGui;
    private final Map<UUID, ItemStack> playerWeaponCache;
    private final ItemSkinManager itemSkinManager;
    private final SkinLibrary skinLibrary;
    private static final NamespacedKey SKIN_ID_KEY = new NamespacedKey("rpgtest", "skin_id");

    public ItemSkinListener(JavaPlugin plugin, ItemSkinGui skinGui, Map<UUID, ItemStack> playerWeaponCache, ItemSkinManager itemSkinManager, SkinLibrary skinLibrary) {
        this.plugin = plugin;
        this.skinGui = skinGui;
        this.playerWeaponCache = playerWeaponCache;
        this.itemSkinManager = itemSkinManager;
        this.skinLibrary = skinLibrary;
    }

    @EventHandler
    public void onItemSkinGuiClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        String title = event.getView().getTitle();
        Inventory clickedInv = event.getClickedInventory();

        /*
         * ==============================
         * 1️⃣ ĐANG Ở GUI CHỌN SKIN
         * ==============================
         */
        if (title.equals(ItemSkinGui.WEAPON_SKIN_GUI_TITLE)) {
            event.setCancelled(true);

            Inventory gui = event.getInventory(); // GUI skin
            int rawSlot = event.getRawSlot();

            // Không cho đụng slot vũ khí gốc
            if (rawSlot == 4 || clickedInv!=gui || rawSlot<0 || rawSlot>=gui.getSize()) return;

            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.AIR || !clicked.hasItemMeta()) return;

            // Vũ khí gốc ở slot 4
            ItemStack original = gui.getItem(4);
            if (original == null || !original.hasItemMeta()) {
                player.sendMessage(ChatColor.RED + "Không có vũ khí ở slot 4 để áp dụng skin!");
                return;
            }

            String selectedSkin = clicked.getItemMeta().getPersistentDataContainer().get(SKIN_ID_KEY, PersistentDataType.STRING);
            if (selectedSkin == null || !itemSkinManager.hasSkin(player.getUniqueId(), selectedSkin) || skinLibrary.get(selectedSkin) == null) return;
            // Skin data
            Material newMaterial = clicked.getType();
            int newModelId = clicked.getItemMeta().hasCustomModelData()
                    ? clicked.getItemMeta().getCustomModelData()
                    : -1;

            // Clone vũ khí + đổi skin
            ItemStack skinnedWeapon = new ItemStack(newMaterial);
            if(original.getAmount()!=1||!skinnedWeapon.setItemMeta(original.getItemMeta()))return;

            ItemMeta changedMeta = skinnedWeapon.getItemMeta();
            changedMeta.setCustomModelData(newModelId == -1 ? null : newModelId);
            if (!skinnedWeapon.setItemMeta(changedMeta)) return;

            gui.setItem(4, skinnedWeapon);

            String skinName = clicked.getItemMeta().hasDisplayName()
                    ? clicked.getItemMeta().getDisplayName()
                    : "Unknown Skin";

            player.sendMessage(ChatColor.GREEN + "Đã áp dụng skin: " + ChatColor.YELLOW + skinName);
            return;
        }

        /*
         * ==============================
         * 2️⃣ NGOÀI GUI SKIN → MỞ GUI
         * ==============================
         */

        // Phải click inventory người chơi
        if (event.isCancelled() || clickedInv == null || clickedInv != player.getInventory() || event.getView().getTopInventory().getType() != org.bukkit.event.inventory.InventoryType.CRAFTING) return;

        // Không cho shift click
        if (event.getClick().isShiftClick()) return;

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        if (event.getClick() == ClickType.RIGHT && ItemManager.isWeaponItem(clickedItem)) {
            event.setCancelled(true);
            int sourceSlot = event.getSlot();
            ItemStack expected = clickedItem.clone();
            var view = event.getView();
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.isOnline() && player.getOpenInventory().getTopInventory() == view.getTopInventory())
                    skinGui.openWeaponSkinGui(player, expected, sourceSlot);
            });
        }
    }

    @EventHandler public void skinDrag(org.bukkit.event.inventory.InventoryDragEvent e){if(e.getView().getTitle().equals(ItemSkinGui.WEAPON_SKIN_GUI_TITLE)||e.getView().getTitle().equals(ItemSkinGui.OWNED_SKIN_GUI_TITLE))e.setCancelled(true);}
    @EventHandler
    public void onItemSkinGuiClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        UUID uuid = player.getUniqueId();
        if (!event.getView().getTitle().equals(ItemSkinGui.WEAPON_SKIN_GUI_TITLE)) return;

        // Lấy GUI đã mở ra
        Inventory inventory = event.getInventory();

        // Lấy item từ slot 4 (vũ khí gốc)
        ItemStack weapon = inventory.getItem(4);
        if (weapon != null && weapon.getType().isItem()) {
            inventory.setItem(4, null);
            king.rpgtest.ItemSystem.NativeEquipmentListener.returnItem(player, weapon);
        }

        // Xóa tất cả item còn lại trong GUI để tránh giữ lại
        inventory.clear();

        // Xóa cache của người chơi
        playerWeaponCache.remove(uuid);
    }

    @EventHandler
    public void onClickLaySkin(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(ItemSkinGui.OWNED_SKIN_GUI_TITLE)) return;
        event.setCancelled(true);

        if (event.getClick() != ClickType.RIGHT || event.getClickedInventory() != event.getView().getTopInventory()) return;

        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR || !clickedItem.hasItemMeta()) return;

        ItemSkinMetaData skinMeta = getSkinMetaFromItem(clickedItem);
        if (skinMeta == null) {
            player.sendMessage("§cLỗi: Không tìm thấy thông tin skin!");
            return;
        }

        String skinId = skinMeta.id;
        if (!itemSkinManager.hasSkin(player.getUniqueId(), skinId)) {
            player.sendMessage("§cBạn không sở hữu skin này!");
            return;
        }

        // Xóa skin khỏi danh sách của người chơi
        if (!itemSkinManager.removeSkin(player.getUniqueId(), skinId)) return;

        // Cấp item giấy
        ItemStack paperItem = createSkinItem(skinMeta, player);
        player.getInventory().addItem(paperItem).forEach((index, item) -> {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        });

        player.sendMessage("§aBạn đã nhận được skin: " + paperItem.getItemMeta().getDisplayName());
        plugin.getLogger().info("Player " + player.getName() + " received skin item: " + skinId);

        // Làm mới GUI
        player.closeInventory(); // Đóng GUI hiện tại
        Bukkit.getScheduler().runTask(plugin, () -> skinGui.openOwnedSkinGui(player)); // Mở lại GUI
    }

    private ItemSkinMetaData getSkinMetaFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            plugin.getLogger().warning("Clicked item is null or has no ItemMeta");
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        String skinId = meta.getPersistentDataContainer().get(SKIN_ID_KEY, PersistentDataType.STRING);
        if (skinId == null) {
            plugin.getLogger().warning("No skinId found in PDC for item: " + item.getType());
            return null;
        }
        ItemSkinMetaData skinMeta = skinLibrary.get(skinId);
        if (skinMeta == null) {
            plugin.getLogger().warning("Skin ID " + skinId + " not found in SkinLibrary. Available skins: " + skinLibrary.getAllSkins().stream()
                    .map(s -> s.id).collect(Collectors.joining(", ")));
        }
        return skinMeta;
    }

    private ItemStack createSkinItem(ItemSkinMetaData skinMeta, Player player) {
        ItemStack item = new ItemStack(Material.PAPER, 1); // Đặt amount = 1
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Đặt tên
            meta.setDisplayName(org.bukkit.ChatColor.GOLD + (skinMeta.name != null ? skinMeta.name : "Unnamed Skin"));

            // Đặt lore với owner
            List<String> lore = new ArrayList<>();
            if (skinMeta.lore != null && !skinMeta.lore.isEmpty()) {
                lore.addAll(
                        skinMeta.lore.stream()
                                .map(line -> org.bukkit.ChatColor.translateAlternateColorCodes('&', line != null ? line : ""))
                                .collect(Collectors.toList())
                );
            }
            lore.add(org.bukkit.ChatColor.GRAY + "Owner: " + player.getName()); // Thêm owner vào lore
            meta.setLore(lore);

            // Lưu skinId và unique ID vào PDC
            meta.getPersistentDataContainer().set(SKIN_ID_KEY, PersistentDataType.STRING, skinMeta.id);
            meta.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, "unique_id"),
                    PersistentDataType.STRING,
                    UUID.randomUUID().toString() // Ngăn stack bằng ID duy nhất
            );

            item.setItemMeta(meta);
        }
        plugin.getLogger().info("Created skin item: " + skinMeta.id + ", amount: " + item.getAmount() + ", owner: " + player.getName());
        return item;
    }

    @EventHandler
    public void onSuDungItemSkin(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        // Chỉ xử lý khi tay chính click phải
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = player.getInventory().getItemInMainHand();

        if (!isSkinItem(item)) return;
        event.setCancelled(true);

        // Lấy skinId từ item
        ItemMeta meta = item.getItemMeta();
        String skinId = meta.getPersistentDataContainer().get(SKIN_ID_KEY, PersistentDataType.STRING);

        if (skinId == null) {
            player.sendMessage("§cSkin này không hợp lệ!");
            return;
        }

        UUID uuid = player.getUniqueId();

        // Kiểm tra nếu player đã sở hữu skin
        if (itemSkinManager.hasSkin(uuid, skinId)) {
            player.sendMessage("§eBạn đã sở hữu skin này rồi!");
            return;
        }

        // Thêm skin
        boolean success = itemSkinManager.addSkin(uuid, skinId);
        if (success) {
            // Xoá item khỏi tay
            if (item.getAmount() > 1) { item.setAmount(item.getAmount() - 1); player.getInventory().setItemInMainHand(item); }
            else player.getInventory().setItemInMainHand(null);

            player.sendMessage("§aBạn đã thêm thành công skin: §e" +
                    (meta.hasDisplayName() ? meta.getDisplayName() : skinId));
            plugin.getLogger().info("Player " + player.getName() + " unlocked skin: " + skinId);
        } else {
            player.sendMessage("§cCó lỗi xảy ra khi thêm skin!");
        }
    }


    public boolean isSkinItem(ItemStack item) {
        if (item == null || item.getType() != Material.PAPER || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(SKIN_ID_KEY, PersistentDataType.STRING);
    }
}
