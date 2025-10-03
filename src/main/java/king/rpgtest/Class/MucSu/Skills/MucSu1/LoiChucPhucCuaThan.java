package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.HealParticles;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Map;

public class LoiChucPhucCuaThan extends Skill {
    public LoiChucPhucCuaThan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();
    private int MANA_RESTORE_PERCENTAGE; // Tỉ lệ hồi mana
    @Override
    public void use(Player caster) {
        long timecast = 5000;
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                this,
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player player){
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);
        switch (levelSkill){
            case 1: MANA_RESTORE_PERCENTAGE = 5; break;
            case 2: MANA_RESTORE_PERCENTAGE = 15; break;
            case 3: MANA_RESTORE_PERCENTAGE = 29; break;
            default: MANA_RESTORE_PERCENTAGE = 5; break;
        }

        // Lấy danh sách các thành viên trong đội của người chơi
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        if (partyMembers != null) {
            // Duyệt qua tất cả người chơi trong đội và hồi mana cho họ
            for (Player member : partyMembers) {
                restoreMana(player, member, MANA_RESTORE_PERCENTAGE);
            }
        }
        deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi niệm chú xong
    }

    private void restoreMana(Player player, Player member, int percentage) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        if (playerData == null){
            return;
        }

        int currentMP = playerData.getCURRENTMP();
        int maxMP = playerData.getMAXMP();

        int restoreAmount = (maxMP * percentage) / 100;

        int newMP = Math.min(currentMP + restoreAmount, maxMP); // Đảm bảo không vượt quá max mana
        playerData.setCURRENTMP(newMP);
        HealParticles.createHealParticles(member);
        PlayerDataManager.showHologram(member, "mp", newMP);

    }
}
