package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.HealParticles;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

public class AnhSangThanhGioi extends Skill {

    public AnhSangThanhGioi(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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

    private final double  liftHeight = 5;  // Độ cao mà player sẽ được nâng lên
    private final double radius = 5.0;  // Bán kính AOE
    private Set<Entity> processedEntities = new HashSet<>(); // Di chuyển ra ngoài

    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(player);

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int skillLevel = playerData.getSkillLevel(name);
        int playerAP = playerData.getStats().getAP();
        int playerDEX = playerData.getStats().getDEX();
        double bonusDmg = playerAP * 0.6;
        int bonusDmgInt = (int) bonusDmg;

        // Lưu trạng thái bay hiện tại của player
        boolean canFly = player.getAllowFlight();
        player.setAllowFlight(true); // Bật chế độ bay

        // Lưu vị trí ban đầu của player
        Location initialLocation = player.getLocation();
        double liftSpeed = liftHeight / 20.0; // Tốc độ nâng lên
        AtomicReference<Double> currentHeight = new AtomicReference<>(0.0); // Sử dụng AtomicReference để lưu chiều cao

        // Tạo runnable để nâng player
        BukkitRunnable liftRunnable = new BukkitRunnable() {
            int ticks = 0;
            boolean effectCalled = false; // Biến để kiểm tra xem hiệu ứng đã được gọi chưa

            @Override
            public void run() {
                // Tính toán chiều cao nâng lên
                currentHeight.set(currentHeight.get() + liftSpeed);

                // Giới hạn chiều cao ở mức tối đa
                if (currentHeight.get() > liftHeight) {
                    currentHeight.set(liftHeight);
                }

                // Di chuyển player từ từ lên
                Location liftLocation = initialLocation.clone().add(0, currentHeight.get(), 0);
                player.teleport(liftLocation); // Sử dụng teleport để di chuyển lên

                // Tạo particles chỉ khi player đã đạt chiều cao tối đa
                if (currentHeight.get() >= liftHeight) {
                    Particle.DustOptions dustOptions = new Particle.DustOptions(MucSuListener.mucSu_Color, 1.0f); // Màu đỏ với kích thước 1.0
                    double angle = ticks * (Math.PI / 20);
                    double x = Math.cos(angle) * 2;
                    double z = Math.sin(angle) * 2;
                    Location particleLocation = liftLocation.clone().add(x, 0, z);
                    player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 0, dustOptions); // Thêm dustOptions vào đây
                }


                ticks++;

                // Gọi hiệu ứng sau 2 giây
                if (ticks == 40 && !effectCalled) {
                    StartEffect1(player, skillLevel, playerAP, playerDEX, bonusDmgInt); // Gọi hiệu ứng
                    effectCalled = true; // Đánh dấu hiệu ứng đã được gọi
                }

                if (ticks == 200){
                    healParticles(player, skillLevel, playerAP);
                }

                // Sau 10 giây thì hạ player
                if (ticks >= 240) { // 10 giây (200 ticks)
                    deactivateSkill(player);
                    player.setAllowFlight(canFly);
                    cancel(); // Hủy runnable
                }
            }
        };

        liftRunnable.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy task mỗi tick (~0.05 giây)
    }

    public void StartEffect1(Player player, int skillLevel, int playerAP, int playerDEX, int bonusDmgInt) {
        Particle.DustOptions dustOptions = new Particle.DustOptions(MucSuListener.mucSu_Color, 1.0f); // Màu đỏ với kích thước 1.0
        Location centerLocation = player.getLocation().add(0, 1, 0); // Nâng vị trí trung tâm lên 1 khối

        new BukkitRunnable() {
            int ticks = 0;
            double baseMaxBurstRadius = 2.0; // Giảm bán kính tối đa cơ bản
            double maxBurstRadius = baseMaxBurstRadius * skillLevel;
            double burstRadius = 0;
            double burstDuration = 15;

            @Override
            public void run() {
                if (ticks < 60) { // Duy trì hình cầu trong 3 giây
                    // Tạo hình cầu particles
                    for (int i = 0; i < 100; i++) {
                        double theta = Math.random() * Math.PI * 2; // Góc xung quanh
                        double phi = Math.random() * Math.PI; // Góc từ trên xuống

                        double x = 2.0 * Math.sin(phi) * Math.cos(theta);
                        double y = 2.0 * Math.sin(phi) * Math.sin(theta);
                        double z = 2.0 * Math.cos(phi);

                        Location particleLocation = centerLocation.clone().add(x, y, z);
                        player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, dustOptions);
                    }
                } else if (ticks < 120) { // Bắt đầu thu nhỏ hình cầu
                    // Tính toán kích thước hình cầu thu nhỏ
                    double shrinkingFactor = (120 - ticks) / 60.0; // Từ 1 xuống 0
                    for (int i = 0; i < 100; i++) {
                        double theta = Math.random() * Math.PI * 2; // Góc xung quanh
                        double phi = Math.random() * Math.PI; // Góc từ trên xuống

                        double x = 2.0 * shrinkingFactor * Math.sin(phi) * Math.cos(theta);
                        double y = 2.0 * shrinkingFactor * Math.sin(phi) * Math.sin(theta);
                        double z = 2.0 * shrinkingFactor * Math.cos(phi);

                        Location particleLocation = centerLocation.clone().add(x, y, z);
                        player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, dustOptions);
                    }
                } else if (ticks < 180) { // Bắt đầu bung ra vòng tròn
                    double burstIncreaseRate = 0.5; // Tăng bán kính mỗi tick
                    burstRadius = Math.min((ticks - 120) * burstIncreaseRate, maxBurstRadius);

                    // Tạo particles ở bán kính bung ra
                    for (int i = 0; i < 100; i++) {
                        double theta = Math.random() * Math.PI * 2; // Góc xung quanh

                        double x = burstRadius * Math.cos(theta); // Tính toán cho vòng tròn
                        double z = burstRadius * Math.sin(theta);

                        Location particleLocation = centerLocation.clone().add(x, 0, z); // Giữ y ở vị trí hiện tại
                        player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, dustOptions); // Tạo particle
                    }

                    // Kiểm tra các LivingEntity trong bán kính của particle
                    List<Player> partyMembers = PartyManager.getPartyMembers(player);

                    for (Entity entity : player.getNearbyEntities(burstRadius, 15, burstRadius)) {
                        if (entity instanceof LivingEntity && !processedEntities.contains(entity)) {
                            LivingEntity livingEntity = (LivingEntity) entity; // Ép kiểu thành LivingEntity

                            if (livingEntity.equals(player)) {
                                continue;
                            }

                            // Tính toán khoảng cách từ particle đến entity
                            double distance = livingEntity.getLocation().distance(centerLocation);
                            if (distance <= burstRadius) { // Kiểm tra nếu entity nằm trong bán kính
                                // Kiểm tra nếu entity là thành viên trong party
                                if (livingEntity instanceof Player && partyMembers.contains(livingEntity)) {
                                    // Nếu là thành viên trong party, không gây damage
                                    continue; // Bỏ qua entity này
                                }

                                System.out.println("Found LivingEntity: " + livingEntity.getName());

                                // Tạo cột sáng giống như sét đánh xuống vị trí của entity
                                player.getWorld().strikeLightningEffect(livingEntity.getLocation().add(0, 1, 0));
                                player.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, livingEntity.getLocation(), 1);
                                double finalDmg = PlayerUntil.crit(playerAP, playerDEX, bonusDmgInt, livingEntity, "skill");
                                // Gây damage cho entity (ví dụ: 5 damage)
                                livingEntity.damage(finalDmg); // Bạn có thể điều chỉnh giá trị damage

                                // Thêm entity vào Set để đánh dấu đã được xử lý
                                processedEntities.add(livingEntity);
                            }
                        }
                    }
                }

                ticks++;
                if (ticks >= 240) { // Dừng sau 12 giây tổng cộng
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy task mỗi tick (~0.05 giây)
    }

    public void healParticles(Player player, int levelskill, int playerAP) {
        Location centerLocation = player.getLocation().add(0, 1, 0); // Vị trí trung tâm (trên đầu player một block)
        Particle.DustOptions dustOptions = new Particle.DustOptions(MucSuListener.mucSu_Color, 1.0f); // Tùy chọn redstone với màu đỏ

        List<Player> partyMembers = PartyManager.getPartyMembers(player); // Lấy danh sách thành viên trong party

        new BukkitRunnable() {
            double radius = 0; // Bắt đầu từ bán kính 0
            double maxRadius = levelskill * 2; // Bán kính tối đa
            int ticks = 0;

            @Override
            public void run() {
                if (radius >= maxRadius) {
                    cancel(); // Dừng khi bán kính đạt tới mức tối đa
                    return;
                }

                // Tăng bán kính dần theo thời gian
                radius += 0.5; // Mỗi lần tăng 0.5 block (bạn có thể thay đổi giá trị này)

                // Tạo particles theo hình cầu bằng cách dùng tọa độ cực
                for (int i = 0; i < 100; i++) { // Số lượng particles mỗi lần xuất hiện
                    double theta = Math.random() * Math.PI * 2; // Góc xung quanh trục Y
                    double phi = Math.random() * Math.PI; // Góc từ trên xuống

                    double x = radius * Math.sin(phi) * Math.cos(theta);
                    double y = radius * Math.sin(phi) * Math.sin(theta);
                    double z = radius * Math.cos(phi);

                    Location particleLocation = centerLocation.clone().add(x, y, z); // Vị trí particles
                    player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, dustOptions); // Spawn particles
                }

                // Kiểm tra các thực thể sống trong bán kính
                for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                    if (entity instanceof LivingEntity) {
                        LivingEntity livingEntity = (LivingEntity) entity;

                        // Kiểm tra nếu là thành viên của party
                        if (livingEntity instanceof Player && partyMembers.contains(livingEntity)) {
                            Player partyMember = (Player) livingEntity;

                            // Áp dụng hồi máu cho thành viên
                            int totalHeal = SkillManager.healAmout(player, 10, 0.5);
                            partyMember.setHealth(Math.min(partyMember.getHealth() + totalHeal, partyMember.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));
                            PlayerDataManager.showHologram(partyMember, "buff", totalHeal);
                            // Hiển thị hiệu ứng hồi máu
                            HealParticles.createHealParticles(partyMember);
                        }
                    }
                }

                ticks++;
                if (ticks >= 100) { // Thời gian tồn tại của hiệu ứng (dừng sau 100 ticks, tương đương 5 giây)
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy task mỗi tick (~0.05 giây)
    }

}
