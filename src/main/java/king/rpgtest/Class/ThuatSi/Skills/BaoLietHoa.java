package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Class.ThuatSi.ThuatSiListener;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.stream.Collectors;

public class BaoLietHoa extends Skill {

    public BaoLietHoa(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();
    private final int damage = super.getDamage();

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
        int radius = levelSkill + 1;
        int scale = (levelSkill == 1) ? 1 : (levelSkill == 3 ) ? 2 : (levelSkill == 5) ? 3 : (levelSkill == 8) ? 4 : 1;

        Particle.DustOptions dustOptions = new Particle.DustOptions(ThuatSiListener.thuatsi_Color, 1.0F); // Màu đỏ với kích thước 1.0

        Location spawnLocation = caster.getLocation().add(caster.getLocation().getDirection().normalize().multiply(1.5));
        spawnLocation.setY(spawnLocation.getY() + 1); // Đặt cao hơn một chút so với mặt đất để ArmorStand không bị lún xuống

        ArmorStand armorStand = (ArmorStand) spawnLocation.getWorld().spawnEntity(spawnLocation, EntityType.ARMOR_STAND);
        armorStand.setVisible(false); // Ẩn ArmorStand
        armorStand.setGravity(false); // Không để ArmorStand rơi
        armorStand.setMarker(true); // Giảm hitbox

        SkillManager.itemdisplaySkill(armorStand,null, Material.PAPER, 2726, 2731, scale, 90,0,0,0);

        // Gây sát thương cho các LivingEntity trong khu vực
        List<LivingEntity> targets = getNearbyLivingEntities(caster, radius); // Lấy các LivingEntity trong bán kính 2 block
        for (LivingEntity target : targets) {
            if(SkillManager.isTargetInParty(caster,target)){
                continue;
            }
            int finaldmg = SkillManager.tinhDmgSkill(caster, damage, name, 1.4, target);
            SkillManager.gaydmgSkill(caster, target, finaldmg);
        }
        deactivateSkill(caster);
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
