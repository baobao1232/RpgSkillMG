package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.ChemKiemNguocLen;
import org.bukkit.*;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class XienLien extends Skill {
    public XienLien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }
    private final int damage = super.getDamage();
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

    private void ThucHienSkill(Player caster){
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelskill = playerData.getSkillLevel(name);
        int baseDamage = damage + levelskill * 3;
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, 2);
        caster.swingMainHand();
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 100, -45, 0, 0);
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 2, 100, -45, 0, 0);
        if(target != null){

            caster.swingMainHand();
            target.getWorld().spawnParticle(Particle.SMOKE_LARGE, target.getLocation(), 20, 0.5, 0.5, 0.5, 0.1);
            // Kiểm tra nếu target là Player và nằm trong cùng party thì không thực hiện kỹ năng

            int finalDamage = DamageSystem.dealDamage(caster, target, damage, false, false, 1.3);

            caster.sendMessage("Caster la: " + caster.getName());
            caster.sendMessage("Target la: " + target.getName());
            //target.setVelocity(target.getVelocity().setY(0.9));
        }
        deactivateSkill(caster);
    }

}
