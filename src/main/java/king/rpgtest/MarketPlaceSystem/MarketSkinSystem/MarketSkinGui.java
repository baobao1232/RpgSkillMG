package king.rpgtest.MarketPlaceSystem.MarketSkinSystem;

import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinMetaData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MarketSkinGui {

    public static final String MARKET_SKIN_GUI_TITLE = ChatColor.GOLD + "❖ Market Skins ❖";

    private final JavaPlugin plugin;
    private final MarketSkinManager marketSkinManager;
    private final king.rpgtest.MarketPlaceSystem.SkinMarket.MarketSkinLibrary marketSkinLibrary;

    public MarketSkinGui(JavaPlugin plugin, MarketSkinManager marketSkinManager, king.rpgtest.MarketPlaceSystem.SkinMarket.MarketSkinLibrary marketSkinLibrary) {
        this.plugin = plugin;
        this.marketSkinManager = marketSkinManager;
        this.marketSkinLibrary = marketSkinLibrary;
    }

    /**
     * Mở GUI danh sách skin market mà người chơi đang có
     */
    public void openMarketSkinGui(Player player) {
        UUID uuid = player.getUniqueId();
        Inventory inv = Bukkit.createInventory(null, 54, MARKET_SKIN_GUI_TITLE);

        List<String> skinIds = marketSkinManager.get(uuid).skins;

        if (skinIds == null || skinIds.isEmpty()) {
            inv.setItem(22, createInfoItem(
                    Material.BARRIER,
                    ChatColor.RED + "Bạn chưa có skin market nào!",
                    List.of(ChatColor.GRAY + "Mua skin từ shop hoặc event để hiển thị ở đây.")
            ));
        } else {
            int slot = 0;
            for (String skinId : skinIds) {
                ItemSkinMetaData skinMeta = marketSkinLibrary.get(skinId);
                if (skinMeta == null) continue; // skip skin không tồn tại

                ItemStack skinItem = new ItemStack(skinMeta.material != null ? skinMeta.material : Material.PAPER);
                ItemMeta meta = skinItem.getItemMeta();

                if (meta != null) {
                    meta.setDisplayName(ChatColor.GOLD + (skinMeta.name != null ? skinMeta.name : skinId));

                    List<String> lore = new ArrayList<>();
                    if (skinMeta.lore != null) {
                        for (String line : skinMeta.lore) {
                            lore.add(ChatColor.translateAlternateColorCodes('&', line));
                        }
                    }
                    lore.add("");
                    lore.add(ChatColor.YELLOW + "▶ Click trái để xem chi tiết");
                    lore.add(ChatColor.AQUA + "▶ Click phải để mở tuỳ chọn");
                    meta.setLore(lore);

                    meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                    if (skinMeta.model > 0) {
                        meta.setCustomModelData(skinMeta.model);
                    }

                    skinItem.setItemMeta(meta);
                }

                inv.setItem(slot, skinItem);
                slot++;
                if (slot >= 54) break; // tránh lỗi tràn inventory
            }
        }

        player.openInventory(inv);
    }

    /**
     * Tạo item hiển thị thông báo
     */
    private ItemStack createInfoItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
