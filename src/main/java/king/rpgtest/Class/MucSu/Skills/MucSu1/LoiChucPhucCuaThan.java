package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.HealParticles;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class LoiChucPhucCuaThan extends Skill {
    public LoiChucPhucCuaThan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();
    private int MANA_RESTORE_PERCENTAGE; // Tỉ lệ hồi mana
    private int timeCast;
    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(player);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);
        switch(levelSkill){
            case 1: timeCast = 19; break;
            case 2: timeCast = 15; break;
            case 3: timeCast = 10; break;
            default: timeCast = 19; break;
        }

        PlayerDataManager.sendCountdownTitle(player, timeCast);

        switch (levelSkill){
            case 1: MANA_RESTORE_PERCENTAGE = 5; break;
            case 2: MANA_RESTORE_PERCENTAGE = 15; break;
            case 3: MANA_RESTORE_PERCENTAGE = 29; break;
            default: MANA_RESTORE_PERCENTAGE = 5; break;
        }
        // Đặt thời gian chờ (3 giây) trước khi thực hiện hành động
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi niệm chú xong
                // Lấy danh sách các thành viên trong đội của người chơi
                List<Player> partyMembers = PartyManager.getPartyMembers(player);

                if (partyMembers != null) {
                    // Duyệt qua tất cả người chơi trong đội và hồi mana cho họ
                    for (Player member : partyMembers) {
                        restoreMana(player, member, MANA_RESTORE_PERCENTAGE);
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), timeCast * 20L); // 60 ticks = 3 giây
    }

    private void restoreMana(Player player, Player member, int percentage) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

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
