package king.rpgtest.Class.KiSi.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class TinhNhuNuocDong extends Skill {

    public TinhNhuNuocDong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);

        // Kích hoạt buff không nhận debuff
        Buff noDebuffBuff = new Buff("Tĩnh Như Nước Đọng", "None", 0, 10, Buff.BuffType.BUFF);
        noDebuffBuff.apply(caster);

        // Thông báo cho người chơi
        caster.sendMessage("Bạn đã kích hoạt Tinh Nhu Nuoc Dong! Trong vòng 10 giây, bạn sẽ không nhận bất kỳ debuff nào.");
        deactivateSkill(caster);
        // Tự động xóa buff sau 10 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                noDebuffBuff.remove(caster);
                caster.sendMessage("Buff Tinh Nhu Nuoc Dong đã hết hiệu lực.");
            }
        }.runTaskLater(Main.getPlugin(), 200L); // 200 ticks = 10 giây
    }
}
