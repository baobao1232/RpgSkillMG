package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class TuTinhQuangLao extends Skill {

    public TuTinhQuangLao(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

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
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    public void ThucHienSkill(Player caster) {
        int timecast = 5;

        new BukkitRunnable(){
            @Override
            public void run() {
                if(PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    deactivateSkill(caster);
                    cancel();
                    return;
                }

                deactivateSkill(caster);

                // Khoảng cách tối đa để lấy target
                double range = 10.0;
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
                // Lấy target trong tầm nhìn của người chơi
                LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, range);
                if (target != null) {
                    // Tăng thời gian trói theo level (giả sử level được xác định)
                    int level = playerData.getSkillLevel(name);
                    int freezeTimeTicks = 20 * (3 + level); // Giả sử mỗi level tăng 3 giây trói

                    // Áp dụng hiệu ứng trói cho target
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, freezeTimeTicks, 5));

                    // Hiển thị hiệu ứng visual quanh target
                    new BukkitRunnable() {
                        int ticks = 0;
                        final double radius = 0.5; // bán kính vòng tròn quanh target

                        @Override
                        public void run() {
                            if (PlayerDeathManager.isPlayerDead(target.getUniqueId())){
                                cancel();
                                return;
                            }
                            if (ticks >= freezeTimeTicks) {
                                cancel();
                                return;
                            }

                            // Tạo vòng tròn quanh thân target
                            // Tạo particles cho vòng tròn quanh target
                            for (int i = 0; i < 360; i += 60) {
                                double radians = Math.toRadians(i);
                                double x = radius * Math.cos(radians);
                                double z = radius * Math.sin(radians);
                                Location loc = target.getLocation().add(x, 1.2, z);
                                target.getWorld().spawnParticle(Particle.REDSTONE, loc, 5, new Particle.DustOptions(Color.fromRGB(255, 0, 0), 0.5f)); // Màu đỏ
                            }

                            Location base = target.getLocation();
                            double radius = 0.3; // Bán kính vòng tròn quanh target
                            int chainCount = 4; // Số dây xích chia đều quanh vòng tròn
                            double outwardFactor = 0.5; // Giảm tỷ lệ bung ra ngoài

                            for (int i = 0; i < 360; i += (360 / chainCount)) {
                                double radians = Math.toRadians(i);
                                double xOffset = radius * Math.cos(radians);
                                double zOffset = radius * Math.sin(radians);

                                // Tạo dây xích từ vị trí vòng tròn quanh target xuống đất với độ lệch giảm
                                for (double y = base.getY() + 1.2; y > base.getY(); y -= 0.2) {
                                    double factor = 1 + (1.5 - (y - base.getY())) * outwardFactor; // Giảm độ lệch dần khi y giảm
                                    Location particleLoc = new Location(
                                            base.getWorld(),
                                            base.getX() + xOffset * factor, // Giảm xOffset khi hạ xuống
                                            y,
                                            base.getZ() + zOffset * factor  // Giảm zOffset khi hạ xuống
                                    );
                                    target.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 5, new Particle.DustOptions(Color.fromRGB(255, 0, 0), 0.5f)); // Màu đỏ
                                }
                            }


                            ticks++;
                        }
                    }.runTaskTimer(Main.getPlugin(), 0L, 1L); // 1L tương ứng với mỗi tick
                }
            }
        }.runTaskLater(Main.getPlugin(), timecast * 20L);

    }

}
