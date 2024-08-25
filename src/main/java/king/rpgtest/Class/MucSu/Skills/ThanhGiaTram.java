package king.rpgtest.Class.MucSu.Skills;

import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.ThanhGia;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class ThanhGiaTram extends Skill {
    public ThanhGiaTram(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
        // Lấy vị trí hiện tại của người chơi và hướng mà họ đang nhìn
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int playerAP = playerData.getStats().getAP();

        int newDmg = playerAP + damage;
        Location playerLoc = player.getLocation();

        ThanhGia.createCrossParticles(player, playerLoc, 1.5, 20);

        // Lấy danh sách các thành viên trong party
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        // Gây sát thương cho các LivingEntity gần các vị trí thánh giá
        List<Entity> nearbyEntities = player.getWorld().getNearbyEntities(playerLoc, 2, 2, 2).stream()
                .filter(entity -> entity instanceof LivingEntity)  // Chỉ chọn các thực thể là LivingEntity
                .filter(entity -> !(entity instanceof Player) || !partyMembers.contains(entity)) // Loại trừ chính người chơi và các thành viên trong party
                .toList();

        for (Entity entity : nearbyEntities) {
            LivingEntity livingEntity = (LivingEntity) entity;
            livingEntity.damage(newDmg, livingEntity);
            PlayerDataManager.showHologram(livingEntity, "attack", newDmg);
        }

        player.swingMainHand();
    }

}
