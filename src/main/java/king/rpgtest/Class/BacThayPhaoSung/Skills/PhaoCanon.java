package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Class.BacThayPhaoSung.BacThayPhaoSungListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.List;

public class PhaoCanon extends Skill {
    public PhaoCanon(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    String name = super.getName();
    int damage = super.getDamage();
    @Override
    public void use(Player caster) {
        long timecast = 5000;
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player player) {
        // Tạo ItemDisplay
        ItemStack displayItem = createCustomItem(Material.FIREWORK_STAR, 151519);
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(displayItem);

        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(2.0);  // Hướng di chuyển của item
        final int maxDistance = 15;  // Tối đa 15m

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int skillLevel = playerData.getSkillLevel(name);

        new BukkitRunnable() {
            double distanceTravelled = 0;

            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    deactivateSkill(player);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                if (!itemDisplay.isValid() || player.isDead()) {
                    deactivateSkill(player);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Di chuyển itemDisplay theo hướng
                moveItem(itemDisplay, direction);
                distanceTravelled += direction.length();

                // Tạo particles theo itemDisplay
                spawnVerticalCircleParticles(itemDisplay.getLocation(), player);

                // Kiểm tra va chạm với LivingEntity dựa trên khoảng cách
                LivingEntity target = getCollidingEntity(itemDisplay, player);
                if (target != null) {
                    triggerExplosionEffect(player, target, skillLevel);
                    itemDisplay.remove();
                    deactivateSkill(player);
                    cancel();
                } else if (distanceTravelled >= maxDistance) {
                    itemDisplay.remove();
                    deactivateSkill(player);
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    // Hàm kiểm tra va chạm với LivingEntity
    private LivingEntity getCollidingEntity(ItemDisplay itemDisplay, Player caster) {
        List<Entity> nearbyEntities = itemDisplay.getNearbyEntities(0.5, 0.5, 0.5); // Bán kính kiểm tra nhỏ
        for (Entity entity : nearbyEntities) {
            if (entity instanceof LivingEntity && entity != caster) {
                return (LivingEntity) entity;
            }
        }
        return null;
    }

    private void spawnVerticalCircleParticles(Location location, Player player) {
        double angleIncrement = Math.PI / 8; // Độ chia của góc
        double radius = 0.5; // Bán kính vòng tròn

        Vector forwardDirection = location.getDirection().normalize(); // Hướng di chuyển của itemDisplay
        Vector upDirection = new Vector(0, 1, 0); // Hướng dọc
        Vector perpendicular = forwardDirection.clone().crossProduct(upDirection).normalize(); // Vuông góc với hướng và trục dọc

        if (perpendicular.length() == 0) {
            // Trường hợp hướng di chuyển trùng với trục Y (dọc), tạo vector vuông góc thủ công
            perpendicular = new Vector(1, 0, 0); // Vector mặc định
        }

        for (double angle = 0; angle < 2 * Math.PI; angle += angleIncrement) {
            // Tạo tọa độ hạt
            double x = perpendicular.getX() * Math.cos(angle) * radius;
            double y = Math.sin(angle) * radius; // Y là chiều thẳng đứng
            double z = perpendicular.getZ() * Math.cos(angle) * radius;

            // Spawn particle tại vị trí tính toán
            location.getWorld().spawnParticle(Particle.SPELL, location.clone().add(x, y, z), 0);
        }
    }


    private ItemStack createCustomItem(Material material, int customModelData) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(customModelData);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void triggerExplosionEffect(Player player, LivingEntity target, int skillLevel) {
        // Tạo particles Redstone màu đỏ
        Particle.DustOptions dustOptions = new Particle.DustOptions(BacThayPhaoSungListener.bacthayPhaosung_Color, 1); // Tạo particle REDSTONE với màu đỏ

        // Hiển thị particles xung quanh mục tiêu với hiệu ứng hình cầu
        new BukkitRunnable() {
            double scale = 1.0; // Bắt đầu với hình cầu lớn
            int modelScale = skillLevel + 1;
            double maxScale = skillLevel * 2.0; // Kích thước tối đa của hình cầu

            @Override
            public void run() {
                if (scale <= 0) {
                    // Bung vòng tròn ra sau khi hình cầu thu nhỏ hết cỡ
                    SkillManager.itemdisplaySkill(target, Material.PAPER, 2123, 2128, modelScale, 90,0,0,0);
                    explodeAroundTarget(player, target, skillLevel);
                    cancel();
                    return;
                }

                // Hiển thị particles hình cầu với bán kính giảm dần
                spawnSphereParticles(target.getLocation(), scale, dustOptions);

                scale -= 0.1; // Thu nhỏ hình cầu từ từ
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Chạy hiệu ứng thu nhỏ hình cầu
    }

    private void spawnSphereParticles(Location center, double radius, Particle.DustOptions dustOptions) {
        double angleIncrement = Math.PI / 5; // Điều chỉnh độ chia để tăng số lượng particles
        for (double phi = 0; phi < Math.PI; phi += angleIncrement) {
            for (double theta = 0; theta < 2 * Math.PI; theta += angleIncrement) {
                double x = radius * Math.sin(phi) * Math.cos(theta);
                double y = radius * Math.cos(phi);
                double z = radius * Math.sin(phi) * Math.sin(theta);
                center.getWorld().spawnParticle(Particle.REDSTONE, center.clone().add(x, y, z), 1, dustOptions);
            }
        }
    }

    private void explodeAroundTarget(Player player, LivingEntity target, int skillLevel) {

        double radius = skillLevel * 1.5; // Đường kính ảnh hưởng khi bùng nổ
        target.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, target.getLocation(), 1);
        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

        // Bung vòng tròn hạt particles ra xung quanh sau khi bùng nổ
        spawnExplosionCircle(target.getLocation(), radius);
        int finaldmg = SkillManager.tinhDmgSkill(player, damage, name, 1.7, target);
        PlayerDataManager.showHologram(target, "attack", finaldmg);
        target.damage(finaldmg);
        for (Entity nearbyEntity : target.getNearbyEntities(radius, radius, radius)) {
            if (nearbyEntity instanceof LivingEntity) {
                if (nearbyEntity instanceof Player && SkillManager.isTargetInParty(player, (LivingEntity) nearbyEntity)){
                    continue;
                }
                LivingEntity livingEntity = (LivingEntity) nearbyEntity;
                livingEntity.damage(5.0); // Sử dụng giá trị sát thương đúng
                livingEntity.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, target.getLocation(), 1);
                Vector knockback = livingEntity.getLocation().subtract(target.getLocation()).toVector().normalize().multiply(1.0);
                livingEntity.setVelocity(knockback); // Dùng biến livingEntity
            }
        }
    }


    private void spawnExplosionCircle(Location center, double maxRadius) {
        new BukkitRunnable() {
            double currentRadius = 0; // Bán kính ban đầu

            @Override
            public void run() {
                if (currentRadius >= maxRadius) {
                    cancel(); // Dừng khi bán kính đạt đến giá trị tối đa
                    return;
                }

                // Tăng bán kính nhanh hơn để bung nhanh ra
                currentRadius += 0.6; // Bung nhanh hơn, điều chỉnh giá trị để tốc độ nhanh hơn

                // Tạo particles theo vòng tròn, với chiều cao nâng lên giữa người target
                double yOffset = 1.0; // Điều chỉnh để vòng tròn xuất hiện cao hơn (giữa người target)
                double angleIncrement = Math.PI / 8; // Điều chỉnh số lượng particles
                for (double angle = 0; angle < 2 * Math.PI; angle += angleIncrement) {
                    double x = currentRadius * Math.cos(angle);
                    double z = currentRadius * Math.sin(angle);
                    center.getWorld().spawnParticle(Particle.REDSTONE, center.clone().add(x, yOffset, z), 1, new Particle.DustOptions(BacThayPhaoSungListener.bacthayPhaosung_Color, 1));
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy hàng loạt task theo thời gian
    }


    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }

}
