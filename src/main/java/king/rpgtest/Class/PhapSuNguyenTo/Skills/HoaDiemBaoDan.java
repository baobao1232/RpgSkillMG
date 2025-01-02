package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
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

public class HoaDiemBaoDan extends Skill {

    public HoaDiemBaoDan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();
    private final int damage = super.getDamage();

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            return;
        }
        activateSkill(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);

        int timecast = (levelSkill == 1) ? 15 : (levelSkill == 2) ? 10 : (levelSkill == 3) ? 7 : (levelSkill == 4) ? 5 : (levelSkill == 5) ? 3 : 15;
        SkillManager.castSpell(caster, Material.PAPER, 191210, 1, 0, 0, 0, timecast);

        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);

                Location startLocation = caster.getEyeLocation();
                Vector direction = startLocation.getDirection().normalize();
                caster.swingMainHand();
                // Tạo một ItemDisplay
                ItemStack paperitem = new ItemStack(Material.PAPER);
                ItemMeta meta = paperitem.getItemMeta();
                if (meta != null) {
                    meta.setCustomModelData(191611);
                    paperitem.setItemMeta(meta);
                }

                ItemDisplay itemDisplay = (ItemDisplay) caster.getWorld().spawnEntity(startLocation, EntityType.ITEM_DISPLAY);
                itemDisplay.setItemStack(paperitem);
                itemDisplay.setCustomName(name);
                itemDisplay.setCustomNameVisible(false);

                Transformation transformation = itemDisplay.getTransformation();
                Quaternionf rotation = new Quaternionf().rotateX(0).mul(new Quaternionf().rotateY(0)).mul(new Quaternionf().rotateZ(0));
                Transformation newTransformation = new Transformation(
                        transformation.getTranslation(),
                        rotation,
                        new Vector3f((float) 2.3, (float) 2.3, (float) 2.3), // Scale tùy chỉnh
                        transformation.getRightRotation()
                );
                itemDisplay.setTransformation(newTransformation);

                // Di chuyển item
                new BukkitRunnable() {
                    int ticks = 0;
                    final double maxDistance = 10.0; // Tối đa 10 mét
                    Location currentLocation = startLocation.clone();

                    @Override
                    public void run() {
                        if (currentLocation.distance(startLocation) >= maxDistance) { // Nếu vượt quá 10 mét
                            itemDisplay.remove();
                            cancel();
                            return;
                        }

                        // Di chuyển mỗi tick
                        Vector directionClone = direction.clone().multiply(0.5); // 0.5 block mỗi tick
                        currentLocation.add(directionClone);
                        itemDisplay.teleport(currentLocation);

                        // Kiểm tra va chạm với Block
                        if (!currentLocation.getBlock().isPassable()) { // Nếu va chạm với block không thể đi qua
                            spawnExplosionEffect(currentLocation); // Hiệu ứng nổ
                            itemDisplay.remove(); // Xóa ItemDisplay
                            cancel(); // Dừng BukkitRunnable
                            return;
                        }

                        // Kiểm tra va chạm với LivingEntity
                        for (LivingEntity entity : itemDisplay.getNearbyEntities(0.5, 0.5, 0.5).stream()
                                .filter(e -> e instanceof LivingEntity)
                                .map(e -> (LivingEntity) e)
                                .toList()) {
                            int finaldmg = SkillManager.tinhDmgSkill(caster, damage, name, 1.4, (LivingEntity) entity);
                            if (entity != caster) { // Không va chạm chính người bắn
                                // Gây sát thương cho entity
                                SkillManager.gaydmgSkill(caster, entity, finaldmg);

                                // Tính toán knockback: Đẩy entity ngược về hướng của caster
                                Vector knockbackDirection = entity.getLocation().toVector().subtract(startLocation.toVector()).normalize(); // Tính vector ngược lại
                                knockbackDirection.multiply(1.0); // Nhân với một hệ số để điều chỉnh mức độ đẩy
                                entity.setVelocity(knockbackDirection); // Áp dụng lực đẩy lên entity

                                // Tạo hiệu ứng nổ tại vị trí entity
                                spawnExplosionEffect(entity.getLocation());

                                // Xóa ItemDisplay và dừng Runnable
                                itemDisplay.remove();
                                cancel(); // Dừng BukkitRunnable
                                return;
                            }
                        }
                        ticks++;
                    }

                }.runTaskTimer(Main.getPlugin(), 0L, 1L);
            }
        }.runTaskLater(Main.getPlugin(), timecast * 20L);
    }

    private void spawnExplosionEffect(Location location) {
        World world = location.getWorld();
        if (world != null) {
            Location locationA = location.clone().add(0,0,0);
            world.spawnParticle(Particle.EXPLOSION_LARGE, locationA, 1, 0, 0, 0, 0);
            world.playSound(locationA, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
        }
    }
}
