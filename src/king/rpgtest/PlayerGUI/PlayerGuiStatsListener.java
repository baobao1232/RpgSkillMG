package king.rpgtest.PlayerGUI;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;

import java.util.HashMap;
import java.util.Map;

public class PlayerGuiStatsListener implements Listener {
    private final Plugin plugin;
    private final Map<String, Integer> clickCountMap = new HashMap<>();

    public PlayerGuiStatsListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClickGuiStats(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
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
                        int clickCount = clickCountMap.getOrDefault(statsType, 0);
                        clickCountMap.put(statsType, clickCount + 1);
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
        System.out.println("Inventory closed"); // Kiểm tra xem sự kiện onCloseGuiStats được kích hoạt hay không

        Inventory inventory = event.getInventory();
        if (inventory != null && event.getView().getTitle().contains("Stats")) {
            System.out.println("Closed inventory contains Stats"); // Kiểm tra xem inventory đã đóng chứa tiêu đề "Stats" hay không

            Player player = (Player) event.getPlayer();

            // Kiểm tra xem người chơi có trong clickCountMap không
            if (clickCountMap.containsKey(player.getName())) {
                System.out.println("Player is in clickCountMap"); // Kiểm tra xem người chơi có trong clickCountMap hay không

                player.sendMessage(ChatColor.GREEN + "Các mục bạn đã click:");
                for (Map.Entry<String, Integer> entry : clickCountMap.entrySet()) {
                    String itemName = entry.getKey();
                    int clickCount = entry.getValue();
                    player.sendMessage(ChatColor.YELLOW + "- " + itemName + ": " + clickCount + " lần");
                }
                clickCountMap.clear(); // Xoá tất cả các mục trong clickCountMap khi người chơi đóng inventory stats
                player.sendMessage(ChatColor.RED + "Bạn đã đóng GUI stats mà không tăng điểm gì cả.");
            }
        }
    }

    @EventHandler
    public void onClickChapNhan(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        Inventory inventory = event.getClickedInventory();
        if(inventory != null && title.contains("Stats")){
            ItemStack clickedItem = event.getCurrentItem();
            if(clickedItem.hasItemMeta() && clickedItem.getItemMeta().hasDisplayName() && clickedItem.getItemMeta().getDisplayName().equals("Chấp nhận" )){
                if (!clickCountMap.isEmpty()) {
                    // Tính tổng số lần click từ clickCountMap
                    int totalClicks = clickCountMap.values().stream().mapToInt(Integer::intValue).sum();

                    for (Map.Entry<String, Integer> entry : clickCountMap.entrySet()) {
                        String statsType = entry.getKey();
                        int clickCount = entry.getValue();
                        PlayerDataManager.addStat(player.getName(), statsType, clickCount); // Cập nhật cache với số lần click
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
            // Thêm các trường hợp khác tương tự
            default:
                return null;
        }
    }

    private boolean checkTotalClicks(Player player) {
        // Lấy PlayerData từ cache
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData != null) {
            int totalPoints = playerData.getStats().gettotalPoints();
            int totalClicks = clickCountMap.values().stream().mapToInt(Integer::intValue).sum();
            return totalClicks >= totalPoints;
        }
        return false;
    }
}
