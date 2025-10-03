package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class ThienPhat extends Skill {

    public ThienPhat(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }
    private final int damage = super.getDamage();
    private final String name = super.getName();

    private static final int INITIAL_RADIUS = 1; // Radius bắt đầu
    private static final long EFFECT_DURATION = 20L * 20L; // Thời gian duy trì hiệu ứng (20 giây = 400 ticks)
    private static final long ARMORSTAND_DURATION = EFFECT_DURATION + 40L; // Thời gian thêm cho ArmorStand tồn tại sau khi hiệu ứng kết thúc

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
        deactivateSkill(player);
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        Integer skillLevel = playerData.getSkillLevel(name);

        // Tính toán radius dựa trên skillLevel
        final int dynamicRadius = (int) (skillLevel * 1.5);
        // Lấy vị trí của người chơi
        Location location = player.getLocation();

        // Tạo một ArmorStand lơ lửng phía trước người chơi, cách 1 block và cao hơn 3 block
        Location armorStandLocation = location.clone().add(location.getDirection().multiply(1)).add(0, 5, 0);
        ArmorStand armorStand = (ArmorStand) player.getWorld().spawnEntity(armorStandLocation, EntityType.ARMOR_STAND);

        // Cấu hình ArmorStand
        armorStand.setGravity(false); // Không bị ảnh hưởng bởi trọng lực
        armorStand.setInvisible(true);
        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta paperMeta = paperItem.getItemMeta();
        if (paperMeta != null) {
            paperMeta.setCustomModelData(130319); // Gán CustomModelData = 32
            paperItem.setItemMeta(paperMeta);
        }

        armorStand.getEquipment().setHelmet(paperItem);

        // Kiểm tra xem ArmorStand đã được tạo chưa
        if (armorStand != null) {
            //player.sendMessage("ArmorStand đã được tạo thành công!");
        } else {
            player.sendMessage("Lỗi: Vui lòng báo với admin.");
        }

        // Tạo một BukkitRunnable để cho ArmorStand rơi xuống sau 5 giây và tạo hiệu ứng particles khi nó chạm đất
        new BukkitRunnable() {
            private int currentRadius = INITIAL_RADIUS;

            @Override
            public void run() {
                if (armorStand.isValid()) {
                    armorStand.setGravity(true); // Bật trọng lực để ArmorStand bắt đầu rơi
                    armorStand.setVelocity(new Vector(0, -1, 0)); // Đặt vận tốc rơi xuống dưới
                    Location standLocation = armorStand.getLocation();
                    standLocation.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, standLocation, 1); // Hiệu ứng nổ lớn
                    standLocation.getWorld().playSound(standLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f); // Âm thanh nổ
                    standLocation.getWorld().createExplosion(standLocation, 0, false, false); // Tạo vụ nổ không gây sát thương

                    // Tạo hiệu ứng particles trong một vòng lặp dài 20 giây
                    new BukkitRunnable() {
                        private final int dynamicRadius = (int) (playerData.getSkillLevel(name) * 1.5); // Radius động

                        @Override
                        public void run() {
                            if (armorStand.isValid()) {
                                // Tạo hiệu ứng vòng tròn duy trì
                                createCircleEffect(armorStand.getLocation(), player, dynamicRadius);
                            } else {
                                this.cancel(); // Dừng chạy nếu ArmorStand không còn hợp lệ
                            }
                        }
                    }.runTaskTimer(Main.getPlugin(), 0L, 5L); // Chạy mỗi 5 ticks (0.25 giây) để tạo vòng tròn liên tục

                    // Tạo hiệu ứng sóng mở rộng
                    new BukkitRunnable(){
                        @Override
                        public void run(){
                            if (armorStand.isValid()){
                                int minRadius = 1; // Bán kính nhỏ nhất bắt đầu từ 1
                                int maxRadius = dynamicRadius; // Bán kính lớn nhất

                                // Chạy một vòng lặp từ bán kính nhỏ nhất đến lớn nhất để tạo ra sóng
                                new BukkitRunnable(){
                                    private int expandingRadius = minRadius;

                                    @Override
                                    public void run() {

                                        if (expandingRadius <= maxRadius) {
                                            createExpandingWaveEffect(armorStand.getLocation(), player, expandingRadius);
                                            causeDamageInCircle(armorStand.getLocation(), expandingRadius, damage, player);
                                            expandingRadius++;
                                        } else {
                                            this.cancel(); // Dừng sau khi hoàn thành một đợt sóng
                                        }
                                    }
                                }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick (1/20 giây) để tạo sóng lan ra

                            } else {
                                this.cancel(); // Dừng nếu ArmorStand không còn hợp lệ
                            }
                        }
                    }.runTaskTimer(Main.getPlugin(), 0L, 3 * 20L); // Chạy mỗi 3 giây để bắt đầu một đợt sóng mới

                    // Xóa ArmorStand sau thời gian hiệu ứng cộng thêm thời gian tồn tại
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (armorStand.isValid()) {
                                armorStand.remove(); // Xóa ArmorStand
                            }
                        }
                    }.runTaskLater(Main.getPlugin(), ARMORSTAND_DURATION); // Thời gian xóa ArmorStand
                } else {
                    player.sendMessage("Lỗi: ArmorStand không hợp lệ.");
                }
            }
        }.runTaskLater(Main.getPlugin(), 100L); // 100 ticks = 5 giây

    }


    private void createCircleEffect(Location center, Player player, int radius) {
        int particlesCount = 60; // Số lượng particles mỗi vòng tròn
        Color color = Color.fromRGB(77, 250, 144); // Đổi màu RGB thành màu xanh lá (0, 255, 0)

        for (int i = 0; i < 360; i += 360 / particlesCount) { // Tạo vòng tròn với mật độ particles cao hơn
            double angle = Math.toRadians(i);
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);
            Location particleLocation = center.clone().add(x, 0, z);
            player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 0, new Particle.DustOptions(MucSuListener.mucSu_Color, 1));
        }
    }


    private void createExpandingWaveEffect(Location center, Player player, int radius) {
        createCircleEffect(center, player, radius); // Tái sử dụng phương thức tạo vòng tròn để tạo sóng
    }

    private void causeDamageInCircle(Location center, double radius, int damage, Player originPlayer) {
        // Lấy danh sách các thành viên trong party của originPlayer
        List<Player> partyMembers = PartyManager.getPartyMembers(originPlayer);

        // Tìm các entity trong vòng tròn
        for (Entity entity : center.getWorld().getEntities()) {
            if (entity.getLocation().distance(center) <= radius && entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                // Kiểm tra nếu entity không phải là thành viên trong party và không phải là ArmorStand
                if (!(livingEntity instanceof Player && partyMembers.contains(livingEntity))
                        && !(livingEntity instanceof ArmorStand)) {

                    // Kiểm tra nếu thực thể đã nhận sát thương trong lần lặp trước đó
                    if (!livingEntity.hasMetadata("recentlyDamaged")) {
                        int finalDamage = DamageSystem.dealDamage(originPlayer, livingEntity, 0, true, false, 1.6);

                        // Đặt metadata để ngăn việc hiển thị hologram nhiều lần
                        livingEntity.setMetadata("recentlyDamaged", new FixedMetadataValue(Main.getPlugin(), true));

                        // Xóa metadata sau một khoảng thời gian ngắn
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                livingEntity.removeMetadata("recentlyDamaged", Main.getPlugin());
                            }
                        }.runTaskLater(Main.getPlugin(), 20L); // 20L tương đương với 1 giây
                    }
                }
            }
        }
    }


}