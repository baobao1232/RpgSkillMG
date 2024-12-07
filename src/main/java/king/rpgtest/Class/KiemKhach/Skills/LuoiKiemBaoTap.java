package king.rpgtest.Class.KiemKhach.Skills;

import io.lumine.mythic.bukkit.utils.particles.Particles;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public class LuoiKiemBaoTap extends Skill {

    public LuoiKiemBaoTap(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
    }

    private final String name = super.getName();
    private final int damage = super.getDamage();

    @Override
    public void use(Player caster) {
        if(!canActiveSkill(caster)){
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);

        kickhoat(caster);
    }

    private void kickhoat(Player caster) {
//        // Lấy hướng mà người chơi đang nhìn
//        Vector direction = caster.getLocation().getDirection().normalize();
//
//        // Lấy danh sách party members
//        List<Player> partyMembers = PartyManager.getPartyMembers(caster);
//
//        // Tạo ItemDisplay làm lốc xoáy
//        Location startLocation = caster.getLocation();
//        ItemDisplay tornadoDisplay = (ItemDisplay) startLocation.getWorld().spawn(startLocation, ItemDisplay.class);
//
//        // Thiết lập vật phẩm cho ItemDisplay
//        ItemStack paperItem = new ItemStack(Material.PAPER);
//        ItemMeta meta = paperItem.getItemMeta();
//        if (meta != null) {
//            meta.setCustomModelData(181100); // Gán model data
//            paperItem.setItemMeta(meta);
//        }
//        tornadoDisplay.setItemStack(paperItem);
//
//        // Cấu hình cho ItemDisplay
//        tornadoDisplay.setPersistent(false); // Không lưu lại trong thế giới
//        tornadoDisplay.setGravity(false);   // Vô hiệu hóa trọng lực
//        tornadoDisplay.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(1, 1, 1), new Quaternionf())); // Xoay và kích thước bình thường
//
//        // Khởi chạy một task định kỳ để di chuyển ItemDisplay
//        new BukkitRunnable() {
//            int distanceTraveled = 0; // Đếm số block đã di chuyển
//
//            @Override
//            public void run() {
//                if (distanceTraveled >= 6) { // Dừng lại sau khi đi được 6 blocks
//                    tornadoDisplay.remove(); // Xóa ItemDisplay
//                    this.cancel();
//                    return;
//                }
//
//                // Vị trí hiện tại của lốc xoáy, di chuyển dần về phía trước
//                Location tornadoLocation = startLocation.add(direction.clone().multiply(distanceTraveled));
//                tornadoDisplay.teleport(tornadoLocation); // Di chuyển ItemDisplay
//                caster.swingMainHand();
//
//                // Xử lý các thực thể xung quanh
//                double radius = 1.5;
//                for (Entity entity : tornadoLocation.getWorld().getNearbyEntities(tornadoLocation, radius, radius, radius)) {
//                    if (entity instanceof LivingEntity) {
//                        LivingEntity livingEntity = (LivingEntity) entity;
//                        int finaldmg = SkillManager.tinhDmgSkill(caster, damage, name, 1.6, livingEntity);
//
//                        if (livingEntity instanceof Player && SkillManager.onPhanDmg((Player) livingEntity)) {
//                            int dmgphan = SkillManager.calculateReflectedDamage(finaldmg);
//                            caster.damage(dmgphan);
//                            PlayerDataManager.showHologram(caster, "attack", dmgphan);
//                            continue;
//                        }
//
//                        // Kiểm tra nếu thực thể không phải là party member
//                        if (!(livingEntity instanceof Player) || !partyMembers.contains((Player) livingEntity)) {
//                            // Gây sát thương cho thực thể
//                            SkillManager.gaydmgSkill(caster, livingEntity, finaldmg);
//
//                            // Hất tung thực thể lên cao 3m
//                            Vector knockback = livingEntity.getVelocity().setY(1.0); // Hất lên cao
//                            livingEntity.setVelocity(knockback);
//                        }
//                    }
//                }
//
//                distanceTraveled++; // Di chuyển lốc xoáy thêm 1 block về phía trước
//            }
//        }.runTaskTimer(Main.getPlugin(), 0, 2); // Chạy mỗi 2 ticks (0.1 giây)
//
//        deactivateSkill(caster);
    }

}
