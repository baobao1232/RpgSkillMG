package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.EffectManager;
import king.rpgtest.effect.SwordSlashEffect;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Map;

public class NganQuangLacNhan extends Skill {

    public NganQuangLacNhan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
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

        // Kiểm tra xem người chơi có đang ở trên không
        if (player.isOnGround()) {
            // Tạo hiệu ứng nhảy lên
            player.setVelocity(player.getVelocity().setY(0.5)); // Đẩy người chơi nhảy lên
            //player.sendMessage(ChatColor.YELLOW + "Bạn đã nhảy lên! Kích hoạt kỹ năng...");

            // Đợi một khoảng thời gian ngắn rồi kích hoạt kỹ năng
            new BukkitRunnable() {
                @Override
                public void run() {
                    kichhoat(player); // Kích hoạt kỹ năng
                }
            }.runTaskLater(Main.getPlugin(), 10); // Kích hoạt kỹ năng sau 10 ticks (0.5 giây)
        } else {
            // Nếu người chơi đang trên không trung, kích hoạt kỹ năng ngay lập tức
            kichhoat(player); // Kích hoạt kỹ năng
        }
    }

    private void kichhoat(Player player) {
        deactivateSkill(player);
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelskill = playerData.getSkillLevel(name);
        double radius = 2 * levelskill;
        int basedmg = damage + levelskill * 3;
        player.swingMainHand();
        SkillManager.itemdisplaySkill(player,null, Material.PAPER, 2208, 2212, (int) radius, 90, 0, 0, 0);

        // Lấy danh sách các thực thể xung quanh người chơi trong phạm vi
        List<Entity> nearbyEntities = player.getNearbyEntities(radius, radius, radius);

        // Gây sát thương cho các thực thể trong phạm vi
        for (Entity entity : nearbyEntities) {
            // Kiểm tra nếu entity là LivingEntity và ép kiểu an toàn
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                if (entity instanceof ArmorStand){
                    continue;
                }
                // Tính sát thương cho entity

                // Kiểm tra nếu entity là Player và nằm trong cùng party thì bỏ qua
                if (entity instanceof Player && SkillManager.isTargetInParty(player, livingEntity)) {
                    continue;
                }

                // Nếu entity là LivingEntity (không phải Player) thì gây sát thương
                if (livingEntity != player) {
                    DamageSystem.dealDamage(player, livingEntity, damage, false, false, 1.6);

                }

                // Tạo hiệu ứng khói tại vị trí của entity
                livingEntity.getWorld().spawnParticle(Particle.SMOKE_LARGE, livingEntity.getLocation(), 20, 0.5, 0.5, 0.5, 0.1);
            }
        }

        // Hạ người chơi xuống đất bằng cách đặt lại vận tốc Y
        player.setVelocity(player.getVelocity().setY(-1)); // Đẩy người chơi xuống đất nhanh hơn

        // Đợi một khoảng thời gian để chắc chắn người chơi đã đáp xuống đất
        new BukkitRunnable() {
            @Override
            public void run() {
                createLandingDustEffect(player, radius);
                deactivateSkill(player);
            }
        }.runTaskLater(Main.getPlugin(), 5); // Kích hoạt sau 1 tick
    }


    private void createLandingDustEffect(Player player, Double radius) {
        Location playerLocation = player.getLocation();
        World world = player.getWorld();
        SkillManager.itemdisplaySkill(player, player.getLocation(), Material.PAPER, 2508, 2513,3,0,0,0,0);
        EffectManager.HieuUngChopParticlesXungQuanh(player, KiemKhachListener.kiemkhach_Color, 50, radius);
        // Tạo hiệu ứng nổ tại vị trí người chơi đáp mà không gây sát thương hoặc phá hủy block
        world.createExplosion(playerLocation, 0, false, false);

        // Vòng lặp để tạo hiệu ứng block nứt xung quanh người chơi
        for (int i = 0; i < 10; i++) { // Số lượng block hiển thị
            // Lấy vị trí ngẫu nhiên xung quanh người chơi trong khoảng 3-4m
            double randomX = (Math.random() - 0.5) * 8; // Tạo tọa độ ngẫu nhiên trong khoảng -4 đến 4
            double randomZ = (Math.random() - 0.5) * 8; // Tạo tọa độ ngẫu nhiên trong khoảng -4 đến 4
            Block block = playerLocation.clone().add(randomX, -1, randomZ).getBlock();

            // Kiểm tra xem block có phải là solid block không
            if (!block.isEmpty() && block.getType().isSolid()) {
                // Tạo hiệu ứng block nứt
                for (int j = 0; j < 10; j++) { // Số lượng particles
                    Location particleLocation = block.getLocation().clone().add(
                            Math.random() - 0.5, // Vị trí ngẫu nhiên x
                            0.7, // Vị trí bay lên một chút
                            Math.random() - 0.5 // Vị trí ngẫu nhiên z
                    );
                }

                // Làm cho block bay lên với vận tốc
                Block finalBlock = block;
                Location blockLocation = finalBlock.getLocation().clone().add(0.5, 0.5, 0.5); // Vị trí chính giữa của block

                // Tạo item display cho block bay lên
                ItemStack itemStack = new ItemStack(finalBlock.getType());
                ItemDisplay itemDisplay = (ItemDisplay) world.spawnEntity(blockLocation, EntityType.ITEM_DISPLAY);
                itemDisplay.setItemStack(itemStack);

                new BukkitRunnable() {
                    double t = 0;
                    double ySpeed = 0.2; // Tốc độ block nhảy lên

                    @Override
                    public void run() {
                        if (t > 20) { // Sau 20 ticks (1 giây), block sẽ rơi xuống và hiệu ứng kết thúc
                            itemDisplay.remove(); // Xóa `ItemDisplay`
                            cancel(); // Dừng `BukkitRunnable`
                            return;
                        }

                        // Di chuyển `ItemDisplay` lên trên trong 10 ticks, sau đó rơi xuống
                        Location loc = itemDisplay.getLocation();
                        loc.add(0, ySpeed, 0); // Di chuyển block lên hoặc xuống
                        itemDisplay.teleport(loc); // Cập nhật vị trí của `ItemDisplay`

                        ySpeed -= 0.02; // Giảm tốc độ để tạo hiệu ứng rơi dần
                        t++;
                    }
                }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick
            }
        }
    }

}
