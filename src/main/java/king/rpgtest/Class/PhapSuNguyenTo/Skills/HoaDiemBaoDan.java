package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.CircleEffect;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class HoaDiemBaoDan extends Skill {

    public HoaDiemBaoDan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    @Override
    public void use(Player player) {

        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(player);

        // Lấy vị trí của người chơi
        Location playerLocation = player.getLocation();

        // Lấy hướng nhìn của người chơi
        Vector direction = playerLocation.getDirection();

        // Tạo một vector dịch chuyển 1 block về phía trước
        Location spawnLocation = playerLocation.add(direction.multiply(1));

        // Điều chỉnh vị trí spawn để đảm bảo ArmorStand nằm trên mặt đất
        spawnLocation.setY(playerLocation.getY() + 1); // Đặt vị trí trên đầu người chơi

        // Tạo ArmorStand tại vị trí đã tính toán
        ArmorStand armorStand = player.getWorld().spawn(spawnLocation, ArmorStand.class);

        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta itemMeta = paperItem.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(191219961); // Đặt CustomModelData
            paperItem.setItemMeta(itemMeta);
        }

        // Cấu hình ArmorStand (ẩn tên, không cho di chuyển, v.v.)
        armorStand.setMetadata("skillOwner_" + name, new FixedMetadataValue(Main.getPlugin(Main.class), player.getUniqueId().toString()));
        armorStand.setGravity(false);
        armorStand.setCanPickupItems(false);
        armorStand.setCustomNameVisible(true);
        armorStand.setSmall(true);
        armorStand.setVisible(false);
        armorStand.setMarker(true); // Set marker to true for small, invisible armor stand
        armorStand.setHelmet(paperItem);

        // Đặt ArmorStand làm hành khách của người chơi
        player.addPassenger(armorStand);

        CircleEffect.createCircleEffect(player, 2.0, 100, Particle.REDSTONE, 40L);

        PotionEffect slowness = new PotionEffect(PotionEffectType.SLOW, 40, 5); // 1 = mức độ chậm
        player.addPotionEffect(slowness);

        // Tạo một BukkitRunnable để gọi phương thức fireball sau 3 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi niệm chú xong
                fireball(player);
                // Gỡ bỏ ArmorStand khỏi người chơi
                player.removePassenger(armorStand);
                // Hủy ArmorStand
                armorStand.remove();
            }
        }.runTaskLater(Main.getPlugin(Main.class), 40L);
    }

    // Phương thức fireball (bắn ArmorStand bay thẳng tới 10m, gây sát thương khi va chạm)
    private void fireball(Player player) {
        Location startLocation = player.getLocation().add(player.getLocation().getDirection().multiply(2));
        ArmorStand fireball = player.getWorld().spawn(startLocation, ArmorStand.class);

        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta itemMeta = paperItem.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(191611); // Đặt CustomModelData
            paperItem.setItemMeta(itemMeta);
        }

        fireball.setHelmet(paperItem);
        fireball.setGravity(false);
        fireball.setMarker(true);
        fireball.setVisible(false);

        // Di chuyển ArmorStand về phía trước và gây sát thương khi va chạm với entity
        new BukkitRunnable() {
            private Location currentLocation = fireball.getLocation();
            private final Vector direction = player.getLocation().getDirection().normalize().multiply(0.5); // Tăng tốc độ di chuyển
            private final double distanceLimit = 10;

            @Override
            public void run() {
                currentLocation.add(direction);
                fireball.teleport(currentLocation);

                // Kiểm tra va chạm với các entity
                for (Entity entity : fireball.getNearbyEntities(0.5, 0.5, 0.5)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        // Gây sát thương
                        ((LivingEntity) entity).damage(damage);

                        // Hiệu ứng nổ
                        fireball.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, fireball.getLocation(), 1);

                        // Xóa ArmorStand
                        fireball.remove();
                        this.cancel();
                        return;
                    }
                }

                // Xóa ArmorStand nếu đã bay đủ xa
                if (currentLocation.distance(player.getLocation()) > distanceLimit) {
                    fireball.remove();
                    this.cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(Main.class), 0L, 1L); // Di chuyển mỗi tick
    }

}
