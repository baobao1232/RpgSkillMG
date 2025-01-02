package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.stream.Collectors;

public class LanSongHacAm extends Skill {

    public LanSongHacAm(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    @Override
    public void use(Player caster) {
        // Vị trí của người chơi
        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.RED, 1.0F); // Màu đỏ với kích thước 1.0

        // Tạo hiệu ứng particle redstone
        Location location = caster.getLocation();
        Vector direction = location.getDirection().normalize();
        Location frontLocation = location.clone().add(direction.multiply(1.5)); // Vị trí vụ nổ phía trước người chơi
        caster.swingMainHand();
        for (int i = 0; i < 30; i++) { // Tăng số hạt để tạo hiệu ứng nổ rõ hơn
            double x = (Math.random() - 0.5) * 2; // Giá trị ngẫu nhiên từ -1 đến 1
            double y = Math.random() * 1.5; // Giá trị ngẫu nhiên từ 0 đến 1.5 (độ cao vụ nổ)
            double z = (Math.random() - 0.5) * 2;

            Location particleLocation = frontLocation.clone().add(x, y, z);
            caster.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, dustOptions);
        }
        caster.getWorld().createExplosion(frontLocation,0,false,false);

        // Gây sát thương cho các LivingEntity trong khu vực
        List<LivingEntity> targets = getNearbyLivingEntities(caster, 2); // Lấy các LivingEntity trong bán kính 2 block
        for (LivingEntity target : targets) {
            target.damage(5.0); // Gây 5 điểm sát thương (có thể thay đổi theo ý muốn)
        }
    }

    private List<LivingEntity> getNearbyLivingEntities(Player player, double radius) {
        Location location = player.getLocation();
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        return player.getWorld().getNearbyEntities(location, radius, radius, radius)
                .stream()
                .filter(entity -> entity instanceof LivingEntity
                        && entity != player
                        && !(entity instanceof Player && partyMembers.contains(entity)))
                .map(entity -> (LivingEntity) entity)
                .collect(Collectors.toList());
    }
}
