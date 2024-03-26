package king.rpgtest;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public class WarriorSkills extends Skill {

    public WarriorSkills(String name, int damage, int cooldown) {
        super(name, damage, cooldown);
    }

    @Override
    public void use(Player player) {
        // Thực hiện logic cụ thể cho kỹ năng chiến binh ở đây
        String name = getName();
        switch (name) {
            case "Nhảy tới":
                nhayToi(player);
                break;
            case "Nhảy lên":
                nhayLen(player);
                break;
            case "Nhảy hai lần":
                nhayHaiLan(player);
                break;
            default:
                // Xử lý nếu tên kỹ năng không khớp với bất kỳ phương thức nào
                break;
        }
    }

    private void nhayToi(Player player) {
        Location location = player.getLocation();
        location.add(location.getDirection().normalize().multiply(3));
        player.teleport(location);
    }

    private void nhayLen(Player player) {
        Location location = player.getLocation();
        location.add(0, 3, 0);
        player.teleport(location);
    }

    private void nhayHaiLan(Player player) {
        Location location = player.getLocation();
        location.add(0, 1, 0);
        player.teleport(location);
        location.add(0, 1, 0);
        player.teleport(location);
    }
}
