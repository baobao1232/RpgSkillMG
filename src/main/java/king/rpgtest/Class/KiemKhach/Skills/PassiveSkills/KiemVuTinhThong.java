package king.rpgtest.Class.KiemKhach.Skills.PassiveSkills;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.entity.Player;

public class KiemVuTinhThong extends Skill {

    public KiemVuTinhThong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }
    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    @Override
    public void use(Player caster) {

    }

    public void applyPassiveKiemVuTinhThong(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int currentLevel = playerData.getSkillLevel(name);

        // Tổng điểm STR cần thêm
        int totalAdditionalSTR = 0;

        // Tính tổng điểm STR từ tất cả các cấp độ đã đạt được
        for (int level = 1; level <= currentLevel; level++) {
            switch (level) {
                case 1:
                    totalAdditionalSTR += 3;
                    break;
                case 2:
                    totalAdditionalSTR += 5;
                    break;
                case 3:
                    totalAdditionalSTR += 7;
                    break;
                case 4:
                    totalAdditionalSTR += 9;
                    break;
                case 5:
                    totalAdditionalSTR += 15;
                    break;
                default:
                    break;
            }
        }

        // Cập nhật điểm STR cho người chơi
        PlayerDataManager.modifyStat(player.getUniqueId(), "STR", totalAdditionalSTR, true);
    }

}
