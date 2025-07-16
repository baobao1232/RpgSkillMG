package king.rpgtest.ItemSystem.ItemSkinSystem;

import king.rpgtest.ItemSystem.ItemManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.UUID;

public class ItemSkinListener implements Listener {

    private final ItemSkinGui skinGui;
    private final Map<UUID, ItemStack> playerWeaponCache;
    private final ItemSkinManager itemSkinManager;

    public ItemSkinListener(ItemSkinGui skinGui, Map<UUID, ItemStack> playerWeaponCache, ItemSkinManager itemSkinManager) {
        this.skinGui = skinGui;
        this.playerWeaponCache = playerWeaponCache;
        this.itemSkinManager = itemSkinManager;
    }

    @EventHandler
    public void onItemSkinGuiClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Inventory inventory = event.getInventory();
        String title = event.getView().getTitle();

        // Nếu đang mở GUI skin
        if (title.equals(ItemSkinGui.GUI_TITLE)) {
            event.setCancelled(true);

            int slot = event.getRawSlot();
            if (slot == 4) return;

            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.AIR) return;

            // Lấy vũ khí gốc ở slot 4
            ItemStack original = inventory.getItem(4);
            if (original == null || !original.hasItemMeta()) return;

            // Lấy Material và model ID từ skin được click
            Material newMaterial = clicked.getType();
            int newModelId = clicked.getItemMeta().hasCustomModelData() ? clicked.getItemMeta().getCustomModelData() : -1;

            // Tạo item mới với material mới và giữ meta cũ
            ItemStack skinnedWeapon = new ItemStack(newMaterial);
            skinnedWeapon.setItemMeta(original.getItemMeta());

            // Đặt lại CustomModelData mới
            if (newModelId != -1) {
                ItemMeta meta = skinnedWeapon.getItemMeta();
                meta.setCustomModelData(newModelId);
                skinnedWeapon.setItemMeta(meta);
            }

            // Gán lại vào slot 4
            inventory.setItem(4, skinnedWeapon);

            player.sendMessage("§aĐã áp dụng skin: §e" + clicked.getItemMeta().getDisplayName());
            return;
        }

        // Ngoài GUI skin: xử lý Shift + Click
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        if (event.getClick() == ClickType.SHIFT_LEFT && ItemManager.isWeaponItem(clickedItem)) {
            event.setCancelled(true);
            skinGui.openWeaponSkinGui(player, clickedItem);
        }
    }

    @EventHandler
    public void onItemSkinGuiClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;

        UUID uuid = player.getUniqueId();
        if (!event.getView().getTitle().equals(ItemSkinGui.GUI_TITLE)) return;

        // Lấy GUI đã mở ra
        Inventory inventory = event.getInventory();

        // Lấy lại item từ slot 4 (vũ khí gốc)
        ItemStack weapon = inventory.getItem(4);
        if (weapon != null && weapon.getType().isItem()) {
            player.getInventory().addItem(weapon);
        } else if (playerWeaponCache.containsKey(uuid)) {
            // Phòng khi bị null → dùng cache để chắc chắn không mất item
            player.getInventory().addItem(playerWeaponCache.get(uuid));
        }

        // Xoá khỏi cache
        playerWeaponCache.remove(uuid);
    }

}
