package king.rpgtest.Class.PhapSuNguyenTo.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ChuyenTamToanPhan extends Skill {

    public ChuyenTamToanPhan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }
    private final String name = super.getName();

    @Override
    public void use(Player caster){
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);
        int timeBuff = 60;
        int timecast =
                (levelSkill == 1) ? 20 :
                        (levelSkill == 2) ? 18 :
                                (levelSkill == 3 ) ? 16 :
                                        (levelSkill == 4) ? 14 :
                                                (levelSkill == 5) ? 12:
                                                        (levelSkill == 6) ? 10:
                                                                (levelSkill == 7) ? 8:
                                                                        (levelSkill == 8) ? 6:
                                                                                (levelSkill == 9) ? 4:20;
        caster.sendMessage("skill ten la " + getName());
        //Sao khi buff duy trì 60s, kĩ năng tiếp theo sử dụng sẽ bỏ qua cast, sau khi sử dụng sẽ mất buff.
        SkillManager.castSpell(caster, Material.PAPER, 191210, 1, 0, 0, 0, timecast);
        new BukkitRunnable(){
            @Override
            public void run() {
                deactivateSkill(caster);
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    cancel();
                    return;
                }

                if (Buff.hasBuff(caster, getName())) {
                    caster.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
                    return;
                }

                Buff newBuff = new Buff(name, "Bỏ qua cast", 0, timeBuff, Buff.BuffType.BUFF);
                newBuff.apply(caster);

            }
        }.runTaskLater(Main.getPlugin(), timecast * 20L);
    }
}
