package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.CastManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.VongTronBungRa;
import org.bukkit.ChatColor;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class BongLua extends Skill {

    public BongLua(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }


    private final String name = super.getName();
    @Override
    public void use(Player caster) {
        // Lấy chuỗi yêu cầu từ getCast() để so sánh
        String requiredCast = getCast();

        // Gọi phương thức để bắt đầu hành động này
        startCasting(caster, requiredCast);
    }

    private void startCasting(Player caster, String requiredCast) {
        // Gửi thông báo cho người chơi
        caster.sendMessage("Bạn có thể nhập chuỗi cast ngay lập tức để kích hoạt sự kiện.");
        CastManager.setCastingStatus(caster.getName(), true);

        // Lưu thời gian bắt đầu để kiểm tra timeout
        long startTime = System.currentTimeMillis();

        // Thời gian giới hạn để huỷ sự kiện sau 5 giây
        long timeout = 5000; // 5000 milliseconds = 5 seconds

        // Kiểm tra mỗi tick (mỗi 1/20 giây)
        new BukkitRunnable() {
            @Override
            public void run() {
                // Kiểm tra thời gian hết hạn
                if (System.currentTimeMillis() - startTime > timeout) {
                    // Nếu hết 5 giây, huỷ sự kiện và thông báo
                    caster.sendMessage("Sự kiện bị huỷ vì quá thời gian!");
                    CastManager.clearCastEvent(caster.getName());
                    cancel(); // Dừng kiểm tra sau khi huỷ sự kiện
                    return; // Thoát khỏi Runnable
                }

                // Kiểm tra nếu chuỗi đã đúng ngay lập tức
                if (CastManager.checkCast(caster.getName(), requiredCast)) {
                    // Nếu chuỗi đúng, thực hiện effect skill và thông báo
                    doSkillEffect(caster);
                    caster.sendMessage("Sự kiện thành công!");

                    // Xóa chuỗi cast đã lưu để chuẩn bị cho hành động tiếp theo
                    CastManager.clearCastEvent(caster.getName());
                    cancel(); // Dừng kiểm tra sau khi sự kiện thành công
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Kiểm tra mỗi tick (20 ticks = 1 giây)
    }

    public void doSkillEffect(Player caster){
        caster.sendMessage("Skill activated!");
    }



//    public void use(Player caster) {
//        String requiredCast = getCast();
//
//        if (!canActiveSkill(caster)) {
//            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
//            return;
//        }
//
//
//        // Thực hiện logic kỹ năng ngay lập tức
//        double radius = 5.0; // Bán kính của kỹ năng
//        int duration = 5 * 20; // Thời gian hiệu ứng (5 giây)
//
//        // Thực hiện hiệu ứng kỹ năng
//        VongTronBungRa.VongTronBungRa(caster, radius, 0.5, 150, 56, 44, 45, 0);
//        Buff BongLuaDeBuff = new Buff(name, "None", 0, duration, Buff.BuffType.DEBUFF);
//
//        for (Entity entity : caster.getWorld().getNearbyEntities(caster.getLocation(), radius, radius, radius)) {
//            if (entity instanceof LivingEntity && entity != caster) { // Kiểm tra xem entity có phải là LivingEntity và không phải là caster
//                LivingEntity livingEntity = (LivingEntity) entity;
//
//                // Áp dụng hiệu ứng Slow
//                BongLuaDeBuff.apply(livingEntity);
//                livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, duration, 3));
//
//                // Áp dụng hiệu ứng Lửa Thiêu Đốt
//                new BukkitRunnable() {
//                    int burnTime = duration / 20; // Tổng số lần thiêu đốt
//                    int count = 0;
//
//                    @Override
//                    public void run() {
//                        if (count >= burnTime || livingEntity.isDead()) {
//                            if (livingEntity instanceof Player) {
//                                BongLuaDeBuff.remove((Player) livingEntity); // Chỉ áp dụng cho Player
//                            }
//                            cancel();
//                            return;
//                        }
//
//                        livingEntity.setFireTicks(20); // Đốt lửa trong 1 giây
//                        livingEntity.getWorld().spawnParticle(Particle.SMOKE_NORMAL, entity.getLocation(), 5, 0.2, 0.5, 0.2, 0.01);
//                        count++;
//                    }
//                }.runTaskTimer(Main.getPlugin(), 0, 20); // Gọi mỗi giây
//            }
//        }
//        deactivateSkill(caster); // Hủy kích hoạt kỹ năng khi hoàn tất
//    }

}
