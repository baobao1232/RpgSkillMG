package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.*;

public class ThienHoaLoanTien extends Skill {

    public ThienHoaLoanTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    String name = super.getName();
    int damage = super.getDamage();
    private final Set<UUID> affectedEntities = new HashSet<>(); // Lưu trữ các thực thể bị ảnh hưởng gần đây
    private final long cooldownTime = 20L; // Thời gian chờ trước khi một thực thể có thể bị ảnh hưởng lại (1 giây)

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

        // Tạo ArmorStand cách người chơi 5m và ở độ cao 5m
        Location spawnLocation = caster.getLocation().add(caster.getLocation().getDirection().multiply(5)).add(0, 5, 0);
        ArmorStand armorStand = spawnArmorStand(spawnLocation);
        launchArmorStand(armorStand, caster);  // ArmorStand nhảy lên

        // Hiển thị vòng tròn particles liên tục khi ArmorStand tồn tại
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!armorStand.isValid()) { // Hủy task nếu ArmorStand bị xóa
                    cancel();
                    return;
                }
                displayDamageRadius(armorStand.getLocation(), 5);  // Vòng tròn với bán kính 5 block
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 5L); // Hiển thị mỗi 5 tick

        // Theo dõi ArmorStand và bắt đầu mưa đạn 3 giây sau khi nó chạm đất
        monitorArmorStand(armorStand, caster);
    }

    private ArmorStand spawnArmorStand(Location location) {
        World world = location.getWorld();
        ArmorStand armorStand = (ArmorStand) world.spawnEntity(location, EntityType.ARMOR_STAND);
        armorStand.setVisible(false);
        armorStand.setGravity(true); // Bật trọng lực ngay từ đầu
        armorStand.setInvulnerable(true);

        // Đặt item giấy với CustomModelData
        ItemStack paper = new ItemStack(Material.PAPER);
        ItemMeta meta = paper.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(181001); // CustomModelData cho giấy
            paper.setItemMeta(meta);
        }
        armorStand.getEquipment().setHelmet(paper); // Đặt item lên đầu ArmorStand
        return armorStand;
    }

    private void launchArmorStand(ArmorStand armorStand, Player caster) {
        // Tính vị trí 5m phía trước người chơi
        Location playerLocation = caster.getLocation();
        Location targetLocation = playerLocation.add(playerLocation.getDirection().normalize().multiply(5));

        // Quăng ArmorStand lên cao với một vận tốc hướng lên
        Vector upwardVelocity = new Vector(0, 5, 0); // Tăng độ cao lên 5m
        armorStand.setVelocity(upwardVelocity);

        // Phát âm thanh ném
        armorStand.getWorld().playSound(armorStand.getLocation(), Sound.ENTITY_SLIME_JUMP, 1.0f, 1.0f);
    }

    private void monitorArmorStand(ArmorStand armorStand, Player caster) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (armorStand.isOnGround()) { // Kiểm tra xem ArmorStand đã chạm đất chưa
                    armorStand.getWorld().playSound(armorStand.getLocation(), Sound.BLOCK_ANVIL_LAND, 1.0f, 1.0f); // Âm thanh đáp đất

                    // Sau khi đáp đất 3 giây, bắt đầu mưa đạn
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            deactivateSkill(caster);
                            rainBullets(caster, armorStand);  // Triệu hồi mưa đạn
                        }
                    }.runTaskLater(Main.getPlugin(), 60L); // 3 giây sau khi ArmorStand đáp đất

                    cancel(); // Dừng theo dõi khi ArmorStand chạm đất
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Kiểm tra mỗi tick (1 tick = 1/20 giây)
    }

    private void rainBullets(Player caster, ArmorStand armorStand) {
        Location center = armorStand.getLocation().clone().add(0, 10, 0); // Bắt đầu mưa đạn từ 10m
        List<ItemDisplay> bullets = new ArrayList<>();

        // Task thả đạn liên tục trong 5 giây
        new BukkitRunnable() {
            int bulletCount = 0;

            @Override
            public void run() {
                if (bulletCount >= 50 || !armorStand.isValid()) { // Hủy nếu đạt giới hạn hoặc ArmorStand bị xóa
                    cancel();
                    cleanup(armorStand, bullets);  // Xóa đạn và ArmorStand
                    return;
                }

                // Tạo viên đạn mới và thêm vào danh sách
                Location dropLocation = center.clone().add(randomOffset(5), 0, randomOffset(5));
                ItemDisplay bullet = spawnBullet(dropLocation);
                bullets.add(bullet);

                // Di chuyển viên đạn xuống và gây sát thương nếu cần
                moveAndDamageBullet(bullet, caster, 5, armorStand);

                bulletCount++; // Tăng số lượng đạn đã rơi
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Cứ mỗi 2 tick lại thả 1 viên đạn
    }

    private ItemDisplay spawnBullet(Location location) {
        ItemStack itemStack = new ItemStack(Material.PAPER); // Tạo item
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(90106); // CustomModelData cho đạn
            itemStack.setItemMeta(meta);
        }

        ItemDisplay bullet = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        bullet.setItemStack(itemStack); // Đặt item cho ItemDisplay

        // Thêm xoay ItemDisplay theo XYZ
        EulerAngle rotation = new EulerAngle(Math.toRadians(0), Math.toRadians(90), Math.toRadians(0));
        bullet.setRotation((float) Math.toDegrees(rotation.getX()), (float) Math.toDegrees(rotation.getY()));

        return bullet;
    }

    private void moveAndDamageBullet(ItemDisplay bullet, Player caster, int radius, ArmorStand armorstand) {
        new BukkitRunnable() {
            Vector previousVelocity = new Vector(0, -0.9, 0); // Hướng di chuyển ban đầu

            @Override
            public void run() {
                if (!bullet.isValid()) {
                    cancel();
                    return;
                }

                // Di chuyển đạn xuống mỗi tick
                Location loc = bullet.getLocation();
                loc.add(previousVelocity);
                bullet.teleport(loc);

                // Kiểm tra va chạm với tất cả LivingEntity trong bán kính
                List<Entity> nearbyEntities = bullet.getNearbyEntities(radius, radius, radius);
                for (Entity entity : nearbyEntities) {
                    if (entity instanceof LivingEntity target && !target.equals(caster) && !target.equals(armorstand)) {

                        if (target instanceof ArmorStand) continue;
                        if (target instanceof Player && SkillManager.isTargetInParty(caster, target)) continue;

                        // Kiểm tra xem thực thể có trong danh sách bị ảnh hưởng gần đây không
                        if (!affectedEntities.contains(target.getUniqueId())) {
                            int finaldmg = SkillManager.tinhDmgSkill(caster, damage, name, 2.0, target);
                            PlayerDataManager.showHologram(target, "attack", finaldmg);
                            target.damage(finaldmg);

                            affectedEntities.add(target.getUniqueId());
                            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> affectedEntities.remove(target.getUniqueId()), cooldownTime);
                        }
                    }
                }

                // Kiểm tra va chạm với khối
                Block block = loc.getBlock();
                if (!block.getType().isAir()) {
                    // Lùi viên đạn lại một chút để không bị mắc kẹt trong block
                    loc.subtract(previousVelocity.clone().normalize().multiply(0.3));

                    // Hiển thị hiệu ứng vụ nổ
                    SkillManager.itemdisplaySkill(caster, loc, Material.PAPER, 2726, 2731, 2, 0, 0, 0, 0);
                    bullet.remove();  // Xóa viên đạn
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Di chuyển và kiểm tra mỗi tick
    }


    private void explode(Location location) {
        location.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, location, 1);
        location.getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
    }

    private void displayDamageRadius(Location center, int radius) {
        World world = center.getWorld();
        if (world != null) {
            for (int angle = 0; angle < 360; angle += 15) {
                double rad = Math.toRadians(angle);
                double x = radius * Math.cos(rad);
                double z = radius * Math.sin(rad);
                center.add(x, 0, z);
                world.spawnParticle(Particle.REDSTONE, center, 1, new Particle.DustOptions(Color.RED, 1));
                center.subtract(x, 0, z);
            }
        }
    }

    private double randomOffset(int range) {
        return (Math.random() * range * 2) - range;
    }

    private void cleanup(ArmorStand armorStand, List<ItemDisplay> bullets) {
        bullets.forEach(Entity::remove);  // Xóa tất cả đạn
        armorStand.remove();  // Xóa ArmorStand
    }
}
