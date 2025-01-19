package king.rpgtest.SkillSystem.Buff;

import king.rpgtest.Main;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Buff {
    public enum BuffType {
        BUFF,
        DEBUFF
    }

    private String name;
    private int amount;
    private int duration;
    private long startTime;
    private String statType;
    private BuffType buffType;

    // Thread-safe map để quản lý buff cho mỗi player
    private static final Map<Player, ConcurrentHashMap<String, Buff>> activeBuffs = new ConcurrentHashMap<>();

    public Buff(String name, String statType, int amount, int duration, BuffType buffType) {
        this.name = name;
        this.statType = statType;
        this.amount = amount;
        this.duration = duration;
        this.startTime = System.currentTimeMillis();
        this.buffType = buffType;
    }

    // Getter cho các thuộc tính
    public String getName() {
        return name;
    }

    public int getAmount() {
        return amount;
    }

    public int getDuration() {
        return duration;
    }

    public long getStartTime() {
        return startTime;
    }

    public String getStatType() {
        return statType;
    }

    public BuffType getBuffType() {
        return buffType;
    }

    public void apply(LivingEntity entity) {
        if (!(entity instanceof Player)) return;
        Player player = (Player) entity;

        if (hasBuff(player, name)) {
            player.sendMessage("Bạn đã có " + (buffType == BuffType.BUFF ? "buff" : "debuff") + " " + name + " rồi!");
            return;
        }

        activeBuffs.computeIfAbsent(player, p -> new ConcurrentHashMap<>()).put(name, this);

        player.sendMessage("Đã áp dụng " + (buffType == BuffType.BUFF ? "buff" : "debuff") + " " + name + " tăng " + amount + " chỉ số.");

        new BukkitRunnable() {
            @Override
            public void run() {
                remove(player);
            }
        }.runTaskLater(Main.getPlugin(), duration * 20L);
    }

    public void remove(Player player) {
        if (hasBuff(player, name)) {
            activeBuffs.get(player).remove(name);
            player.sendMessage("Buff " + name + " đã hết hiệu lực.");
        }
    }

    public static void removeBuffByName(Player player, String buffName) {
        if (activeBuffs.containsKey(player) && activeBuffs.get(player).containsKey(buffName)) {
            Buff buffToRemove = activeBuffs.get(player).get(buffName);
            if (buffToRemove != null) {
                buffToRemove.remove(player); // Gọi hàm remove() để xử lý logic
            }
        } else {
            player.sendMessage("Không tìm thấy buff " + buffName + " để xóa.");
        }
    }

    public static void removeAllBuffs(Player player) {
        if (activeBuffs.containsKey(player)) {
            ConcurrentHashMap<String, Buff> buffs = activeBuffs.get(player);

            // Xóa tất cả buff thông qua iterator
            Iterator<Map.Entry<String, Buff>> iterator = buffs.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, Buff> entry = iterator.next();
                entry.getValue().remove(player); // Gọi remove cho từng buff
                iterator.remove(); // Xóa khỏi ConcurrentHashMap
            }

            activeBuffs.remove(player);
            player.sendMessage("Tất cả buff đã hết hiệu lực.");
        }
    }

    public static boolean hasBuff(Player player, String buffName) {
        return activeBuffs.containsKey(player) && activeBuffs.get(player).containsKey(buffName);
    }

    public static boolean hasAnyBuff(Player player) {
        return activeBuffs.containsKey(player) && !activeBuffs.get(player).isEmpty();
    }

    public static Map<String, Buff> getActiveBuffForPlayer(Player player) {
        return activeBuffs.getOrDefault(player, new ConcurrentHashMap<>());
    }

    public void extend(int additionalSeconds) {
        this.duration += additionalSeconds;
        long remainingTime = (startTime + duration * 1000L - System.currentTimeMillis()) / 1000L;

        if (remainingTime > 0) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    remove((Player) activeBuffs.keySet().stream()
                            .filter(player -> activeBuffs.get(player).containsKey(name))
                            .findFirst()
                            .orElse(null));
                }
            }.runTaskLater(Main.getPlugin(), remainingTime * 20L);
        }
    }
}
