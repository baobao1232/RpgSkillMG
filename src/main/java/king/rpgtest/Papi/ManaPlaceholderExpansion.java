package king.rpgtest.Papi;

import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.List;

public class ManaPlaceholderExpansion extends PlaceholderExpansion {
    @Override
    public @NotNull String getIdentifier() {
        return "rpgtest";  // Tiền tố placeholder: %rpgmana_current% hoặc %rpgmana_max%
    }

    @Override
    public @NotNull String getAuthor() {
        return "KingCIC";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true; // Cho phép hoạt động mà không cần đăng ký trong config của PlaceholderAPI
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String identifier) {
        if (player == null || !player.isOnline()) return null;

        Player onlinePlayer = player.getPlayer();
        if (onlinePlayer == null) return null; // Người chơi không online

        CharacterData data = PlayerDataManager.getCharacterData(onlinePlayer);
        if (data == null) return null;
        List<Player> partyMembers = PartyManager.getPartyMembers(onlinePlayer);

        switch (identifier) {
            case "currenthp":
                double health = onlinePlayer.getHealth();
                DecimalFormat df = new DecimalFormat("#");
                String healthString = df.format(health);
                return healthString;
            case "maxhp":
                return String.valueOf(data.getMAXHP());
            case "currentmana":
                return String.valueOf(data.getCURRENTMP());
            case "maxmana":
                return String.valueOf(data.getMAXMP());
            case "str":
                return String.valueOf(data.getSTATS().getSTR());
            case "def":
                return String.valueOf(data.getSTATS().getDEF());
            case "dex":
                return String.valueOf(data.getSTATS().getDEX());
            case "ap":
                return String.valueOf(data.getSTATS().getAP());
            case "hp":
                return String.valueOf(data.getSTATS().getHP());
            case "mp":
                return String.valueOf(data.getSTATS().getMP());
            case "spd":
                return String.valueOf(data.getSTATS().getSPD());
            case "level":
                return String.valueOf(data.getLEVEL());
            case "current_exp":
                return String.valueOf(data.getEXP());
            case "exp_next_level":
                return String.valueOf(data.getExpRequirementForLevel());
            case "soul":
                return String.valueOf(data.getSOUL());
            case "class":
                return String.valueOf(data.getCLASS());
                //party
            case "party_member_count":
                int partySize = PartyManager.getPartySize(onlinePlayer);
                return Integer.toString(partySize);
            case "leader_name":
                if (!partyMembers.isEmpty()) {
                    Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
                    return leader.getName(); // Tên của leader
                }
                return "Không có leader";
            case "leader_level":
                if (!partyMembers.isEmpty()) {
                    Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
                    return String.valueOf(leader.getLevel());
                }
                return "Không có leader";
            case "leader_hp":
                if (!partyMembers.isEmpty()) {
                    Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
                    return String.valueOf(String.format("%.1f",leader.getHealth())); // HP của leader
                }
                return "Không có leader";
            case "leader_max_hp":
                if (!partyMembers.isEmpty()) {
                    Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
                    CharacterData leaderData = PlayerDataManager.getCharacterData(leader);
                    return String.valueOf(leaderData.getMAXHP()); // Max HP của leader
                }
                return "Không có leader";
            case "leader_mp":
                if (!partyMembers.isEmpty()) {
                    Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
                    CharacterData leaderData = PlayerDataManager.getCharacterData(leader);
                    return String.valueOf(leaderData.getCURRENTMP());
                }
                return "Không có leader";
            case "leader_max_mp":
                if (!partyMembers.isEmpty()) {
                    Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
                    CharacterData leaderData = PlayerDataManager.getCharacterData(leader);
                    return String.valueOf(leaderData.getMAXMP());
                }
                return "Không có leader";
            case "leader_class":
                if (!partyMembers.isEmpty()) {
                    Player leader = partyMembers.get(0); // Lãnh đạo là thành viên đầu tiên trong danh sách
                    CharacterData leaderData = PlayerDataManager.getCharacterData(leader);
                    return String.valueOf(leaderData.getCLASS()); // Lớp của leader
                }
                return "Không có leader";
            case "member_1_name":
                if (partyMembers.size() > 1) {
                    Player member1 = partyMembers.get(1);
                    CharacterData member1Data = PlayerDataManager.getCharacterData(member1);
                    return member1.getName(); // Tên của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_1_hp":
                if (partyMembers.size() > 1) {
                    Player member1 = partyMembers.get(1);
                    return String.valueOf(member1.getHealth()); // HP của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_1_max_hp":
                if (partyMembers.size() > 1) {
                    Player member1 = partyMembers.get(1);
                    CharacterData member1Data = PlayerDataManager.getCharacterData(member1);
                    return String.valueOf(member1Data.getMAXHP()); // Max HP của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_1_mp":
                if (partyMembers.size() > 1) {
                    Player member1 = partyMembers.get(1);
                    CharacterData member1Data = PlayerDataManager.getCharacterData(member1);
                    return String.valueOf(member1Data.getCURRENTMP()); // MP của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_1_max_mp":
                if (partyMembers.size() > 1) {
                    Player member1 = partyMembers.get(1);
                    CharacterData member1Data = PlayerDataManager.getCharacterData(member1);
                    return String.valueOf(member1Data.getMAXMP()); // Max MP của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_1_class":
                if (partyMembers.size() > 1) {
                    Player member1 = partyMembers.get(1);
                    CharacterData member1Data = PlayerDataManager.getCharacterData(member1);
                    return String.valueOf(member1Data.getCLASS()); // Lớp của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_2_name":
                if (partyMembers.size() > 2) {
                    Player member2 = partyMembers.get(2);
                    CharacterData member2Data = PlayerDataManager.getCharacterData(member2);
                    return member2.getName(); // Tên của thành viên thứ hai
                }
                return "Không có thành viên";
            case "member_2_hp":
                if (partyMembers.size() > 2) {
                    Player member2 = partyMembers.get(2);
                    return String.valueOf(member2.getHealth()); // HP của thành viên thứ hai
                }
                return "Không có thành viên";
            case "member_2_max_hp":
                if (partyMembers.size() > 2) {
                    Player member2 = partyMembers.get(2);
                    CharacterData member2Data = PlayerDataManager.getCharacterData(member2);
                    return String.valueOf(member2Data.getMAXHP()); // Max HP của thành viên thứ hai
                }
                return "Không có thành viên";
            case "member_2_mp":
                if (partyMembers.size() > 2) {
                    Player member2 = partyMembers.get(2);
                    CharacterData member2Data = PlayerDataManager.getCharacterData(member2);
                    return String.valueOf(member2Data.getCURRENTMP()); // MP của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_2_max_mp":
                if (partyMembers.size() > 2) {
                    Player member2 = partyMembers.get(2);
                    CharacterData member2Data = PlayerDataManager.getCharacterData(member2);
                    return String.valueOf(member2Data.getMAXMP()); // Max MP của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_2_class":
                if (partyMembers.size() > 2) {
                    Player member2 = partyMembers.get(2);
                    CharacterData member2Data = PlayerDataManager.getCharacterData(member2);
                    return String.valueOf(member2Data.getCLASS()); // Lớp của thành viên thứ hai
                }
                return "Không có thành viên";
            case "member_3_name":
                if (partyMembers.size() > 3) {
                    Player member3 = partyMembers.get(3);
                    CharacterData member3Data = PlayerDataManager.getCharacterData(member3);
                    return member3.getName(); // Tên của thành viên thứ ba
                }
                return "Không có thành viên";
            case "member_3_hp":
                if (partyMembers.size() > 3) {
                    Player member3 = partyMembers.get(3);
                    return String.valueOf(member3.getHealth()); // HP của thành viên thứ ba
                }
                return "Không có thành viên";
            case "member_3_max_hp":
                if (partyMembers.size() > 3) {
                    Player member3 = partyMembers.get(3);
                    CharacterData member3Data = PlayerDataManager.getCharacterData(member3);
                    return String.valueOf(member3Data.getMAXHP()); // Max HP của thành viên thứ ba
                }
                return "Không có thành viên";
            case "member_3_mp":
                if (partyMembers.size() > 3) {
                    Player member3 = partyMembers.get(3);
                    CharacterData member3Data = PlayerDataManager.getCharacterData(member3);
                    return String.valueOf(member3Data.getCURRENTMP()); // MP của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_3_max_mp":
                if (partyMembers.size() > 1) {
                    Player member3 = partyMembers.get(3);
                    CharacterData member3Data = PlayerDataManager.getCharacterData(member3);
                    return String.valueOf(member3Data.getMAXMP()); // Max MP của thành viên thứ nhất
                }
                return "Không có thành viên";
            case "member_3_class":
                if (partyMembers.size() > 3) {
                    Player member3 = partyMembers.get(3);
                    CharacterData member3Data = PlayerDataManager.getCharacterData(member3);
                    return String.valueOf(member3Data.getCLASS()); // Lớp của thành viên thứ ba
                }
                return "Không có thành viên";
            default:
                return null;
        }
    }
}
