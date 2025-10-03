package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class LuoiKiemBaoTap extends Skill {

    public LuoiKiemBaoTap(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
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
        deactivateSkill(caster);
        caster.swingMainHand();
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int distance = levelSkill * 3;

        double scale = (levelSkill == 1) ? 3 : (levelSkill == 2) ? 4 : (levelSkill == 3) ? 5 : (levelSkill == 4) ? 6 : (levelSkill == 5) ? 7 : (levelSkill == 6) ? 8 : (levelSkill == 7) ? 9 : 3;
        // Tạo danh sách để theo dõi các đối tượng đã bị gây sát thương
        Set<LivingEntity> damagedEntities = new HashSet<>();

        // Lấy vị trí ban đầu từ chân người chơi
        Location startLocation = caster.getLocation().clone(); // Lấy vị trí dưới chân người chơi
        startLocation.setY(startLocation.getY() + 3.0); // Tăng độ cao lên 3 block
        Vector direction = startLocation.getDirection().normalize(); // Hướng nhìn của người chơi

        // Tạo ItemDisplay với mô hình tùy chỉnh
        ItemStack paperitem = new ItemStack(Material.PAPER);
        ItemMeta meta = paperitem.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(181100); // CustomModelData cho mô hình
            paperitem.setItemMeta(meta);
        }

        ItemDisplay itemDisplay = (ItemDisplay) caster.getWorld().spawnEntity(startLocation, EntityType.ITEM_DISPLAY);
        itemDisplay.setItemStack(paperitem);
        itemDisplay.setCustomName(name);
        itemDisplay.setCustomNameVisible(false);

        // Tăng kích thước của ItemDisplay
        Transformation transformation = itemDisplay.getTransformation();
        Transformation newTransformation = new Transformation(
                transformation.getTranslation(),
                transformation.getLeftRotation(),
                new Vector3f((float) scale,(float) scale,(float) scale), // Tăng scale lên 6
                transformation.getRightRotation()
        );
        itemDisplay.setTransformation(newTransformation);

        // Di chuyển và xoay ItemDisplay
        new BukkitRunnable() {
            double distanceTravelled = 0;
            Location currentLocation = startLocation.clone(); // Bản sao vị trí hiện tại
            double angle = 0; // Góc xoay (bắt đầu từ 0)

            @Override
            public void run() {
                if (distanceTravelled >= distance) { // Dừng lại khi vượt quá 10 block
                    itemDisplay.remove(); // Xóa ItemDisplay
                    cancel(); // Dừng Runnable
                    return;
                }

                // Cập nhật vị trí di chuyển về phía trước
                currentLocation.add(direction.clone().multiply(0.5)); // Di chuyển mỗi tick
                itemDisplay.teleport(currentLocation);

                // Tạo hiệu ứng khói
                Location particleLocation = currentLocation.clone();
                particleLocation.setY(currentLocation.getY() - 2.0); // Giảm độ cao xuống 1 block

                currentLocation.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLocation, 5, 0.3, 0.0, 0.3, 0.01);
                currentLocation.getWorld().spawnParticle(Particle.CLOUD, particleLocation, 3, 0.5, 0.0, 0.5, 0.01);

                // Cập nhật góc quay mỗi tick
                angle += 10; // Tăng góc xoay mỗi tick (hoặc giảm nếu bạn muốn xoay ngược chiều)
                double radians = Math.toRadians(angle); // Chuyển đổi góc sang radian

                // Tạo Quaternionf để xoay quanh trục Y
                Quaternionf rotation = new Quaternionf().fromAxisAngleDeg(0, 1, 0, (float) angle); // Quay quanh trục Y

                // Cập nhật góc quay của ItemDisplay
                Transformation newRotation = new Transformation(
                        transformation.getTranslation(),
                        rotation, // Áp dụng Quaternionf
                        new Vector3f((float) scale,(float) scale,(float) scale),
                        transformation.getRightRotation()
                );
                itemDisplay.setTransformation(newRotation); // Áp dụng góc quay mới

                // Hất tung tất cả các LivingEntity trong phạm vi 3x3
                for (Entity entity : itemDisplay.getNearbyEntities(3, 3, 3)) {
                    if (entity instanceof LivingEntity && entity != caster) {
                        LivingEntity target = (LivingEntity) entity;

                        // Kiểm tra xem đối tượng đã bị gây sát thương chưa
                        if (damagedEntities.contains(target)) {
                            continue; // Nếu đã gây sát thương thì bỏ qua
                        }

                        if (target instanceof ArmorStand){
                            continue;
                        }

                        if (target instanceof Player) {
                            if (SkillManager.isTargetInParty(caster, target)) {
                                continue;
                            }
                            if (SkillManager.onPhanDmg((Player) target)) {
                                itemDisplay.remove();
                                cancel();
                                return;
                            }
                        }

                        // Gây sát thương
                        int finalDamage = DamageSystem.dealDamage(caster, target, damage, false, false, 1.6);

                        // Thêm đối tượng vào danh sách đã bị gây sát thương
                        damagedEntities.add(target);

                        // Hất tung mục tiêu
                        Vector knockback = new Vector(0, 0.9, 0); // Lực hất tung theo trục Y
                        target.setVelocity(knockback);
                    }
                }

                distanceTravelled += 0.5; // Tăng khoảng cách đã đi
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick
    }

}