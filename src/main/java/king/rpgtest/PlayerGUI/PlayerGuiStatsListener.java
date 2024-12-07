package king.rpgtest.PlayerGUI;

import king.rpgtest.FriendAndEnemySystem.FaEGUI;
import king.rpgtest.PartySystem.PartyManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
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
    private PartyManager partyManager;
    private Map<UUID, String> playerGuiMap = new HashMap<>();

    public PlayerGuiStatsListener(Plugin plugin, PartyManager partyManager) {
        this.plugin = plugin;
        this.partyManager = partyManager;
    }

    @EventHandler
    public void onClickProfileGui(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        UUID playerUUID = player.getUniqueId();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
        Inventory inventory = event.getClickedInventory();
        ItemStack clickedItem = event.getCurrentItem();
        if(inventory != null && event.getView().getOriginalTitle().contains("profile")){
            event.setCancelled(true);
            ItemMeta meta = clickedItem.getItemMeta();
            String targetName = playerGuiMap.get(playerUUID);
            Player targetPlayer = Bukkit.getServer().getPlayer(targetName);

            if(event.getRawSlot() == 8 && meta.getDisplayName().contains("Kết bạn")){
                FaEGUI.processFriendRequest(player, targetName);
                //player.sendMessage("Bạn đã gửi yêu cầu kết bạn cho đối phương");
            }else if(event .getRawSlot() == 17 && meta.getDisplayName().contains("Mời vào nhóm")){
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage(partyManager.prefix + "Bạn không ở trong party nào cả!");
                    return;
                }

                if (!partyManager.isPartyLeader(player)) {
                    player.sendMessage(partyManager.prefix + "Chỉ leader mới có thể mời người vào nhóm!");
                    return;
                }

                if (partyManager.isPlayerInAnyParty(targetPlayer)) {
                    player.sendMessage(PartyManager.prefix + "Người chơi " + targetName + " đã ở trong một nhóm rồi!");
                    return;
                }

                partyManager.invitePlayer(player, targetPlayer);
                player.sendMessage(partyManager.prefix + "Bạn đã mời §e" + targetName + "§f vào nhóm, vui lòng đợi họ đồng ý");


            }
        }
    }

    @EventHandler
    public void onClickGuiStats(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        UUID playerUUID = player.getUniqueId();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
        Inventory inventory = event.getClickedInventory();
        if (inventory != null && event.getView().getOriginalTitle().contains("Stats")) {
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null) {
                String itemName = ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName());
                String statsType = convertItemToStatsType(itemName);
                if (statsType != null) {
                    // Kiểm tra xem người chơi đã hết điểm cấp độ chưa
                    if (!checkTotalClicks(player)) {
                        // Nếu chưa hết điểm cấp độ, tiếp tục count click
                        Map<String, Integer> playerClickMap = clickCountMap.getOrDefault(playerUUID, new HashMap<>());

                        // Kiểm tra xem có key cho statsType trong playerClickMap không
                        if (!playerClickMap.containsKey(statsType)) {
                            playerClickMap.put(statsType, 0);
                        }

                        // Lấy số lần click hiện tại cho loại stats
                        int clickCount = playerClickMap.get(statsType);

                        // Tính tổng số lần click cho tất cả các loại stats
                        int totalClicks = 0;
                        for (int count : playerClickMap.values()) {
                            totalClicks += count;
                        }

                        // Kiểm tra xem còn điểm cấp độ không trước khi tăng
                        if (playerData.getStats().gettotalPoints() - totalClicks > 0) {
                            // Tăng số lần click cho loại stats
                            playerClickMap.put(statsType, clickCount + 1);
                        } else {
                            player.sendMessage(ChatColor.RED + "Không thể tăng thêm điểm ở " + itemName + " vì đã hết điểm cấp độ!");
                            return;
                        }

                        // Cập nhật lại Map với số lần click mới
                        clickCountMap.put(playerUUID, playerClickMap);

                        // Cập nhật lore của item với số lần click mới
                        updateItemLore(clickedItem, itemName, playerClickMap.get(statsType), playerData.getStats().gettotalPoints());
                        event.getWhoClicked().sendMessage("Bạn đã click vào " + itemName + " " + playerClickMap.get(statsType) + " lần.");
                        updatePotentialPointsLore(player, inventory, playerData);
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

    private void updatePotentialPointsLore(Player player, Inventory inventory, PlayerData playerData)  {
        // Lấy tổng số điểm từ PlayerData
        int totalPoints = playerData.getStats().gettotalPoints();
        int totalClicks = 0;

        // Tính tổng số lần click cho tất cả các loại stats
        for (Map<String, Integer> playerClickMap : clickCountMap.values()) {
            for (int clickCount : playerClickMap.values()) {
                totalClicks += clickCount;
            }
        }

        // Tính số điểm tiềm năng còn lại
        int remainingStats = totalPoints - totalClicks;

        // Lặp qua mỗi mục trong GUI Stats để cập nhật hàng lore "Điểm tiềm năng"
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && item.hasItemMeta()) {
                ItemMeta meta = item.getItemMeta();
                if (meta.hasLore()) {
                    List<String> lore = meta.getLore();
                    for (int i = 0; i < lore.size(); i++) {
                        String line = ChatColor.stripColor(lore.get(i));
                        if (line.contains("điểm tiềm năng")) {
                            // Tạo dòng lore mới theo format yêu cầu
                            String newLine = ChatColor.translateAlternateColorCodes('&',
                                    "&8&o(( &7&oBạn đang có &f&o " + remainingStats + " &7&ođiểm tiềm năng &8&o))"
                            );
                            lore.set(i, newLine); // Cập nhật dòng lore mới
                            meta.setLore(lore); // Set lại lore cho ItemMeta
                            item.setItemMeta(meta); // Set lại ItemMeta cho ItemStack
                            break;
                        }
                    }
                    inventory.setItem(slot, item); // Cập nhật item vào GUI
                }
            }
        }
    }

//    @EventHandler
//    public void onInteract(PlayerInteractEvent event) {
//        Player player = event.getPlayer();
//        // Kiểm tra nếu người chơi ấn phím "Y"
//        if (event.getPlayer().isSneaking() && event.getPlayer().getInventory().getHeldItemSlot() == 8) {
//            PlayerGuiStats.openStatsGUI(player, player);
//        }
//    }

    private boolean checkTotalClicks(Player player) {
        // Lấy PlayerData từ cache
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData != null) {
            int totalPoints = playerData.getStats().gettotalPoints();

            // Đếm số lượng item stats mà người chơi đã click
            int totalClicks = 0;
            if (clickCountMap.containsKey(player.getUniqueId())) {
                Map<String, Integer> playerClickMap = clickCountMap.get(player.getUniqueId());
                for (int clickCount : playerClickMap.values()) {
                    totalClicks += clickCount;
                }
            }

            // Lấy số lượng click đã được giảm ra khỏi stats hiện tại
            if (clickCountMap.containsKey(player.getUniqueId())) {
                Map<String, Integer> playerClickMap = clickCountMap.get(player.getUniqueId());
                for (String statsType : playerClickMap.keySet()) {
                    int clickCount = playerClickMap.get(statsType);
                    totalClicks -= Math.max(clickCount, 0); // Đảm bảo không tính số lần giảm âm
                }
            }

            // Kiểm tra xem người chơi đã sử dụng hết điểm tiềm năng hay chưa
            return totalClicks >= totalPoints;
        }
        return false;
    }

    @EventHandler
    public void onCloseGuiStats(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();
        if (inventory != null && event.getView().getOriginalTitle().contains("Stats")) {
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
        String title = event.getView().getOriginalTitle();
        Inventory inventory = event.getClickedInventory();
        if (inventory != null && title.contains("Stats")) {
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null && clickedItem.hasItemMeta()) {
                ItemMeta itemMeta = clickedItem.getItemMeta();
                if (itemMeta != null && itemMeta.hasDisplayName()) {
                    String displayName = ChatColor.stripColor(itemMeta.getDisplayName());
                    if ("Chấp Nhận".equals(displayName)) {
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
                                    PlayerDataManager.modifyStat(playerUUID, statsType, clickCount, true); // Cập nhật cache với số lần click
                                    // Gửi tin nhắn cho người chơi về các chỉ số đã tăng
                                    player.sendMessage(ChatColor.GREEN + "Bạn đã tăng " + statsType + " " + clickCount + " lần.");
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

    private void updateItemLore(ItemStack item, String baseName, int clickCount, int totalPoints) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.getLore();
            if (lore != null) {
                boolean updatedTotalPoints = false; // Flag to track if total points line is updated
                // Tìm và cập nhật dòng lore chứa thông tin về số lần click
                for (int i = 0; i < lore.size(); i++) {
                    String line = lore.get(i);
                    if (line.contains(baseName)) {
                        // Tách giá trị hiện tại và số lượng click từ dòng lore
                        String[] parts = line.split(": ");
                        String originalValue = parts[1].split(" ")[0]; // Lấy phần giá trị trước dấu cách
                        // Lấy màu sắc của dòng hiện tại
                        ChatColor color = ChatColor.getByChar(line.charAt(1));
                        // Cập nhật dòng lore với giá trị gốc và số lượng click mới, giữ nguyên màu
                        lore.set(i, color + "  • " + baseName + ": " + originalValue + " " + ChatColor.RESET + "§8(§e+" + clickCount + ChatColor.RESET + "§8)");

                        // Cập nhật điểm tiềm năng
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
                return "MP";
            case "Tốc Độ":
                return "SPD";
            default:
                return null;
        }
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (player.isSneaking()) { // Kiểm tra nếu đang đè Shift
            if (event.getRightClicked() instanceof Player) {
                Player clickedPlayer = (Player) event.getRightClicked();
                PlayerGuiStats.openOtherPlayerGui(player, clickedPlayer);
                playerGuiMap.put(player.getUniqueId(), clickedPlayer.getName());
            }
        }
    }

    @EventHandler
    public void DongGuiGiamDinh(InventoryCloseEvent event) {
        String title = event.getView().getOriginalTitle();
        if (title.contains("profile")) {
            playerGuiMap.clear();
        }
    }
}
