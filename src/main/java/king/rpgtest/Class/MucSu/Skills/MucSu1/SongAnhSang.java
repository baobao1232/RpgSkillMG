package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class SongAnhSang extends Skill {
    public SongAnhSang(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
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

    private void ThucHienSkill(Player player){
        SkillManager.itemdisplaySkill(player,null, Material.PAPER, 2752, 2760, 2, 0, 0, 0, 0);
        // Tạo hiệu ứng swing cho người chơi
        player.swingMainHand();
        deactivateSkill(player);
        // Tìm kiếm mục tiêu trong tầm nhìn
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(player, 4); // 3 là range tầm nhìn (có thể thay đổi)
        int finaldmg = SkillManager.tinhDmgSkill(player, damage, name, 1.6, target);

        if (target != null) {
            // Kiểm tra nếu target không phải là player của mình
            if (target.equals(player)) return;

            if (target instanceof Player && SkillManager.isTargetInParty(player, target)){
                return;
            }

            // Gây sát thương cho đối tượng
            SkillManager.gaydmgSkill(player, target, finaldmg);
            // Tính toán knockback
            SkillManager.itemdisplaySkill(target,null, Material.PAPER, 2744, 2751 ,2 , 0,0 ,0 ,0);
            Vector entityDirection = target.getLocation().getDirection().normalize();
            Vector knockback = entityDirection.multiply(-1).setY(0).multiply(1.5); // Hất ngược 1.5 block về phía sau của entity
            target.setVelocity(target.getVelocity().add(knockback));
        }
    }

}
