package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class TuTinhQuangLao extends Skill {

    public TuTinhQuangLao(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites);
    }

    private final String name = super.getName();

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

    public void ThucHienSkill(Player caster) {

        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int level = playerData.getSkillLevel(name);
        double range = 10.0 + level;
        // Lấy target trong tầm nhìn của người chơi
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, range);
        int freezeTimeTicks = 20 * (1 + level); // Giả sử mỗi level tăng 1 giây trói
        int durationInSeconds = freezeTimeTicks / 20; // Chuyển đổi ticks -> giây

        if (target != null) {
            // Xác định level skill

            // Hiển thị ItemDisplay trên đầu target
            Buff troichan = new Buff("Trói Chân", "none", 0, durationInSeconds, Buff.BuffType.DEBUFF);
            troichan.apply(target);
            SkillManager.itemdisplaySkill(target,null, Material.PAPER, 2500, 2500, 1, 0, 0, 0, durationInSeconds);

        }

        deactivateSkill(caster);
    }


}
