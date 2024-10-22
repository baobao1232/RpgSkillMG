package king.rpgtest.Class.KiemKhach.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class KiemDinhThienHa extends Skill {

    public KiemDinhThienHa(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
    private final int time = 10;
    private final int timecast = 3;

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);
        // Thông báo cho người chơi về việc gồng kỹ năng
        PlayerDataManager.sendCountdownTitle(caster,timecast);
        PotionEffect slows = new PotionEffect(PotionEffectType.SLOW,timecast,5);
        caster.addPotionEffect(slows);

        // Khởi tạo BukkitRunnable để chờ 1 giây trước khi kích hoạt kỹ năng
        new BukkitRunnable() {
            @Override
            public void run() {
                // Lấy danh sách thành viên trong party
                List<Player> partyMembers = PartyManager.getPartyMembers(caster);

                // Buff tăng 20% sức mạnh cho mỗi thành viên trong party trong vòng 10 giây
                for (Player member : partyMembers) {
                    PlayerData memberData = PlayerDataManager.getPlayerDataCache().get(member.getUniqueId());
                    int currentStrength = memberData.getStats().getSTR(); // Lấy chỉ số sức mạnh hiện tại
                    int buffAmount = (int) (currentStrength * 0.2); // Tính 20% sức mạnh

                    if (Buff.hasBuff(member, name)) {
                        member.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
                        continue; // Nếu đã có buff, bỏ qua thành viên này
                    }
                    caster.swingMainHand();
                    caster.getWorld().playSound(member.getLocation(), "entity.player.levelup", 1.0f, 1.0f); // Âm thanh buff sức mạnh
                    startParticles(member);

                    // Tạo buff
                    Buff strengthBuff = new Buff(name, "STR", buffAmount, time, Buff.BuffType.BUFF);

                    // Áp dụng buff cho từng thành viên
                    strengthBuff.apply(member);

                    // Tăng sức mạnh cho member
                    PlayerDataManager.modifyStat(member.getUniqueId(), strengthBuff.getStatType(), buffAmount, true);
                    member.sendMessage("Bạn nhận được buff tăng 20% sức mạnh từ KiemDinhThienHa!");

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            PlayerDataManager.modifyStat(member.getUniqueId(), strengthBuff.getStatType(), buffAmount, false);
                        }
                    }.runTaskLater(Main.getPlugin(), time * 20L);
                }

                deactivateSkill(caster); // Đảm bảo kỹ năng bị hủy sau khi sử dụng
            }
        }.runTaskLater(Main.getPlugin(), timecast * 20L); // Chờ 20 ticks (1 giây) trước khi kích hoạt kỹ năng
    }

    private void startParticles(Player player) {
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= 20) { // Thời gian chạy hiệu ứng (40 ticks ~ 2 giây)
                    cancel();
                    return;
                }

                Location loc = player.getLocation().add(0, 2, 0); // Lấy vị trí trên đầu player

                // Phần lưỡi kiếm (tạo đường thẳng đứng)
                for (double y = 0; y <= 1.0; y += 0.1) { // Tăng khoảng cách giữa các particles lên 0.1
                    double x = 0.0;  // Giữ cố định trục x
                    double z = 0.0;  // Giữ cố định trục z
                    Location particleLoc = loc.clone().add(x, y, z);
                    player.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 0, 0, 0, 0, new Particle.DustOptions(Color.RED, 1.0f));
                }

                // Phần chuôi kiếm (hình chữ thập ngang)
                double yOffset = 0.1;  // Giảm khoảng cách giữa chuôi và lưỡi kiếm
                for (double x = -0.25; x <= 0.25; x += 0.1) { // Tăng khoảng cách giữa các particles lên 0.1
                    Location particleLoc = loc.clone().add(x, yOffset, 0);
                    player.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 0, 0, 0, 0, new Particle.DustOptions(Color.RED, 1.0f));
                }

                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Thực hiện mỗi tick (20 tick = 1 giây)
    }
}
