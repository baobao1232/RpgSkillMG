package king.rpgtest.SkillSystem.Buff;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Buff {
    public enum BuffType {
        BUFF,
        DEBUFF
    }
    private String name;         // Tên của buff
    private int amount;          // Số lượng chỉ số được buff
    private int duration;        // Thời gian tồn tại của buff (giây)
    private long startTime;
    private String statType;
    private BuffType buffType; // Thêm thuộc tính buffType
    private static Map<Player, Map<String, Buff>> activeBuffs = new HashMap<>(); // Lưu buff đang hoạt động của từng player

    // Constructor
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

    public long getStartTime(){
        return startTime;
    }

    public String getStatType() {
        return statType; // Thêm phương thức getter cho loại chỉ số
    }

    public BuffType getBuffType() {
        return buffType;
    }


    // Phương thức áp dụng buff
    public void apply(LivingEntity entity) {
        // Kiểm tra nếu entity không phải là Player
        if (!(entity instanceof Player)) {
            return; // Bỏ qua nếu không phải Player
        }

        Player player = (Player) entity; // Ép kiểu LivingEntity thành Player

        // Kiểm tra nếu player đã có buff hoặc debuff cùng tên
        if (hasBuff(player, name)) {
            entity.sendMessage("Bạn đã có " + (buffType == BuffType.BUFF ? "buff" : "debuff") + " " + name + " rồi!");
            return;
        }

        if (this.buffType == BuffType.DEBUFF) {
            if (hasBuff(player, "Tĩnh Như Nước Đọng")) {
                return; // Không áp dụng debuff
            }
        }

        // Áp dụng buff hoặc debuff
        if (buffType == BuffType.BUFF) {
            player.sendMessage("Đã áp dụng buff " + name + " tăng " + amount + " chỉ số.");
        } else {
            player.sendMessage("Đã áp dụng debuff " + name + " giảm " + amount + " chỉ số.");
        }

        Map<String, Buff> buffs = activeBuffs.getOrDefault(player, new HashMap<>());
        buffs.put(name, this);
        activeBuffs.put(player, buffs);

        // Tự động xóa buff hoặc debuff sau khi hết thời gian
        new BukkitRunnable() {
            @Override
            public void run() {
                remove(player);
            }
        }.runTaskLater(Main.getPlugin(), duration * 20L); // Thời gian tính bằng tick (1 giây = 20 tick)
    }

    // Phương thức xóa buff
    public void remove(Player player) {
        if (hasBuff(player, name)) {
            activeBuffs.get(player).remove(name);
            player.sendMessage("Buff " + name + " đã hết hiệu lực.");
        }
    }

    public static void removeAllBuffs(Player player) {
        if (activeBuffs.containsKey(player)) {
            Map<String, Buff> buffs = activeBuffs.get(player);
            System.out.println("Removing buffs for: " + player.getName());

            Iterator<Map.Entry<String, Buff>> iterator = buffs.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, Buff> entry = iterator.next();
                Buff buff = entry.getValue();
                buff.remove(player); // Gọi remove cho từng buff
                iterator.remove(); // Xóa phần tử hiện tại khỏi `buffs`
            }

            activeBuffs.remove(player); // Cuối cùng xóa khỏi `activeBuffs`
            player.sendMessage("Tất cả buff đã hết hiệu lực.");
        }
    }


    // Kiểm tra xem player đã có buff này chưa
    public static boolean hasBuff(Player player, String buffName) {
        return activeBuffs.containsKey(player) && activeBuffs.get(player).containsKey(buffName);
    }

    public static boolean hasAnyBuff(Player player){
        return activeBuffs.containsKey(player) && !activeBuffs.get(player).isEmpty();
    }

    public static Map<String, Buff> getActiveBuffForPlayer(Player player){
        return activeBuffs.getOrDefault(player, new HashMap<>());
    }

    public static Map<Player, Map<String, Buff>> getActiveBuffs() {
        return activeBuffs;
    }
}
