package king.rpgtest.PartySystem;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class PartyManager {
    private final JavaPlugin plugin;
    public static HashMap<UUID, List<Player>> parties;
    private static final Map<UUID,UUID> rewardIds=new HashMap<>();
    public static UUID rewardPartyId(Player p){UUID leader=getLeaderUUIDByPlayer(p);return leader==null?null:rewardIds.computeIfAbsent(leader,x->UUID.randomUUID());}
    private HashMap<String, String> partyInvites; // Lưu trữ thông tin về lời mời tham gia party
    private HashMap<String, List<Player>> partyChats;
    public static String prefix = "§aParty §7> §f";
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
        rewardIds.put(leaderUUID,UUID.randomUUID());
        partyChats.put(leader.getName(), members);
    }


    public void disbandParty(Player leader) {
        UUID leaderUUID = leader.getUniqueId();
        List<Player> members = parties.remove(leaderUUID);
        rewardIds.remove(leaderUUID);
        if (members != null) {
            for (Player member : members) {
                member.sendMessage(prefix + "Nhóm của bạn đã bị giải tán!");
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

    public static UUID getLeaderUUIDByPlayer(Player player) {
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
        if (members != null && members.size() < EncounterRewards.maxMembers() && !isPlayerInAnyParty(member)) {
            members.add(member);
            parties.put(leaderUUID, members);
            partyChats.put(leader.getName(), members);
        } else {
            member.sendMessage(prefix + "Party đã đầy rồi");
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
            // Thêm lời mời vào HashMap
            partyInvites.put(player.getName(), leader.getName());

            // Gửi tin nhắn đến người chơi
            player.sendMessage(prefix + "Bạn đã nhận được lời mời tham gia nhóm từ §e" + leader.getName());
            player.sendMessage(prefix + "Để chấp nhận, hãy sử dụng lệnh §b/party accept");
            player.sendMessage(prefix + "CẢNH BÁO: Lời mời chỉ tồn tại 30s");

            // Lên lịch xóa lời mời sau 30 giây
            Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                if (leader.getName().equals(partyInvites.get(player.getName()))) {
                    partyInvites.remove(player.getName());
                    player.sendMessage(prefix + "Lời mời từ §e" + leader.getName() + " §6đã hết hạn.");
                }
            }, 30 * 20); // 20 ticks = 1 giây
        } else {
            player.sendMessage(prefix + "Bạn đã nhận được lời mời từ một nhóm khác. Hãy từ chối hoặc chấp nhận lời mời trước đó trước khi nhận lời mời mới.");
        }
    }

    public void acceptPartyInvite(Player player) {
        String leaderName = partyInvites.remove(player.getName());
        if (leaderName != null) {
            Player leader = Bukkit.getPlayer(leaderName);
            if (leader != null && leader.isOnline() && isPartyLeader(leader) && !isPlayerInAnyParty(player) && getPartySize(leader)<EncounterRewards.maxMembers()) {
                addPlayerToParty(leader, player);
                player.sendMessage(prefix + "Bạn đã gia nhập nhóm của §e" + leaderName);
                leader.sendMessage(prefix + "§e" + player.getName() + "§f đã gia nhập nhóm của bạn.");
            } else {
                player.sendMessage(prefix + "Lỗi: Người tạo nhóm không còn trực tuyến.");
            }
        } else {
            player.sendMessage(prefix + "Bạn không có lời mời nào để chấp nhận.");
        }
    }

    public void kickPlayerFromParty(Player leader, Player member) {
        UUID leaderUUID = leader.getUniqueId();
        List<Player> members = parties.get(leaderUUID);
        if (members != null && !leader.equals(member) && members.contains(member)) {
            members.remove(member);
            member.sendMessage(prefix + "Bạn đã bị kick khỏi nhóm!");
        }
    }

    public void sendPartyChat(Player sender, BaseComponent[] message) {
        UUID senderUUID = getLeaderUUIDByPlayer(sender);
        if (senderUUID != null) {
            List<Player> partyMembers = parties.get(senderUUID);
            if (partyMembers != null) {
                // Tạo prefix dạng String và convert sang BaseComponent[]
                String prefixText = "§b[Party] §f" + sender.getName() + ": ";
                BaseComponent[] prefixComponents = TextComponent.fromLegacyText(prefixText);

                // Kết hợp prefix + message
                BaseComponent[] finalMessage = new BaseComponent[prefixComponents.length + message.length];
                System.arraycopy(prefixComponents, 0, finalMessage, 0, prefixComponents.length);
                System.arraycopy(message, 0, finalMessage, prefixComponents.length, message.length);

                for (Player member : partyMembers) {
                    member.spigot().sendMessage(finalMessage);
                }
                return;
            }
        }

        sender.sendMessage(prefix + "Bạn không có trong một nhóm.");
    }

    public static int getPartySize(Player player) {
        UUID leaderUUID = getLeaderUUIDByPlayer(player);
        if (leaderUUID != null) {
            List<Player> partyMembers = parties.get(leaderUUID);
            if (partyMembers != null) {
                return partyMembers.size();
            }
        }
        return 0; // Nếu không tìm thấy party hoặc không có thành viên khác
    }

    public static List<Player> getPartyMembers(Player player) {
        UUID leaderUUID = getLeaderUUIDByPlayer(player);
        if (leaderUUID != null) {
            return parties.get(leaderUUID);
        }
        return Collections.singletonList(player); // Trả về một danh sách chứa chính người chơi nếu không có party
    }

    public static  List<String> getPartyList() {
        List<String> partyList = new ArrayList<>();
        // Lặp qua tất cả các nhóm và thêm tên của mỗi nhóm vào danh sách
        for (Map.Entry<UUID, List<Player>> entry : parties.entrySet()) {
            UUID leaderUUID = entry.getKey();
            Player leader = Bukkit.getPlayer(leaderUUID);
            if (leader != null) {
                partyList.add(leader.getName() + "'s Party");
            }
        }
        return partyList;
    }

    public static ItemStack getPlayerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD, 1);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(player);
        head.setItemMeta(meta);
        return head;
    }

}
