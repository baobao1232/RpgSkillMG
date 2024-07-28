package king.rpgtest.PartySystem;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.ArrayList;
import java.util.List;

public class PartyGui {

    public static void openPartyGui(Player player, List<Player> partyMembers) {
        int partySize = partyMembers.size();
        String guiTitle = ChatColor.RED + "Party Info (" + partySize + "/5)";
        Inventory gui = Bukkit.createInventory(null, 36, guiTitle);

        // Add leader's head to the GUI
        Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
        ItemStack leaderHead = PartyManager.getPlayerHead(leader);
        ItemMeta leaderMeta = leaderHead.getItemMeta();
        leaderMeta.setDisplayName(ChatColor.YELLOW + "Leader: " + leader.getName() + " Level: " + PartyData.getLevel(leader));

        // Thêm thông tin về máu và mana vào lore cho Leader
        List<String> leaderLore = new ArrayList<>();
        double leaderCurrentHealth = leader.getHealth();
        String leaderformattedHealth = String.format("%.0f", leaderCurrentHealth);

        leaderLore.add(ChatColor.RED + "HP: " + leaderformattedHealth + " / " + PartyData.getMaxHealth(leader)); // Sử dụng leaderCurrentHealth
        leaderLore.add(ChatColor.BLUE + "MP: " + PartyData.getCurrentMana(leader) + " / " + PartyData.getMaxMana(leader));
        leaderMeta.setLore(leaderLore);

        leaderHead.setItemMeta(leaderMeta);
        gui.setItem(20, leaderHead);

        // Add members' heads to the GUI
        int[] memberSlots = {21, 22, 23, 24}; // Các slot cho các thành viên
        for (int i = 1; i < partyMembers.size(); i++) {
            Player member = partyMembers.get(i);
            ItemStack memberHead = PartyManager.getPlayerHead(member);
            ItemMeta memberMeta = memberHead.getItemMeta();
            memberMeta.setDisplayName(ChatColor.YELLOW + member.getName() + " Level: " + PartyData.getLevel(member));

            // Thêm thông tin về máu và mana vào lore cho các thành viên
            List<String> memberLore = new ArrayList<>();
            double memberCurrentHealth = member.getHealth();
            String memberformattedHealth = String.format("%.0f", memberCurrentHealth);

            memberLore.add(ChatColor.RED + "HP: " + memberformattedHealth + " / " + PartyData.getMaxHealth(member)); // Sử dụng memberCurrentHealth
            memberLore.add(ChatColor.BLUE + "MP: " + PartyData.getCurrentMana(member) + " / " + PartyData.getMaxMana(member));

            // Kiểm tra nếu người chơi là lãnh đạo, thêm dòng lore "Chuột phải để kick"
            if (member.equals(leader)) {
                memberLore.add(ChatColor.GREEN + "Chuột phải để kick");
            }

            memberMeta.setLore(memberLore);

            memberHead.setItemMeta(memberMeta);
            gui.setItem(memberSlots[i - 1], memberHead); // Đặt đầu của thành viên vào các slot 29-33
        }

        // Add chat item to slot 6
        ItemStack chatItem = new ItemStack(Material.PAPER); // Bạn có thể thay đổi loại vật liệu cho phù hợp
        ItemMeta chatMeta = chatItem.getItemMeta();
        chatMeta.setDisplayName(ChatColor.GREEN + "Chats");
        List<String> chatLore = new ArrayList<>();
        chatLore.add(ChatColor.GRAY + "/pt chats <nội dung> để chat trong team");
        chatMeta.setLore(chatLore);
        chatItem.setItemMeta(chatMeta);
        gui.setItem(6, chatItem);

        // Add guide item to slot 7
        ItemStack guideItem = new ItemStack(Material.BOOK); // Bạn có thể thay đổi loại vật liệu cho phù hợp
        ItemMeta guideMeta = guideItem.getItemMeta();
        guideMeta.setDisplayName(ChatColor.YELLOW + "Hướng dẫn sử dụng PT");
        // Thêm lore nếu cần
        List<String> guideLore = new ArrayList<>();
        guideLore.add(ChatColor.GRAY + "Sử dụng PT như sau: ..."); // Thêm hướng dẫn cụ thể của bạn
        guideMeta.setLore(guideLore);
        guideItem.setItemMeta(guideMeta);
        gui.setItem(7, guideItem);

        // Add close GUI item to slot 8
        ItemStack closeItem = new ItemStack(Material.BARRIER); // Bạn có thể thay đổi loại vật liệu cho phù hợp
        ItemMeta closeMeta = closeItem.getItemMeta();
        closeMeta.setDisplayName(ChatColor.RED + "Đóng GUI");
        // Thêm lore nếu cần
        closeItem.setItemMeta(closeMeta);
        gui.setItem(8, closeItem);

        player.openInventory(gui);

        // Lập lịch cho việc cập nhật GUI
        scheduleGuiUpdate(player, partyMembers, gui);
    }


    private static void scheduleGuiUpdate(Player player, List<Player> partyMembers, Inventory gui) {
        BukkitScheduler scheduler = Bukkit.getServer().getScheduler();
        scheduler.scheduleSyncRepeatingTask(Main.getPlugin(), () -> {
            updateGui(player, partyMembers, gui);
        }, 0L, 20L); // Cập nhật GUI mỗi 1 giây (20 ticks)
    }

    private static void updateGui(Player player, List<Player> partyMembers, Inventory gui) {
        // Cập nhật thông tin trong GUI cho Leader
        Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
        ItemStack leaderHead = gui.getItem(0);
        if (leaderHead != null) {
            ItemMeta leaderMeta = leaderHead.getItemMeta();
            if (leaderMeta != null) {
                double leaderCurrentHealth = leader.getHealth();
                String leaderformattedHealth = String.format("%.0f", leaderCurrentHealth);

                leaderMeta.setDisplayName(ChatColor.YELLOW + "Leader: " + leader.getName() + " Level: " + PartyData.getLevel(leader));

                List<String> leaderLore = new ArrayList<>();
                leaderLore.add(ChatColor.RED + "HP: " + leaderformattedHealth + " / " + PartyData.getMaxHealth(leader));
                leaderLore.add(ChatColor.BLUE + "MP: " + PartyData.getCurrentMana(leader) + " / " + PartyData.getMaxMana(leader));
                leaderMeta.setLore(leaderLore);

                leaderHead.setItemMeta(leaderMeta);
                gui.setItem(0, leaderHead);
            }
        }

        // Cập nhật thông tin trong GUI cho các thành viên khác
        for (int i = 1; i < partyMembers.size(); i++) {
            Player member = partyMembers.get(i);
            ItemStack memberHead = gui.getItem(i);
            if (memberHead != null) {
                ItemMeta memberMeta = memberHead.getItemMeta();
                if (memberMeta != null) {
                    double memberCurrentHealth = member.getHealth();
                    String memberformattedHealth = String.format("%.0f", memberCurrentHealth);

                    memberMeta.setDisplayName(ChatColor.YELLOW + member.getName() + " Level: " + PartyData.getLevel(member));

                    List<String> memberLore = new ArrayList<>();
                    memberLore.add(ChatColor.RED + "HP: " + memberformattedHealth + " / " + PartyData.getMaxHealth(member));
                    memberLore.add(ChatColor.BLUE + "MP: " + PartyData.getCurrentMana(member) + " / " + PartyData.getMaxMana(member));

                    // Kiểm tra nếu người chơi là lãnh đạo, thêm dòng lore "Chuột phải để kick"
                    if (member.equals(leader)) {
                        memberLore.add(ChatColor.GREEN + "Chuột phải để kick");
                    }

                    memberMeta.setLore(memberLore);

                    memberHead.setItemMeta(memberMeta);
                    gui.setItem(i, memberHead);
                }
            }
        }

        player.updateInventory();
    }

    public static void findPartyGui(Player player) {
        List<String> partyList = PartyManager.getPartyList(); // Lấy danh sách các nhóm từ PartyManager, phụ thuộc vào cách bạn triển khai PartyManager

        if (partyList.isEmpty()) {
            // Nếu không có party nào, hiển thị một thông báo hoặc GUI trống
            player.sendMessage(ChatColor.RED + "Không có party nào tồn tại.");
            return;
        }

        int guiSize = Math.min(45, partyList.size()); // 45 ô đủ cho 5 hàng
        int adjustedSize = ((guiSize + 8) / 9) * 9; // Làm tròn lên đến bội số của 9
        Inventory gui = Bukkit.createInventory(null, adjustedSize, ChatColor.RED + "Party List");

        // Thêm item vào GUI cho mỗi nhóm
        int slot = 0;
        for (String partyName : partyList) {
            ItemStack partyItem = new ItemStack(Material.BOOK);
            ItemMeta meta = partyItem.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.YELLOW + partyName);
                partyItem.setItemMeta(meta);
                gui.setItem(slot++, partyItem);
            }
        }

        player.openInventory(gui);
    }

}
