package king.rpgtest.MarketPlaceSystem.MarketSkinSystem;

import king.rpgtest.MarketPlaceSystem.ShopManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class MarketSkinListener implements Listener {

    private final ShopManager shopManager;

    public MarketSkinListener(ShopManager shopManager) {
        this.shopManager = shopManager;
    }

    @EventHandler
    public void onMarketSkinClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() == null) return;
        if (!event.getView().getTitle().equals(MarketSkinGui.MARKET_SKIN_GUI_TITLE)) return;

        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;

        // Lấy material + customModelData từ item trong GUI
        Material newMaterial = clickedItem.getType();
        ItemMeta newMeta = clickedItem.getItemMeta();
        int newModelId = (newMeta != null && newMeta.hasCustomModelData()) ? newMeta.getCustomModelData() : 0;

        // Load shop YAML của player
        UUID playerUUID = player.getUniqueId();
        var shopConfig = shopManager.loadShopConfig(playerUUID);
        if (shopConfig == null) {
            player.sendMessage(ChatColor.RED + "Bạn chưa có cửa hàng nào!");
            return;
        }

        String armorStandUUIDStr = shopConfig.getString("shops.UUIDArmorstand");
        if (armorStandUUIDStr == null || armorStandUUIDStr.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Không tìm thấy ArmorStand cửa hàng của bạn!");
            return;
        }

        UUID armorStandUUID = UUID.fromString(armorStandUUIDStr);
        Entity entity = Bukkit.getEntity(armorStandUUID);
        if (!(entity instanceof ArmorStand armorStand)) {
            player.sendMessage(ChatColor.RED + "ArmorStand cửa hàng của bạn không tồn tại!");
            return;
        }

        // Xác nhận chủ sở hữu chính là player
        if (!shopManager.isOwner(player, armorStand)) {
            player.sendMessage(ChatColor.RED + "Bạn không phải chủ cửa hàng này!");
            return;
        }

        // Đổi item trên đầu ArmorStand
        ItemStack helmet = new ItemStack(newMaterial);
        ItemMeta helmetMeta = helmet.getItemMeta();
        if (helmetMeta != null && newModelId > 0) helmetMeta.setCustomModelData(newModelId);
        helmet.setItemMeta(helmetMeta);
        armorStand.setHelmet(helmet);

        player.sendMessage(ChatColor.GREEN + "✅ Đã đổi skin cửa hàng của bạn!");
        player.closeInventory();
    }
}
