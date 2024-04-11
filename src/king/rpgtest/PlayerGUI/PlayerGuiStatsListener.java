package king.rpgtest.PlayerGUI;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerGuiStatsListener implements Listener {
    private final Plugin plugin;
    private final Map<UUID, Map<String, Integer>> clickCountMap = new HashMap<>();

    public PlayerGuiStatsListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClickGuiStats(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        UUID playerUUID = player.getUniqueId();
        Inventory inventory = event.getClickedInventory();
        if (inventory != null && event.getView().getTitle().contains("Stats")) {
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null) {
                String itemName = ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName());
                String statsType = convertItemToStatsType(itemName);
                if (statsType != null) {

                    // Kiểm tra xem người chơi đã hết điểm cấp độ chưa
                    if (!checkTotalClicks(player)) {
                        // Nếu chưa hết điểm cấp độ, tiếp tục count click
                        int clickCount = clickCountMap.getOrDefault(playerUUID, new HashMap<>()).getOrDefault(statsType, 0);
                        Map<String, Integer> playerClickMap = clickCountMap.getOrDefault(playerUUID, new HashMap<>());
                        playerClickMap.put(statsType, clickCount + 1);
                        clickCountMap.put(playerUUID, playerClickMap);

                        // Cập nhật lore của item với số lần click mới
                        updateItemLore(clickedItem, itemName, clickCount + 1);
                        event.getWhoClicked().sendMessage("Bạn đã click vào " + itemName + " " + clickCount + " lần.");

                        // Kiểm tra tổng số lần click sau khi tăng giá trị
                        if (checkTotalClicks(player)) {
                            event.getWhoClicked().sendMessage(ChatColor.RED + "Bạn đã sử dụng hết điểm cấp độ!");
                        }
                    } else {
                        event.getWhoClicked().sendMessage(ChatColor.RED + "Bạn đã sử dụng hết điểm cấp độ!");
                    }
                }
            }
        }
    }

    @EventHandler
    public void onCloseGuiStats(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();
        if (inventory != null && event.getView().getTitle().contains("Stats")) {
            Player player = (Player) event.getPlayer();
            UUID playerUUID = player.getUniqueId();
            if (clickCountMap.containsKey(playerUUID)) {
                player.sendMessage(ChatColor.GREEN + "Các mục bạn đã click:");
                for (Map.Entry<String, Integer> entry : clickCountMap.get(playerUUID).entrySet()) {
                    String itemName = entry.getKey();
                    int clickCount = entry.getValue();
                    player.sendMessage(ChatColor.YELLOW + "- " + itemName + ": " + clickCount + " lần");
                }
                clickCountMap.remove(playerUUID);
                player.sendMessage(ChatColor.RED + "Bạn đã đóng GUI stats mà không tăng điểm gì cả.");
            }
        }
    }



    @EventHandler
    public void onClickChapNhan(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        Inventory inventory = event.getClickedInventory();
        if (inventory != null && title.contains("Stats")) {
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null && clickedItem.hasItemMeta()) {
                ItemMeta itemMeta = clickedItem.getItemMeta();
                if (itemMeta != null && itemMeta.hasDisplayName()) {
                    String displayName = itemMeta.getDisplayName();
                    if ("Chấp nhận".equals(displayName)) {
                        if (!clickCountMap.isEmpty()) {
                            // Tính tổng số lần click từ clickCountMap
                            int totalClicks = 0;
                            for (Map<String, Integer> statsMap : clickCountMap.values()) {
                                totalClicks += statsMap.values().stream().mapToInt(Integer::intValue).sum();
                            }

                            for (Map.Entry<UUID, Map<String, Integer>> entry : clickCountMap.entrySet()) {
                                UUID playerUUID = entry.getKey();
                                Map<String, Integer> statsMap = entry.getValue();
                                for (Map.Entry<String, Integer> statsEntry : statsMap.entrySet()) {
                                    String statsType = statsEntry.getKey();
                                    int clickCount = statsEntry.getValue();
                                    PlayerDataManager.addStat(playerUUID.toString(), statsType, clickCount); // Cập nhật cache với số lần click
                                }
                            }
                            clickCountMap.clear(); // Xoá dữ liệu trong HashMap sau khi đã cập nhật vào cache
                            player.sendMessage(ChatColor.GREEN + "Các chỉ số bạn đã tăng:");

                            // Lấy PlayerData từ cache
                            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                            if (playerData != null) {
                                // Giảm totalPoints đi số lần click đã thực hiện
                                playerData.getStats().settotalPoints(playerData.getStats().gettotalPoints() - totalClicks);
                                player.sendMessage(ChatColor.GREEN + "Đã cập nhật điểm thành công!");
                                // Đóng inventory sau khi xử lý
                                player.closeInventory();
                            } else {
                                player.sendMessage(ChatColor.RED + "Không thể tìm thấy dữ liệu của bạn trong cache. Vui lòng thử lại sau.");
                            }
                        } else {
                            player.sendMessage(ChatColor.RED + "Bạn chưa thực hiện bất kỳ thao tác nào.");
                        }
                    }
                }
            }
        }
    }


    // Phương thức để cập nhật lore của một ItemStack với số lượng click mới
    private void updateItemLore(ItemStack item, String baseName, int clickCount) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.getLore();
            if (lore != null) {
                // Tìm và cập nhật dòng lore chứa thông tin về số lần click
                for (int i = 0; i < lore.size(); i++) {
                    String line = lore.get(i);
                    if (line.contains(baseName)) {
                        // Tách giá trị hiện tại và số lượng click từ dòng lore
                        String[] parts = line.split(": ");
                        String originalValue = parts[1].split(" ")[0]; // Lấy phần giá trị trước dấu cách
                        // Cập nhật dòng lore với giá trị gốc và số lượng click mới
                        lore.set(i, baseName + ": " + originalValue + " (+" + clickCount + ")");
                        break;
                    }
                }
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
        }
    }

    private String convertItemToStatsType(String itemName) {
        switch (itemName) {
            case "Sức Mạnh":
                return "STR";
            case "Phòng Thủ":
                return "DEF";
            case "Nhanh Nhẹn":
                return "DEX";
            case "Phép Thuật":
                return "AP";
            case "Máu":
                return "HP";
            case "Mana":
                return "Mana";
            case "Tốc Độ":
                return "SPD";
            default:
                return null;
        }
    }

    private boolean checkTotalClicks(Player player) {
        // Lấy PlayerData từ cache
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData != null) {
            int totalPoints = playerData.getStats().gettotalPoints();
            int totalClicks = 0;
            for (Map<String, Integer> statsMap : clickCountMap.values()) {
                totalClicks += statsMap.values().stream().mapToInt(Integer::intValue).sum();
            }
            return totalClicks >= totalPoints;
        }
        return false;
    }

}
