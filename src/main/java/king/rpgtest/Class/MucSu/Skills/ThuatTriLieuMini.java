package king.rpgtest.Class.MucSu.Skills;

import io.lumine.mythic.bukkit.utils.adventure.title.Title;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.HealParticles;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ThuatTriLieuMini extends Skill {
    public ThuatTriLieuMini(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel);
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
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int playerAP = playerData.getStats().getAP();

        // Hiển thị Title cho người chơi
        PlayerDataManager.sendCountdownTitle(caster, 5);

        // Kích hoạt skill sau 5 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);
                // Hồi máu cho người chơi
                if (caster.isOnline()) {
                    // Lấy danh sách các thành viên trong party
                    for (Player member : PartyManager.getPartyMembers(caster)) {
                        // Loại bỏ việc hồi máu cho chính người gửi
                        if (member.equals(caster)) {
                            continue;
                        }

                        // Kiểm tra khoảng cách
                        double distance = caster.getLocation().distance(member.getLocation());
                        if (distance <= 20) { // Khoảng cách 20 mét
                            // Tính toán lượng máu hồi phục
                            double maxHealth = member.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue();
                            double currentHealth = member.getHealth();
                            double healAmount = Math.min(playerAP, maxHealth - currentHealth);
                            int intheal = (int) healAmount;
                            // Áp dụng hồi máu cho thành viên
                            member.setHealth(currentHealth + healAmount);
                            PlayerDataManager.showHologram(member, "buff", intheal);
                            // Hiển thị hiệu ứng hồi máu
                            HealParticles.createHealParticles(member);
                        }
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), 100L); // 100L tương ứng với 5 giây
    }


}
