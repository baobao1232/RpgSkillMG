package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class DichChuyen extends Skill {

    public DichChuyen(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
    }

    private final String name = super.getName();

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }
        activateSkill(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);

        int khoangcach = (levelSkill == 1) ? 2 :
                (levelSkill == 2) ? 3 :
                        (levelSkill == 3) ? 4 :
                                (levelSkill == 4) ? 5 :
                                        (levelSkill == 5) ? 6 :
                                                (levelSkill == 6) ? 7 :
                                                        (levelSkill == 7) ? 8 :
                                                                (levelSkill == 8) ? 9 :
                                                                        (levelSkill == 9) ? 10 : 1;

        // Tính toán vị trí hiện tại và hướng
        Location currentLocation = caster.getLocation();
        Vector direction = currentLocation.getDirection().normalize(); // Lấy hướng di chuyển (đã chuẩn hóa)

        // Kiểm tra từng bước trên đường đi (1 block một lần)
        boolean canTeleport = true;
        Location newLocation = currentLocation.clone(); // Bắt đầu từ vị trí hiện tại
        for (int i = 1; i <= khoangcach; i++) { // Kiểm tra trong phạm vi dựa trên 'khoangcach'
            newLocation = newLocation.add(direction); // Tiến 1 bước theo hướng

            Material blockType = newLocation.getBlock().getType();
            if (!blockType.isAir() && blockType != Material.WATER && blockType != Material.LAVA) {
                caster.sendMessage("Không thể dịch chuyển vì đường đi bị chặn bởi: " + blockType);
                canTeleport = false;
                break; // Ngừng kiểm tra nếu gặp chướng ngại vật
            }
        }

        // Nếu đường đi thông thoáng
        if (canTeleport) {
            // Hiển thị particles tại vị trí cũ
            World world = caster.getWorld();
            world.spawnParticle(Particle.PORTAL, currentLocation, 30, 0.5, 0.5, 0.5, 0.1);

            // Kiểm tra khối bên dưới vị trí cuối cùng
            Location belowBlock = newLocation.getBlock().getRelative(0, -1, 0).getLocation();
            if (belowBlock.getBlock().getType().isSolid()) {
                // Hiển thị particles tại vị trí mới
                caster.teleport(newLocation); // Dịch chuyển người chơi
                world.spawnParticle(Particle.PORTAL, newLocation, 30, 0.5, 0.5, 0.5, 0.1);
                caster.sendMessage("Bạn đã dịch chuyển tới vị trí mới!");
            } else {
                caster.sendMessage("Không thể dịch chuyển vì khối bên dưới không rắn!");
            }
        }

        deactivateSkill(caster);
    }

}
