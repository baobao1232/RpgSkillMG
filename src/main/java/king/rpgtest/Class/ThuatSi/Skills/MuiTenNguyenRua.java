package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class MuiTenNguyenRua extends Skill {

    public MuiTenNguyenRua(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();
    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)){
            return;
        }

        activateSkill(caster);
        int duration = 5;
        // Tạo một ItemStack để bắn ra
        ItemStack itemStack = new ItemStack(Material.PAPER); // Chọn loại item bạn muốn

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = caster.getWorld().spawn(caster.getEyeLocation(), ItemDisplay.class);
        itemDisplay.setItemStack(itemStack);

        Vector direction = caster.getEyeLocation().getDirection().normalize().multiply(1.5);
        Buff MuiTenNguyenRua = new Buff(name, "None", 0, duration, Buff.BuffType.DEBUFF);
        new BukkitRunnable() {
            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    deactivateSkill(caster);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Kiểm tra khoảng cách
                if (!itemDisplay.isValid()) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                itemDisplay.setVelocity(direction);
                itemDisplay.teleport(itemDisplay.getLocation().add(direction));

                if (itemDisplay.getLocation().distance(caster.getLocation()) > 10) {
                    itemDisplay.remove(); // Xóa itemDisplay nếu bay xa hơn 10m
                    cancel(); // Hủy runnable
                    return;
                }

                // Kiểm tra va chạm với LivingEntity
                for (Entity entity : caster.getWorld().getNearbyEntities(itemDisplay.getLocation(), 10, 10, 10)) {
                    if (entity instanceof LivingEntity) { // Kiểm tra xem entity có phải là LivingEntity không
                        if (itemDisplay.getLocation().distance(entity.getLocation()) <= 1) { // Kiểm tra khoảng cách
                            applyNegativeEffects((LivingEntity) entity, duration); // Ép kiểu
                            MuiTenNguyenRua.apply((LivingEntity) entity);
                            itemDisplay.remove(); // Xóa itemDisplay
                            cancel(); // Hủy runnable
                            return;
                        }
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick
    }

    private void applyNegativeEffects(LivingEntity target, int duration) {
        // Thêm hiệu ứng tiêu cực cho mục tiêu
        target.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, duration * 20, 2)); // Giảm no
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, duration * 20, 2)); // Slow
        target.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, duration * 20, 2)); // Chóng mặt
    }
}
