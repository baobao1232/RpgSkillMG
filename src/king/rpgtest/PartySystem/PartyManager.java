package king.rpgtest.PartySystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PartyManager {
    private final JavaPlugin plugin;
    private HashMap<String, List<Player>> parties;
    private HashMap<String, String> partyInvites; // Lưu trữ thông tin về lời mời tham gia party

    public PartyManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.parties = new HashMap<>();
        this.partyInvites = new HashMap<>();
    }

    public void createParty(Player leader) {
        List<Player> members = new ArrayList<>();
        members.add(leader);
        parties.put(leader.getName(), members);
        PartyTitle partyTitle = new PartyTitle(leader, leader.getName());
        partyTitle.createMedal(leader, leader.getName());
    }


    public void disbandParty(Player leader, PartyTitle partyTitle) {
        List<Player> members = parties.remove(leader.getName());
        if (members != null) {
            for (Player member : members) {
                member.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
                member.sendMessage(ChatColor.YELLOW + "Nhóm của bạn đã bị giải tán!");
            }
        }
        leader.sendMessage("Leader UUID: " + leader.getUniqueId());
        leader.sendMessage("Leader Name: " + leader.getName());
        PartyTitle.removeMedal(leader);
    }


    public boolean isPlayerInParty(Player player) {
        return parties.containsKey(player.getName());
    }

    public void addPlayerToParty(Player leader, Player member) {
        List<Player> members = parties.get(leader.getName());
        if (members.size() < 4) {
            members.add(member);
            parties.put(leader.getName(), members);
        } else {
            member.sendMessage(ChatColor.RED + "Party is full!");
        }
    }

    public List<Player> getPartyLeader(Player leader) {
        return parties.get(leader.getName());
    }

    public boolean isPartyLeader(Player player) {
        return parties.containsKey(player.getName());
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
                PartyTitle partyTitle = new PartyTitle(leader, leader.getName());
                partyTitle.createMedal(leader, leader.getName());
            } else {
                player.sendMessage(ChatColor.RED + "Lỗi: Người tạo nhóm không còn trực tuyến.");
            }
        } else {
            player.sendMessage(ChatColor.RED + "Bạn không có lời mời nào để chấp nhận.");
        }
    }

    public void kickPlayerFromParty(Player leader, Player member) {
        List<Player> members = parties.get(leader.getName());
        if (members != null && members.contains(member)) {
            members.remove(member);
            parties.put(leader.getName(), members);
            member.sendMessage(ChatColor.YELLOW + "Bạn đã bị kick khỏi nhóm!");
            PartyTitle.removeMedal(leader);
        }
    }

    public PartyTitle getPartyTitle(Player player) {
        String playerName = player.getName();
        if (parties.containsKey(playerName)) {
            List<Player> members = parties.get(playerName);
            if (members != null && !members.isEmpty()) {
                Player leader = members.get(0);
                return new PartyTitle(leader, playerName); // Tạo hoặc trả về PartyTitle của nhóm
            }
        }
        return null;
    }
}
