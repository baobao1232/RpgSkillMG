package king.rpgtest.SkillSystem.Cast;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.ActionBarManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class CastHandler {
    private static final HashMap<UUID, Long> slowEffectMap = new HashMap<>();

    private final String requiredCast;
    private final Player caster;
    private final Runnable onSuccess;
    private final Runnable onTimeout;
    private final long timeout;

    public CastHandler(String requiredCast, Player caster, Runnable onSuccess, Runnable onTimeout, long timeout) {
        this.requiredCast = requiredCast;
        this.caster = caster;
        this.onSuccess = onSuccess;
        this.onTimeout = onTimeout;
        this.timeout = timeout;
    }

    private void applySlowEffect(Player player, int durationTicks, int amplifier) {
        // Ghi nhận hiệu ứng slow vào slowEffectMap
        slowEffectMap.put(player.getUniqueId(), System.currentTimeMillis() + (durationTicks * 50L));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, durationTicks, amplifier));
    }

    private void removeSlowEffect(Player player) {
        // Kiểm tra xem hiệu ứng slow này có phải của CastHandler hay không
        Long expirationTime = slowEffectMap.get(player.getUniqueId());
        if (expirationTime != null && expirationTime > System.currentTimeMillis()) {
            player.removePotionEffect(PotionEffectType.SLOW);
            slowEffectMap.remove(player.getUniqueId());
        }
    }

    public void start() {
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);

        if (Buff.hasBuff(caster, "Tâm Thức Siêu Việt")) {
//            caster.sendMessage(ChatColor.GREEN + "Bạn đang ở trạng thái 'Tâm Thức Siêu Việt', cast được bỏ qua!");
            Buff.getActiveBuffForPlayer(caster).get("Tâm Thức Siêu Việt").remove(caster);
            onSuccess.run();
            return;
        }

        if (Buff.hasBuff(caster, "Chuyên Tâm Toàn Phần")) {
            Buff.getActiveBuffForPlayer(caster).get("Chuyên Tâm Toàn Phần").remove(caster);
            onSuccess.run();
            return;
        }

        if (playerData != null && !playerData.getCLASS().equals("PHAPSUNGUYENTO")) {
            if (!playerData.hasSkill("Di Chuyển Ngâm Phép")) {
                applySlowEffect(caster, (int) timeout / 10, 5); // Áp dụng hiệu ứng chậm riêng
            }
        }

        CastManager.setCastingStatus(caster.getName(), true);
        long startTime = System.currentTimeMillis();

        new BukkitRunnable() {
            @Override
            public void run() {
                if (System.currentTimeMillis() - startTime > timeout) {
                    caster.sendMessage(ChatColor.RED + "Cast thất bại do hết thời gian!");
                    CastManager.clearCastEvent(caster.getName());
                    CastManager.setCastingStatus(caster.getName(), false);

                    removeSlowEffect(caster); // Xóa hiệu ứng chậm riêng
                    onTimeout.run();
                    cancel();
                    return;
                }

                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    CastManager.clearCastEvent(caster.getName());
                    CastManager.setCastingStatus(caster.getName(), false);

                    removeSlowEffect(caster); // Xóa hiệu ứng chậm riêng
                    cancel();
                    return;
                }

                StringBuilder currentCast = CastManager.castMap.getOrDefault(caster.getName(), new StringBuilder());
                if (currentCast.length() > requiredCast.length()) {
                    caster.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_cast_cancel",null));
                    CastManager.clearCastEvent(caster.getName());
                    CastManager.setCastingStatus(caster.getName(), false);

                    removeSlowEffect(caster); // Xóa hiệu ứng chậm riêng
                    onTimeout.run();
                    cancel();
                    return;
                }

                if (CastManager.checkCast(caster.getName(), requiredCast)) {
                    //caster.sendMessage(ChatColor.GREEN + "Cast thành công!");
                    CastManager.clearCastEvent(caster.getName());
                    CastManager.setCastingStatus(caster.getName(), false);

                    removeSlowEffect(caster); // Xóa hiệu ứng chậm riêng
                    onSuccess.run();
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);

        showActionBar(startTime);
    }

    private void showActionBar(long startTime) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!CastManager.isCasting(caster.getName())) {
                    ActionBarManager.updateCast("Không có");
                    cancel();
                    return;
                }

                long elapsed = System.currentTimeMillis() - startTime;
                long remaining = (timeout - elapsed) / 1000;

                if (remaining <= 0) {
                    ActionBarManager.updateCast("Không có");
                    cancel();
                    return;
                }

                String formattedCast = String.join("-", requiredCast.split(""));
                ActionBarManager.updateCast(ChatColor.YELLOW + "Cast: " + formattedCast + ChatColor.RED + " | " + remaining + "s");
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }

}