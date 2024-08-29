package king.rpgtest.SkillSystem;

import king.rpgtest.Class.BacThayPhaoSung.BacThayPhaoSungSkills;
import king.rpgtest.Class.HiepKhach.HiepKhachSkills;
import king.rpgtest.Class.MucSu.MucSuSkills;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToSkills;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SkillManager {
    private final JavaPlugin plugin;
    private static final List<Skill> skillsList = new ArrayList<>();
    private static final Map<Player, Map<String, Long>> cooldowns = new HashMap<>(); // Lưu trữ cooldown của mỗi kỹ năng cho mỗi người chơi
    private static final Set<Player> lockedPlayers = new HashSet<>();
    private static final Map<String, Boolean> skillStatus = new HashMap<>();
    private static final Map<Player, Long> lockExpireTimes = new HashMap<>();

    public SkillManager(JavaPlugin plugin){
        this.plugin = plugin;
        initializeSkills();
    }
    
    private static void initializeSkills(){
        String hiepkhach = "HIEPKHACH";
        String phapsunguyento = "PHAPSUNGUYENTO";
        String bacthayphaosung = "BACTHAYPHAOSUNG";
        String mucsu = "MUCSU";

        // Chiến binh
        skillsList.add(new HiepKhachSkills("Xiên Liên", 10,1, 5,10, hiepkhach, getSkillLevel("Xiên Liên"), 5));
        skillsList.add(new HiepKhachSkills("Đâm Liên Chớp", 15,1, 10,10, hiepkhach, getSkillLevel("Đâm Liên Chớp"), 5));
        skillsList.add(new HiepKhachSkills("Ngân Quang Lạc Nhẫn", 18,1, 10,1, hiepkhach, getSkillLevel("Ngân Quang Lạc Nhẫn"), 5));
        // Mage
        skillsList.add(new PhapSuNguyenToSkills("Vòng Quang Điện", 10,1, 1,1, phapsunguyento, getSkillLevel("Vòng Quang Điện"), 5));
        skillsList.add(new PhapSuNguyenToSkills("Hoả Diễm Bạo Đạn", 12,1, 5,1, phapsunguyento, getSkillLevel("Hoả Diễm Bạo Đạn"), 5));
        skillsList.add(new PhapSuNguyenToSkills("Băng Sương Tuyết Cầu", 15,1, 5,1, phapsunguyento, getSkillLevel("Băng Sương Tuyết Cầu"), 5));
        skillsList.add(new PhapSuNguyenToSkills("Ám Dạ Phi Ảnh", 20,1, 1,1, phapsunguyento, getSkillLevel("Ám Dạ Phi Ảnh"), 5));

        //bacthayphaosung
        skillsList.add(new BacThayPhaoSungSkills("Bạt Kích", 10,1, 3,1, bacthayphaosung, getSkillLevel("Bạt Kích"), 5));
        // Thêm các kỹ năng khác nếu cần
        //mucsu
        skillsList.add(new MucSuSkills("Thuật Hồi Máu Mini", 10, 0, 3, 3, mucsu, getSkillLevel("Thuật Hồi Máu Mini"), 5));
        skillsList.add(new MucSuSkills("Thuật Trị Liệu Mini", 10, 0, 5, 4, mucsu, getSkillLevel("Thuật Trị Liệu Mini"), 5));
        skillsList.add(new MucSuSkills("Ánh Sáng Phước Lành", 10, 0, 5, 4, mucsu, getSkillLevel("Ánh Sáng Phước Lành"), 5));
        skillsList.add(new MucSuSkills("Thánh Trừng", 10, 2, 40, 4, mucsu, getSkillLevel("Thánh Trừng"), 5));
        skillsList.add(new MucSuSkills("Lời Nguyện Cầu", 10, 0, 1, 4, mucsu, getSkillLevel("Lời Nguyện Cầu"), 5));
        skillsList.add(new MucSuSkills("Sóng Ánh Sáng",  10, 0, 1, 4, mucsu, getSkillLevel("Thah Giá Trảm"), 5));
        skillsList.add(new MucSuSkills("Ngọn Lửa Thần Thánh",   10, 0, 1, 4, mucsu, getSkillLevel("Ngọn Lửa Thần Thánh"), 5));
        skillsList.add(new MucSuSkills("Hồi Sinh",   10, 0, 1, 4, mucsu, getSkillLevel("Hồi Sinh"), 5));
    }

    public static List<Skill> getSkillsList(){
        return skillsList;
    }

    public long useSkill(Player player, int skillIndex, int hotbarSlot) {
        if (skillIndex < 0 || skillIndex >= skillsList.size() || hotbarSlot < 0 || hotbarSlot >= 9) {
            return -1; // Trả về -1 nếu index không hợp lệ
        }

        Skill skill = skillsList.get(skillIndex);

        // Kiểm tra trạng thái kỹ năng
        if (!skill.canActiveSkill(player)) {
            //player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return -1;
        }

        // Kiểm tra nếu kỹ năng bị khóa
        if (isSkillLocked(player)) {
            player.sendMessage("Bi khoa roi, test cc");
            return -1;
        }

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int manaCost = skill.getMana();
        int playerMana = playerData.getCURRENTMP();

        // Kiểm tra nếu người chơi đủ mana
        if (playerMana < manaCost) {
            player.sendMessage("Bạn không đủ mana để sử dụng kỹ năng này."); // Thông báo cho người chơi nếu không đủ mana
            return -1;
        }

        // Trừ mana của người chơi
        playerData.setCURRENTMP(playerMana - manaCost);

        // Nếu kỹ năng không có cooldown, thực hiện kỹ năng và đặt cooldown
        if (!hasCooldown(player, skill.getName())) {
            skill.use(player);
            long cooldown = skill.getCooldown();
            setCooldown(player, skill.getName(), cooldown);

            // Cập nhật số lượng item stack trên hotbar với số cooldown
            updateItemStack(player, skill, cooldown, hotbarSlot);

            // Tạo một BukkitRunnable để cập nhật lại lore sau mỗi khoảng thời gian nhất định
            BukkitRunnable updateLoreTask = new BukkitRunnable() {
                @Override
                public void run() {
                    long remainingCooldown = getRemainingCooldown(player, skill.getName());
                    if (remainingCooldown > 0) {
                        updateItemStack(player, skill, remainingCooldown, hotbarSlot);
                    } else {
                        cancel(); // Dừng cập nhật nếu cooldown đã kết thúc
                    }
                }
            };
            updateLoreTask.runTaskTimer(plugin, 20L, 20L); // Cập nhật sau mỗi giây
        } else {
            // Trả về thời gian cooldown còn lại nếu kỹ năng đang cooldown
            return getRemainingCooldown(player, skill.getName());
        }

        // Trả về thời gian cooldown của kỹ năng
        return skill.getCooldown();
    }


    private void updateItemStack(Player player, Skill skill, long cooldown, int hotbarSlot) {
        ItemStack[] contents = player.getInventory().getContents();
        ItemStack skillItem = contents[hotbarSlot]; // Lấy item từ slot hotbar

        if (skillItem == null || !skillItem.hasItemMeta()) {
            return; // Nếu không có item hoặc không có metadata thì không làm gì cả
        }

        ItemMeta meta = skillItem.getItemMeta();
        if (meta == null) {
            return; // Nếu không có item meta thì không làm gì cả
        }

        meta.setDisplayName(skill.getName());

        // Lấy lore cũ
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }

        // Loại bỏ lore cũ liên quan đến cooldown
        List<String> newLore = new ArrayList<>();
        for (String line : lore) {
            if (!line.startsWith("Cooldown:")) {
                newLore.add(line);
            }
        }

        // Hiển thị lore dựa trên thời gian cooldown
        String cooldownLore;
        if (cooldown <= 0) {
            cooldownLore = "Cooldown: Sẵn sàng";
        } else {
            cooldownLore = "Cooldown: " + cooldown + " giây";
        }

        // Thêm lore mới vào cuối danh sách lore
        newLore.add(cooldownLore);

        // Thiết lập lại lore cho item
        meta.setLore(newLore);
        skillItem.setItemMeta(meta);

        // Cập nhật số lượng item trong hotbar
        // Chỉ cần cập nhật số lượng item nếu cooldown còn lại lớn hơn 0
        if (cooldown > 0) {
            skillItem.setAmount((int) cooldown);
            player.getInventory().setItem(hotbarSlot, skillItem);
        }
    }


    // Phương thức để kiểm tra xem một kỹ năng có trong cooldown không
    public boolean hasCooldown(Player player, String skillName) {
        if (!cooldowns.containsKey(player) || !cooldowns.get(player).containsKey(skillName)) {
            return false;
        }
        long cooldownTime = cooldowns.get(player).get(skillName);
        long currentTime = System.currentTimeMillis();
        return cooldownTime > currentTime;
    }

    public void setCooldown(Player player, String skillName, long cooldown) {
        Map<String, Long> playerCooldowns = cooldowns.computeIfAbsent(player, k -> new HashMap<>());
        long currentTime = System.currentTimeMillis();
        long cooldownTime = currentTime + (cooldown * 1000);
        playerCooldowns.put(skillName, cooldownTime);
    }

    public void removeCooldown(Player player) {
        cooldowns.remove(player);
    }

    public long getRemainingCooldown(Player player, String skillName) {
        if (!cooldowns.containsKey(player) || !cooldowns.get(player).containsKey(skillName)) {
            return 0; // Trả về 0 nếu không có cooldown hoặc không có cooldown cho kỹ năng này
        }
        long cooldownTime = cooldowns.get(player).get(skillName);
        long currentTime = System.currentTimeMillis();
        long remainingTime = cooldownTime - currentTime;
        return remainingTime > 0 ? remainingTime / 1000 : 0; // Chia cho 1000 để chuyển từ milliseconds thành giây
    }

    public static boolean isSkillItem(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return false;
        }

        // Kiểm tra xem display name của ItemStack có trùng với tên của bất kỳ skill nào hay không
        for (Skill skill : getSkillsList()) {
            if (meta.getDisplayName().equals(skill.getName())) {
                return true;
            }
        }

        return false;
    }

    // Phương thức để lấy ra skill từ một ItemStack
    public static Skill getSkillFromItem(ItemStack itemStack) {
        if (!isSkillItem(itemStack)) {
            return null;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return null;
        }

        // Tìm skill tương ứng với display name của ItemStack
        for (Skill skill : getSkillsList()) {
            if (meta.getDisplayName().equals(skill.getName())) {
                return skill;
            }
        }

        return null;
    }

    public static Skill getSkillByName(String name) {
        for (Skill skill : skillsList) {
            if (skill.getName().equals(name)) {
                return skill;
            }
        }
        return null; // Trả về null nếu không tìm thấy kỹ năng nào có tên tương ứng
    }

    public static int getSkillLevel(String skillName) {
        for (Skill skill : skillsList) {
            if (skill.getName().equals(skillName)) {
                return skill.getLevel();
            }
        }
        return -1; // Hoặc giá trị mặc định khác phù hợp nếu không tìm thấy kỹ năng
    }

    public static int getMaxSkillLevel(String skillName) {
        int maxLevel = 0; // Khởi tạo maxLevel bằng 0
        for (Skill skill : skillsList) {
            if (skill.getName().equals(skillName)) {
                maxLevel = skill.getmaxLevel();
            }
        }
        return maxLevel;
    }

    public static void lockAllSkills(Player player, long durationMillis) {
        // Cập nhật thời gian hết hạn
        long expireTime = System.currentTimeMillis() + durationMillis;
        lockExpireTimes.put(player, expireTime);
        lockedPlayers.add(player);

        // Debug thông tin khóa
        Bukkit.getLogger().info("Locked skills for player " + player.getName() + " until " + expireTime);

        // Tạo một task để tự động mở khóa sau thời gian hết hạn
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> unlockAllSkills(player), durationMillis / 50L); // Chia cho 20 để chuyển mili giây thành ticks
    }

    // Mở khóa tất cả kỹ năng của người chơi
    public static void unlockAllSkills(Player player) {
        // Debug thông tin mở khóa
        Bukkit.getLogger().info("Unlocking skills for player " + player.getName());

        lockedPlayers.remove(player);
        lockExpireTimes.remove(player);
    }

    // Kiểm tra xem người chơi có đang bị khóa không
    public static boolean isSkillLocked(Player player) {
        // Kiểm tra thời gian hết hạn
        Long expireTime = lockExpireTimes.get(player);

        if (expireTime != null) {
            // Debug thông tin hết hạn
            Bukkit.getLogger().info("Checking lock for player " + player.getName() + ": expireTime = " + expireTime);

            if (System.currentTimeMillis() > expireTime) {
                // Thời gian khóa đã hết, mở khóa
                unlockAllSkills(player);
                return false;
            }
        }

        // Debug thông tin trạng thái khóa
        boolean isLocked = lockedPlayers.contains(player);
        Bukkit.getLogger().info("Player " + player.getName() + " is " + (isLocked ? "locked" : "not locked"));

        return isLocked;
    }


    public static int healAmout(Player player, int baseHeal, double Factor){
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int playerAP = playerData.getStats().getAP();

        double sqrtAP = Math.sqrt(playerAP);
        double additionalHeal = sqrtAP * Factor;

        int addiotionalHealInt = (int) Math.floor(additionalHeal);
        int totalHeal = baseHeal + addiotionalHealInt;

        return totalHeal;
    }

    public static boolean isSkillActive(String skillName) {
        return skillStatus.getOrDefault(skillName, false);
    }

    public static void setSkillActive(String skillName, boolean isActive) {
        skillStatus.put(skillName, isActive);
    }
}
