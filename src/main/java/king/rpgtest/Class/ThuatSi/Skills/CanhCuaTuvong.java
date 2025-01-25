package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class CanhCuaTuvong extends Skill {

    public CanhCuaTuvong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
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
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster){
        double maxHeight = 3.0; // Độ cao tối đa mà ArmorStand có thể chồi lên
        double yIncrement = 0.2; // Mỗi tick tăng thêm 0.2 block
        int duration = 5; // Tổng thời gian chạy vòng lặp (100 ticks = 5 giây)

        // Tính toán vị trí ArmorStand
        Location standLocation = caster.getLocation()
                .add(caster.getLocation().getDirection().multiply(-1)) // Sau lưng 1 block
                .subtract(0, 3, 0); // Dưới mặt đất 3 block

        // Lưu vị trí ban đầu của ArmorStand
        Location initialLocation = standLocation.clone();

        // Spawn ArmorStand
        ArmorStand armorStand = caster.getWorld().spawn(standLocation, ArmorStand.class);
        armorStand.setGravity(false); // ArmorStand không chịu ảnh hưởng của trọng lực
        armorStand.setInvisible(false); // Hiển thị mô hình ArmorStand
        armorStand.setMarker(true); // ArmorStand không chiếm không gian

        // Animation: Từ từ chồi lên
        new BukkitRunnable() {
            int ticks = 0; // Đếm số tick đã chạy

            @Override
            public void run() {
                // Nếu vòng lặp đã chạy hết thời gian, xóa ArmorStand và dừng vòng lặp
                if (ticks >= duration * 20) {
                    deactivateSkill(caster);
                    armorStand.remove();
                    this.cancel();
                    return;
                }

                // Chỉ nâng ArmorStand nếu chưa đạt độ cao tối đa
                if (standLocation.getY() < initialLocation.getY() + maxHeight) {
                    standLocation.add(0, yIncrement, 0); // Tăng vị trí Y của ArmorStand
                    armorStand.teleport(standLocation); // Cập nhật vị trí ArmorStand
                }

                // Tiếp tục chạy vòng lặp để thực hiện các hành động khác nếu cần
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Thực hiện ngay lập tức, mỗi tick chạy một lần
        deactivateSkill(caster);
    }
}
