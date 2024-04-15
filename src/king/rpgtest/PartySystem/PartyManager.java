package king.rpgtest.PartySystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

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
    }


    public void disbandParty(Player leader) {
        List<Player> members = parties.remove(leader.getName());
        if (members != null) {
            for (Player member : members) {
                member.sendMessage(ChatColor.YELLOW + "Nhóm của bạn đã bị giải tán!");
            }
        }
        leader.sendMessage("Leader UUID: " + leader.getUniqueId());
        leader.sendMessage("Leader Name: " + leader.getName());
    }


    public boolean isPlayerInParty(Player player) {
        return parties.containsKey(player.getName());
    }

    public boolean arePlayersInSameParty(Player attacker, Player victim) {
        List<Player> attackerParty = parties.get(attacker.getName());
        List<Player> victimParty = parties.get(victim.getName());
        // Kiểm tra nếu cả hai người chơi đều có trong một nhóm và nhóm của họ giống nhau
        return attackerParty != null && victimParty != null && attackerParty.equals(victimParty);
    }

    public void addPlayerToParty(Player leader, Player member) {
        List<Player> members = parties.get(leader.getName());
        if (members.size() < 6) {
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
            member.sendMessage(ChatColor.YELLOW + "Bạn đã bị kick khỏi nhóm!");
        }
    }


}
