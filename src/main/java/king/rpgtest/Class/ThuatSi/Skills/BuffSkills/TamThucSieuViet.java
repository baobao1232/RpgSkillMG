package king.rpgtest.Class.ThuatSi.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class TamThucSieuViet extends Skill {

    public TamThucSieuViet(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }
    String name = super.getName();
    int timeBuff = 60;
    @Override
    public void use(Player caster){
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);
        caster.sendMessage("skill ten la " + getName());
        //Sao khi buff duy trì 60s, kĩ năng tiếp theo sử dụng sẽ bỏ qua cast, sau khi sử dụng sẽ mất buff.
        PlayerDataManager.sendCountdownTitle(caster, 5);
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
        }.runTaskLater(Main.getPlugin(), 100L);
    }
}
