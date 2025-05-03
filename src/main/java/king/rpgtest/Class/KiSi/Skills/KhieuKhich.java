package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class KhieuKhich extends Skill {

    public KhieuKhich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites);
    }

    private final String name = super.getName();
    private int timeKeo;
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
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);
        timeKeo = (levelSkill == 1) ? 2 : (levelSkill == 2) ? 4 : (levelSkill == 3) ? 5 : 1;

        LivingEntity target = SkillManager.LayTargetTrongTamNhin(player, 2);

        if (target != null) {
            if (target instanceof Player) {
                if (SkillManager.isTargetInParty(player, target)){
                    return;
                }

                // Nếu target là Player, khóa kỹ năng của người chơi
                SkillManager.lockAllSkills((Player) target, timeKeo); // 3 giây khoá skill
            }

            // Kéo đối tượng về phía người chơi
            SkillManager.itemdisplaySkill(player,null, Material.PAPER, 2177, 2181, 1, 0, 180,0, 0);
            pullEntity(target, player);
        }

        deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi sử dụng
    }

    private void pullEntity(LivingEntity target, Player player) {
        new BukkitRunnable() {
            int ticks = 0; // Đếm thời gian

            @Override
            public void run() {

                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    deactivateSkill(player);
                    cancel(); // Hủy runnable nếu caster đã chết
                    return;
                }

                if (ticks >= timeKeo * 20L || target.isDead() || !target.isValid()) {
                    cancel(); // Hủy task khi hết thời gian hoặc đối tượng không còn hợp lệ
                    return;
                }

                // Tính toán vị trí mới
                Location newLocation = player.getLocation().add(0, 0, -0.2);
                target.teleport(newLocation); // Di chuyển đối tượng đến vị trí mới

                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

}
