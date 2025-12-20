package king.rpgtest.Class.TrieuHoiSu.Skills;

import io.lumine.mythic.api.exceptions.InvalidMobTypeException;
import io.lumine.mythic.bukkit.MythicBukkit;
import king.rpgtest.Class.TrieuHoiSu.PetManager;
import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.util.Map;

public class TrieuHoiGriffin extends Skill {

    public TrieuHoiGriffin(String name, int levelreq, int damage, int cooldown, int mana,
                           String getClassPermission, int level, int maxlevel, int modelId,
                           String cast, Map<String, Integer> prerequisites, String sound) {

        super(name, levelreq, damage, cooldown, mana, getClassPermission,
                level, maxlevel, modelId, cast, prerequisites, sound);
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
        String mobId = "horse_1";
        Location loc = caster.getLocation().add(
                caster.getLocation().getDirection().normalize().multiply(2)
        );

        Entity ent;
        try {
            // PHIÊN BẢN CỦA BẠN TRẢ VỀ ENTITY
            ent = MythicBukkit.inst().getAPIHelper().spawnMythicMob(mobId, loc);
        } catch (InvalidMobTypeException e) {
            caster.sendMessage("§cMythicMobs: Mob '" + mobId + "' không tồn tại!");
            return;
        }

        if (ent == null) {
            caster.sendMessage("§cSpawn MythicMob thất bại!");
            return;
        }

        if (!(ent instanceof LivingEntity pet)) {
            caster.sendMessage("§cMob spawn không phải LivingEntity!");
            return;
        }

        // SETUP PET
        pet.setCustomName("§eTriệu Hồi Thú của " + caster.getName());
        pet.setCustomNameVisible(true);

        pet.getPersistentDataContainer().set(
                new NamespacedKey(Main.getPlugin(), "pet_type"),
                PersistentDataType.STRING,
                "TRIEUHOI_PET"
        );

        PetManager.addPet(caster, pet);

        caster.sendMessage("§aBạn đã triệu hồi pet MythicMobs: §e" + mobId);
    }


}
