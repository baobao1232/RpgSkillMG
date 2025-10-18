package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Map;

public class DichChuyen extends Skill {

    public DichChuyen(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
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
                this,
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster){
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int[] distanceTable = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        int maxDistance = (levelSkill >= 1 && levelSkill <= 9) ? distanceTable[levelSkill] : 1;

        // Hiệu ứng trước khi tele
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2679, 2685, 2, 0, 0, 0, 0);
        caster.getWorld().spawnParticle(Particle.PORTAL, caster.getLocation(), 30, 0.3, 0.5, 0.3);

        Location currentLocation = caster.getLocation();

        // Tìm vị trí đích dựa trên tầm nhìn
        Location destination = findDestinationByLooking(caster, maxDistance);

        // Teleport
        caster.teleport(destination);

        // Hiệu ứng sau khi tele
        caster.getWorld().spawnParticle(Particle.PORTAL, destination, 30, 0.3, 0.5, 0.3);
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2679, 2685, 2, 0, 0, 0, 0);

        double actualDistance = currentLocation.distance(destination);
        //caster.sendMessage(ChatColor.GREEN + "Dịch chuyển thành công " + String.format("%.1f", actualDistance) + " block!");
    }

    private Location findDestinationByLooking(Player caster, int maxDistance) {
        Location currentLocation = caster.getLocation();
        World world = caster.getWorld();

        // Tìm block mà player đang nhìn vào trong phạm vi 15m
        Block targetBlock = caster.getTargetBlockExact(15, FluidCollisionMode.NEVER);

        if (targetBlock != null && !targetBlock.isEmpty() && !targetBlock.isPassable()) {
            // Nếu có nhìn vào block KHÔNG passable, tele đến vị trí TRÊN block đó
            return findSafePositionOnBlock(targetBlock);
        } else {
            // Nếu không nhìn vào block, tele theo hướng nhìn (tối đa maxDistance)
            Vector direction = currentLocation.getDirection().normalize();
            return findSafeDestinationByDirection(currentLocation, direction, maxDistance);
        }
    }

    private Location findSafeDestinationByDirection(Location start, Vector direction, int maxDistance) {
        World world = start.getWorld();
        Location destination = start.clone();

        // Kiểm tra từng block theo hướng nhìn
        for (int i = 1; i <= maxDistance; i++) {
            Location checkLocation = start.clone().add(direction.clone().multiply(i));

            // Kiểm tra block ở vị trí chân và đầu
            if (!isLocationSafe(checkLocation)) {
                // Gặp tường -> dừng lại và đứng TRÊN block trước đó
                return findSafePositionOnBlock(world.getBlockAt(destination));
            }

            // Nếu vị trí này an toàn, cập nhật destination
            destination = checkLocation.clone();
        }

        // Tìm vị trí đứng an toàn TRÊN block
        return findSafePositionOnBlock(world.getBlockAt(destination));
    }

    private Location findSafePositionOnBlock(Block block) {
        World world = block.getWorld();
        int x = block.getX();
        int y = block.getY();
        int z = block.getZ();

        // Tìm vị trí trên block (y+1) và kiểm tra xem có an toàn không
        Block feetBlock = world.getBlockAt(x, y + 1, z);
        Block headBlock = world.getBlockAt(x, y + 2, z);

        // Nếu vị trí trên block an toàn (chân và đầu đều trống)
        if (feetBlock.isPassable() && headBlock.isPassable()) {
            return new Location(world, x + 0.5, y + 1, z + 0.5, 0, 0);
        }

        // Nếu không an toàn, tìm vị trí an toàn gần đó
        return findGroundPosition(block.getLocation().add(0.5, 1, 0.5));
    }

    private boolean isLocationSafe(Location location) {
        World world = location.getWorld();

        // Kiểm tra block ở vị trí chân (y)
        Block feetBlock = world.getBlockAt(location);
        // Kiểm tra block ở vị trí đầu (y+1)
        Block headBlock = world.getBlockAt(location.clone().add(0, 1, 0));

        // Vị trí an toàn khi cả 2 block đều có thể đi qua được
        return feetBlock.isPassable() && headBlock.isPassable();
    }

    private Location findGroundPosition(Location location) {
        World world = location.getWorld();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        // Kiểm tra từ vị trí hiện tại xuống dưới tìm mặt đất
        for (int i = 0; i < 10; i++) {
            int currentY = y - i;

            Block feetBlock = world.getBlockAt(x, currentY, z);
            Block headBlock = world.getBlockAt(x, currentY + 1, z);
            Block groundBlock = world.getBlockAt(x, currentY - 1, z);

            // Nếu vị trí này có thể đứng được (chân và đầu trống, dưới chân có đất)
            if (feetBlock.isPassable() && headBlock.isPassable() && !groundBlock.isPassable()) {
                return new Location(world, x + 0.5, currentY, z + 0.5, location.getYaw(), location.getPitch());
            }
        }

        // Nếu không tìm thấy, trả về vị trí trên block hiện tại + 1
        return location.clone().add(0, 1, 0);
    }
}