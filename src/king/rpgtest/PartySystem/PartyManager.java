package king.rpgtest.PartySystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class PartyManager {
    private final JavaPlugin plugin;
    private HashMap<UUID, List<Player>> parties;
    private HashMap<String, String> partyInvites; // Lưu trữ thông tin về lời mời tham gia party
    private HashMap<String, List<Player>> partyChats;

    public PartyManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.parties = new HashMap<>();
        this.partyInvites = new HashMap<>();
        this.partyChats = new HashMap<>();
    }

    public void createParty(Player leader) {
        UUID leaderUUID = leader.getUniqueId();
        List<Player> members = new ArrayList<>();
        members.add(leader);
        parties.put(leaderUUID, members);
        partyChats.put(leader.getName(), members);
    }


    public void disbandParty(Player leader) {
        UUID leaderUUID = leader.getUniqueId();
        List<Player> members = parties.remove(leaderUUID);
        if (members != null) {
            for (Player member : members) {
                member.sendMessage(ChatColor.YELLOW + "Nhóm của bạn đã bị giải tán!");
            }
        }
        leader.sendMessage("Leader UUID: " + leader.getUniqueId());
        leader.sendMessage("Leader Name: " + leader.getName());
        partyChats.remove(leader.getName());

    }


    public boolean isPlayerInAnyParty(Player player) {
        for (List<Player> partyMembers : parties.values()) {
            if (partyMembers.contains(player)) {
                return true;
            }
        }
        return false;
    }

    public UUID getLeaderUUIDByPlayer(Player player) {
        for (Map.Entry<UUID, List<Player>> entry : parties.entrySet()) {
            UUID leaderUUID = entry.getKey();
            List<Player> partyMembers = entry.getValue();
            if (partyMembers.contains(player)) {
                return leaderUUID;
            }
        }
        return null; // Trả về null nếu không tìm thấy player trong bất kỳ party nào
    }



    public boolean arePlayersInSameParty(Player attacker, Player victim) {
        UUID attackerLeaderUUID = getLeaderUUIDByPlayer(attacker);
        UUID victimLeaderUUID = getLeaderUUIDByPlayer(victim);
        // Kiểm tra xem cả hai UUID của leader có giống nhau không
        return attackerLeaderUUID != null && attackerLeaderUUID.equals(victimLeaderUUID);
    }


    public void addPlayerToParty(Player leader, Player member) {
        UUID leaderUUID = leader.getUniqueId();
        List<Player> members = parties.get(leaderUUID);
        if (members.size() < 6) {
            members.add(member);
            parties.put(leaderUUID, members);
            partyChats.put(leader.getName(), members);
        } else {
            member.sendMessage(ChatColor.RED + "Party is full!");
        }
    }

    public List<Player> getPartyLeader(Player leader) {
        UUID leaderUUID = leader.getUniqueId();
        return parties.get(leaderUUID);
    }

    public boolean isPartyLeader(Player player) {
        UUID leaderUUID = player.getUniqueId();
        return parties.containsKey(leaderUUID);
    }

    public void invitePlayer(Player leader, Player player) {
        if (!partyInvites.containsKey(player.getName())) {
            partyInvites.put(player.getName(), leader.getName());
            player.sendMessage(ChatColor.GREEN + "Bạn đã nhận được lời mời tham gia nhóm từ " + leader.getName());
            player.sendMessage(ChatColor.GREEN + "Để chấp nhận, hãy sử dụng lệnh /party accept");
        } else {
            player.sendMessage(ChatColor.RED + "Bạn đã nhận được lời mời từ một nhóm khác. Hãy từ chối hoặc chấp nhận lời mời trước đó trước khi nhận lời mời mới.");
        }
    }

    public void acceptPartyInvite(Player player) {
        String leaderName = partyInvites.remove(player.getName());
        if (leaderName != null) {
            Player leader = Bukkit.getPlayer(leaderName);
            if (leader != null && leader.isOnline()) {
                addPlayerToParty(leader, player);
                player.sendMessage(ChatColor.GREEN + "Bạn đã gia nhập nhóm của " + leaderName);
                leader.sendMessage(ChatColor.GREEN + player.getName() + " đã gia nhập nhóm của bạn.");
            } else {
                player.sendMessage(ChatColor.RED + "Lỗi: Người tạo nhóm không còn trực tuyến.");
            }
        } else {
            player.sendMessage(ChatColor.RED + "Bạn không có lời mời nào để chấp nhận.");
        }
    }

    public void kickPlayerFromParty(Player leader, Player member) {
        UUID leaderUUID = leader.getUniqueId();
        List<Player> members = parties.get(leaderUUID);
        if (members != null && members.contains(member)) {
            members.remove(member);
            member.sendMessage(ChatColor.YELLOW + "Bạn đã bị kick khỏi nhóm!");
        }
    }

    public void sendPartyChat(Player sender, String message) {
        UUID senderUUID = getLeaderUUIDByPlayer(sender);
        if (senderUUID != null) {
            List<Player> partyMembers = parties.get(senderUUID);
            if (partyMembers != null) {
                for (Player member : partyMembers) {
                    member.sendMessage(ChatColor.AQUA + "[Party] " + sender.getName() + ": " + message);
                }
                return; // Thoát khỏi phương thức sau khi gửi tin nhắn cho tất cả thành viên
            }
        }
        sender.sendMessage(ChatColor.RED + "Bạn không có trong một nhóm.");
    }

    public int getPartySize(Player player) {
        UUID leaderUUID = getLeaderUUIDByPlayer(player);
        if (leaderUUID != null) {
            List<Player> partyMembers = parties.get(leaderUUID);
            if (partyMembers != null) {
                return partyMembers.size() + 1; // Thêm 1 cho chính người chơi gửi exp
            }
        }
        return 1; // Nếu không tìm thấy party hoặc không có thành viên khác
    }

    public List<Player> getPartyMembers(Player player) {
        UUID leaderUUID = getLeaderUUIDByPlayer(player);
        if (leaderUUID != null) {
            return parties.get(leaderUUID);
        }
        return Collections.singletonList(player); // Trả về một danh sách chứa chính người chơi nếu không có party
    }

}
