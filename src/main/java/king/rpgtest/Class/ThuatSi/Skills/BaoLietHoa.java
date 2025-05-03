package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Class.ThuatSi.ThuatSiListener;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BaoLietHoa extends Skill {

    public BaoLietHoa(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites);
    }

    private final String name = super.getName();
    private final int damage = super.getDamage();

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
        int levelSkill = playerData.getSkillLevel(name);
        int radius = levelSkill + 1;
        int scale = (levelSkill == 1) ? 1 : (levelSkill == 3 ) ? 2 : (levelSkill == 5) ? 3 : (levelSkill == 8) ? 4 : 1;

        Particle.DustOptions dustOptions = new Particle.DustOptions(ThuatSiListener.thuatsi_Color, 1.0F); // Màu đỏ với kích thước 1.0

        Location eyeLoc = caster.getEyeLocation(); // cao hơn chân
        Vector direction = eyeLoc.getDirection().normalize().multiply(2.0);
        Location spawnLocation = eyeLoc.add(direction);

        SkillManager.itemdisplaySkill(caster,spawnLocation, Material.PAPER, 2726, 2731, scale, 90,0,0,0);

        // Gây sát thương cho các LivingEntity trong khu vực
        for (Entity entity : caster.getWorld().getNearbyEntities(spawnLocation, radius, radius, radius)) {
            if (entity instanceof LivingEntity && entity != caster) { // Kiểm tra xem entity có phải là LivingEntity và không phải là caster

                if (entity instanceof ArmorStand) continue;
                if (entity.getType() == EntityType.ITEM_DISPLAY) continue;
                LivingEntity livingEntity = (LivingEntity) entity;

                if (SkillManager.isTargetInParty(caster, livingEntity)) continue;

                DamageSystem.dealDamage(caster, livingEntity, damage, true, false, 1.4);

            }
        }
        deactivateSkill(caster);
    }
}
