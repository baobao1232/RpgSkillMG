package king.rpgtest.SkillSystem;

import king.rpgtest.Class.BacThayPhaoSung.BacThayPhaoSungSkills;
import king.rpgtest.Class.KiSi.KiSiSkills;
import king.rpgtest.Class.KiemKhach.KiemKhachSkills;
import king.rpgtest.Class.MucSu.MucSuSkills;
import king.rpgtest.Class.Newbie.NewbieSkills;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToSkills;
import king.rpgtest.Class.ThuatSi.ThuatSiSkills;
import king.rpgtest.Class.TrieuHoiSu.TrieuHoiSuSkills;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Buff.Buff;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SkillManager {
    private final JavaPlugin plugin;
    private static final List<Skill> skillsList = new ArrayList<>();
    private static final Map<Player, Map<String, Long>> cooldowns = new HashMap<>(); // Lưu trữ cooldown của mỗi kỹ năng cho mỗi người chơi
    private static final Set<Player> lockedPlayers = new HashSet<>();
    private static final Map<String, Boolean> skillStatus = new HashMap<>();
    private static final Map<Player, Long> lockExpireTimes = new HashMap<>();
    private static HashMap<LivingEntity, ArmorStand> stunDisplays = new HashMap<>();
    private static final Map<LivingEntity, ItemDisplay> freezeDisplays = new HashMap<>();
    private static final Map<LivingEntity, ItemDisplay> troichanDisplays = new HashMap<>();
    private static final Map<LivingEntity, ItemDisplay> nguDisplays = new HashMap<>();

    public SkillManager(JavaPlugin plugin){
        this.plugin = plugin;
        initializeSkills();
    }

    private static void initializeSkills(){
        String kiemkhach = "KIEMKHACH";
        String phapsunguyento = "PHAPSUNGUYENTO";
        String thuatsi = "THUATSI";
        String bacthayphaosung = "BACTHAYPHAOSUNG";
        String mucsu = "MUCSU";
        String trieuhoisu = "TRIEUHOISU";
        String kisi = "KISI";
        String newbie = "NEWBIE";
        // Newbie
        skillsList.add(new NewbieSkills("Chấn Động", 1,1, 1,1, newbie, 1, 5));
        skillsList.add(new NewbieSkills("Xung Kích", 1,1, 1,1, newbie, 1, 5));
        skillsList.add(new NewbieSkills("Thuật Hồi Máu", 1,1, 1,1, newbie, 1, 5));
        // kiem khach
        skillsList.add(new KiemKhachSkills("Xiên Liên", 10,5, 5,3, kiemkhach, 1, 5));
        skillsList.add(new KiemKhachSkills("Đâm Liên Chớp", 15,3, 10,7, kiemkhach, 1, 4));
        skillsList.add(new KiemKhachSkills("Hồi Phong Thức", 22,5, 13,12, kiemkhach, 1, 3));
        skillsList.add(new KiemKhachSkills("Kiếm Định Thiên Hạ",  25,0, 60,20, kiemkhach, 1, 5));
        skillsList.add(new KiemKhachSkills("Ngân Quang Lạc Nhẫn", 29,7, 15,17, kiemkhach, 1, 3));
        skillsList.add(new KiemKhachSkills("Lưu Tinh Thức", 33,0, 15,20, kiemkhach, 1, 5));
        skillsList.add(new KiemKhachSkills("Rút Đao Trảm",  35,5, 13,15, kiemkhach, 1, 5));
        skillsList.add(new KiemKhachSkills("Kiếm Vũ Tinh Thông",  39,0, 0,0, kiemkhach, 1, 5));
        skillsList.add(new KiemKhachSkills("Tam Đoạn Trảm",  43,5, 23,15, kiemkhach, 1, 5));
        skillsList.add(new KiemKhachSkills("Lưỡi Kiếm Bão Táp",  49,7, 30,25, kiemkhach, 1, 3));
        // Mage
        skillsList.add(new PhapSuNguyenToSkills("Vòng Quang Điện", 10,1, 1,1, phapsunguyento, 1, 5));
        skillsList.add(new PhapSuNguyenToSkills("Hoả Diễm Bạo Đạn", 12,1, 5,1, phapsunguyento, 1, 5));
        skillsList.add(new PhapSuNguyenToSkills("Ám Dạ Phi Ảnh", 20,1, 1,1, phapsunguyento, 1, 5));
        skillsList.add(new PhapSuNguyenToSkills("Chuyên Tâm Toàn Phần", 1,0, 1,1, phapsunguyento, 1, 1));
        skillsList.add(new PhapSuNguyenToSkills("Dịch Chuyển", 1,0, 1,1, phapsunguyento, 1, 1));
        skillsList.add(new PhapSuNguyenToSkills("Địa Ngục Sấm Sét", 1,0, 1,1, phapsunguyento, 1, 1));
        skillsList.add(new PhapSuNguyenToSkills("Không Độ Tuyệt Đối", 1,0, 1,1, phapsunguyento, 1, 1));
        skillsList.add(new PhapSuNguyenToSkills("Liệt Diễm Xung Kích", 1,0, 1,1, phapsunguyento, 1, 1));
        //bacthayphaosung
        skillsList.add(new BacThayPhaoSungSkills("Bạt Kích", 10,5, 5,3, bacthayphaosung, 1, 5));
        skillsList.add(new BacThayPhaoSungSkills("Pháo Chống Tank", 15,3, 7,3, bacthayphaosung, 1, 5));
        skillsList.add(new BacThayPhaoSungSkills("Cơn Thịnh Nộ", 18,0,10,5, bacthayphaosung, 1, 3));
        skillsList.add(new BacThayPhaoSungSkills("Đạn Liên Hoàn", 25,3,13,8, bacthayphaosung, 1, 5));
        skillsList.add(new BacThayPhaoSungSkills("Khống Chế Hoả Lực", 30,0,20,15, bacthayphaosung, 1, 4));
        skillsList.add(new BacThayPhaoSungSkills("Pháo Canon", 33,5,10,5, bacthayphaosung, 1, 3));
        skillsList.add(new BacThayPhaoSungSkills("Khí Thế Bùng Nổ", 35,0,0,0, bacthayphaosung, 1, 5));
        skillsList.add(new BacThayPhaoSungSkills("Pháo Đóng Băng", 38,0,15,10, bacthayphaosung, 1, 3));
        skillsList.add(new BacThayPhaoSungSkills("Pháo Hoả Tiễn", 40,5,30,12, bacthayphaosung, 1, 5));
        skillsList.add(new BacThayPhaoSungSkills("Pháo Trọng Lực", 43,1,1,1, bacthayphaosung, 1, 1));
        skillsList.add(new BacThayPhaoSungSkills("Nhiệt Cảm Phi Đạn", 45,7,33,15, bacthayphaosung, 1, 3));

        //mucsu
        skillsList.add(new MucSuSkills("Sóng Ánh Sáng",  10, 5, 5, 4, mucsu, 1, 5));
        skillsList.add(new MucSuSkills("Hào Quang Hộ Mệnh", 13, 0, 15, 7, mucsu, 1, 3));
        skillsList.add(new MucSuSkills("Thánh Quang Trị Liệu", 17, 0, 19, 12, mucsu, 1, 6));
        skillsList.add(new MucSuSkills("Thiên Phạt", 25, 7, 27, 20, mucsu, 1, 5));
        skillsList.add(new MucSuSkills("Ánh Sáng Phước Lành", 29, 0, 25, 29, mucsu, 1, 7));
        skillsList.add(new MucSuSkills("Lời Chúc Phúc Của Thần", 35, 0, 32, 30, mucsu, 1, 3));
        skillsList.add(new MucSuSkills("Linh Hồn Bất Diệt",   39, 0, 64, 60, mucsu, 1, 2));
        skillsList.add(new MucSuSkills("Khúc Hát Ru Nữ Thần",   42, 0, 40, 39, mucsu, 1 , 4));
        skillsList.add(new MucSuSkills("Ngọn Lửa Thần Thánh",   45, 0, 47, 50, mucsu, 1, 5));
        skillsList.add(new MucSuSkills("Thánh Quang",51, 13, 64, 70, mucsu, 1 , 5));

        //trieuhoisu
        skillsList.add(new TrieuHoiSuSkills("Triệu Hồi Sói",1, 0, 1, 4, trieuhoisu, 1 , 5));

        //kisi
        skillsList.add(new KiSiSkills("Lạc Phượng Kích",1, 1, 1, 1, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Thuẫn Kích",1, 1, 1, 1, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Gầm Rú",1, 1, 1, 1, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Khiêu Khích",1, 1, 1, 1, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Anh Dũng Bật Nhảy",1, 1, 1, 1, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Thuẫn Phản",1, 1, 1, 1, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Cố Thủ",20, 0, 0, 0, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Phản Công Bão Táp",1, 1, 20, 1, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Tinh Thần Kị Sĩ",1, 1, 1, 1, kisi, 1 , 5));
        skillsList.add(new KiSiSkills("Tĩnh Như Nước Đọng",1, 1, 1, 1, kisi, 1 , 5));

        //thuatsi
        skillsList.add(new ThuatSiSkills("Tâm Thức Siêu Việt",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("Bóng Lửa",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("Làn Sóng Hắc Ám",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("Tứ Tinh Lao Quang",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("Mũi Tên Nguyền Rủa",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("Mũi Tên Rút Máu",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("Quỷ Ám",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("Thuật Hút Máu",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("U Hồn Đeo Bám",1, 1, 1, 1, thuatsi, 1 , 5));
        skillsList.add(new ThuatSiSkills("Cánh Cửa Tử Vong",1, 1, 1, 1, thuatsi, 1 , 5));
    }

    public static List<Skill> getSkillsList(){
        return skillsList;
    }

    public long useSkill(Player player, int skillIndex, int hotbarSlot) {
        if (skillIndex < 0 || skillIndex >= skillsList.size() || hotbarSlot < 0 || hotbarSlot >= 9) {
            return -1;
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
//            player.sendMessage("Skill: " + skill.getName());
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


//    private void updateItemStack(Player player, Skill skill, long cooldown, int hotbarSlot) {
//        ItemStack[] contents = player.getInventory().getContents();
//        ItemStack skillItem = contents[hotbarSlot]; // Lấy item từ slot hotbar
//
//        if (skillItem == null || !skillItem.hasItemMeta()) {
//            return; // Nếu không có item hoặc không có metadata thì không làm gì cả
//        }
//
//        ItemMeta meta = skillItem.getItemMeta();
//        if (meta == null) {
//            return; // Nếu không có item meta thì không làm gì cả
//        }
//
//        // Giữ lại tên hiển thị cũ
//        String currentDisplayName = meta.getDisplayName();
//
//        // Lấy mã màu từ tên hiển thị cũ (nếu có)
//        String color = ChatColor.getLastColors(currentDisplayName); // Lấy màu cuối cùng từ tên hiện tại
//        String coloredDisplayName = color + skill.getName(); // Ghép màu với tên mới
//
//        // Cập nhật tên hiển thị mới với màu sắc giữ lại
//        meta.setDisplayName(coloredDisplayName);
//
//        // Lấy lore cũ
//        List<String> lore = meta.getLore();
//        if (lore == null) {
//            lore = new ArrayList<>();
//        }
//
//        // Loại bỏ lore cũ liên quan đến cooldown
//        List<String> newLore = new ArrayList<>();
//        for (String line : lore) {
//            if (!line.startsWith("Cooldown:")) { // Nếu dòng không bắt đầu bằng "Cooldown:"
//                newLore.add(line); // Thêm dòng vào newLore
//            }
//        }
//
//        // Chỉ thêm lore cooldown nếu cooldown còn lại
//        if (cooldown > 0) {
//            String cooldownLore = "Cooldown: " + cooldown + " giây";
//            newLore.add(cooldownLore); // Thêm dòng cooldown mới vào lore
//        }
//
//        // Thiết lập lại lore cho item
//        meta.setLore(newLore);
//        skillItem.setItemMeta(meta);
//
//        // Cập nhật số lượng item trong hotbar
//        // Chỉ cần cập nhật số lượng item nếu cooldown còn lại lớn hơn 0
//        if (cooldown > 0) {
//            skillItem.setAmount((int) cooldown);
//            player.getInventory().setItem(hotbarSlot, skillItem);
//        }
//    }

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

        // Giữ lại tên hiển thị cũ
        String currentDisplayName = meta.getDisplayName();


        meta.setDisplayName(currentDisplayName);

        // Thiết lập lại item meta
        skillItem.setItemMeta(meta);

        // Chỉ cập nhật số lượng item trong hotbar nếu cooldown còn lại
        if (cooldown > 0) {
            skillItem.setAmount((int) cooldown);
        }

        // Cập nhật item trong hotbar
        player.getInventory().setItem(hotbarSlot, skillItem);
    }


    // Phương thức để kiểm tra xem một kỹ năng có trong cooldown không
    public boolean hasCooldown(Player player, String skillName) {
        String realname = extractName(skillName);
        if (!cooldowns.containsKey(player) || !cooldowns.get(player).containsKey(realname)) {
            return false;
        }
        long cooldownTime = cooldowns.get(player).get(realname);
        long currentTime = System.currentTimeMillis();
        return cooldownTime > currentTime;
    }

    public void setCooldown(Player player, String skillName, long cooldown) {
        String realname = extractName(skillName);
        Map<String, Long> playerCooldowns = cooldowns.computeIfAbsent(player, k -> new HashMap<>());
        long currentTime = System.currentTimeMillis();
        long cooldownTime = currentTime + (cooldown * 1000);
        playerCooldowns.put(realname, cooldownTime);
    }

    public void removeCooldown(Player player) {
        cooldowns.remove(player);
    }

    // Phương thức giả định để lấy tất cả kỹ năng
    private List<Skill> getAllSkills() {
        // Trả về danh sách tất cả kỹ năng
        return new ArrayList<>(); // Cần được thay thế bằng logic thực tế để lấy kỹ năng
    }

    public long getRemainingCooldown(Player player, String skillName) {
        String realname = extractName(skillName);
        if (!cooldowns.containsKey(player) || !cooldowns.get(player).containsKey(realname)) {
            return 0; // Trả về 0 nếu không có cooldown hoặc không có cooldown cho kỹ năng này
        }
        long cooldownTime = cooldowns.get(player).get(realname);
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

        // Lấy display name và loại bỏ màu sắc
        String displayName = ChatColor.stripColor(extractName(meta.getDisplayName()));

        // Kiểm tra xem display name có trùng với tên của bất kỳ skill nào hay không
        for (Skill skill : getSkillsList()) {
            if (displayName.equals(skill.getName())) {
                return true;
            }
        }

        return false;
    }

    public static Skill getSkillFromItem(ItemStack itemStack) {
        if (!isSkillItem(itemStack)) {
            return null;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return null;
        }

        String strippedName = ChatColor.stripColor(meta.getDisplayName());

        for (Skill skill : getSkillsList()) {
            if (strippedName.equals(skill.getName())) {
                return skill;
            }
        }

        return null;
    }


    public static Skill getSkillByName(String name) {
        if (name == null || name.isEmpty()) {
            return null; // Trả về null nếu tên không hợp lệ
        }

        String strippedName = ChatColor.stripColor(extractName(name)); // Loại bỏ màu sắc khỏi tên tìm kiếm

        for (Skill skill : skillsList) {
            if (skill != null && skill.getName() != null &&
                    ChatColor.stripColor(skill.getName()).equals(strippedName)) {
                return skill; // Trả về kỹ năng nếu tên không có màu sắc giống nhau
            }
        }
        return null; // Trả về null nếu không tìm thấy kỹ năng nào có tên tương ứng
    }

    public static int getMaxSkillLevel(String skillName) {
        int maxLevel = 0; // Khởi tạo maxLevel bằng 0
        String strippedName = ChatColor.stripColor(extractName(skillName));

        for (Skill skill : skillsList) {
            if (skill != null && skill.getName() != null && ChatColor.stripColor(skill.getName()).equals(strippedName)){
                maxLevel = skill.getmaxLevel();
            }
        }
        return maxLevel;
    }

    //Debuff

    public static void lockAllSkills(Player player, long durationSeconds) {
        // Chuyển đổi từ giây sang mili giây
        long durationMillis = durationSeconds * 1000L;

        // Tính thời gian hết hạn
        long expireTime = System.currentTimeMillis() + durationMillis;
        lockExpireTimes.put(player, expireTime);
        lockedPlayers.add(player);

        // Debug thông tin khóa
        Bukkit.getLogger().info("Locked skills for player " + player.getName() + " until " + expireTime);

        Buff khoaSkill = new Buff("Câm Lặng", "None", 0, (int) durationSeconds, Buff.BuffType.DEBUFF);
        khoaSkill.apply(player);

        // Chuyển đổi mili giây sang ticks
        long ticks = durationMillis / 50L;

        // Tạo một task để tự động mở khóa sau thời gian hết hạn
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
            unlockAllSkills(player);  // Mở khóa kỹ năng
            khoaSkill.remove(player); // Xóa buff "Câm Lặng"
        }, ticks);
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
    //choang
    private static void createStunDisplay(LivingEntity entity) {
        // Lấy vị trí của entity và thêm 1 khối lên trên để hiển thị ở khoảng giữa entity
        Location location = entity.getLocation().add(0, 0, 0); // Cộng thêm 1 đơn vị để không chồng lên entity

        // Tạo một ArmorStand tại vị trí đã xác định
        ArmorStand armorStand = (ArmorStand) entity.getWorld().spawn(location, ArmorStand.class);

        // Thiết lập thuộc tính của ArmorStand
        armorStand.setGravity(false); // Không bị rơi
        armorStand.setMarker(true); // Đặt để armor stand không bị va chạm
        armorStand.setInvisible(true); // Ẩn armor stand

        // Tạo item Paper với model data ID là 19962
        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta meta = paperItem.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(19962); // Set model data ID
            paperItem.setItemMeta(meta);
        }

        // Đặt item Paper vào tay chính của ArmorStand
        armorStand.getEquipment().setHelmet(paperItem);

        // Lưu ArmorStand vào HashMap (sử dụng LivingEntity làm key)
        stunDisplays.put(entity, armorStand);

        // Tạo hiệu ứng quay vòng vòng
        new BukkitRunnable() {
            private float angle = 0; // Góc quay ban đầu

            @Override
            public void run() {
                // Kiểm tra nếu ArmorStand không tồn tại hoặc entity đã bị xóa khỏi stunDisplays
                if (!stunDisplays.containsKey(entity) || !armorStand.isValid()) {
                    this.cancel(); // Dừng runnable
                    return;
                }

                // Cập nhật vị trí và góc quay
                angle -= 5; // Giảm góc quay (quay ngược chiều kim đồng hồ)
                if (angle < 0) angle += 360; // Reset góc khi nhỏ hơn 0

                Location newLocation = armorStand.getLocation();
                newLocation.setYaw(angle); // Đặt hướng quay
                armorStand.teleport(newLocation); // Cập nhật vị trí của ArmorStand
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Chạy mỗi 2 tick (0.1 giây)
    }

    // Phương thức gỡ bỏ ItemDisplay
    private static void removeStunDisplay(LivingEntity target) {
        ArmorStand armorStand = stunDisplays.remove(target); // Lấy ArmorStand từ stunDisplays
        if (armorStand != null) {
            armorStand.remove(); // Xóa ArmorStand khỏi thế giới
        }
    }

    // Phương thức applyStun (như đã đề cập trước đó)
    public static void applyStun(LivingEntity target, long timeinSeconds) {
        createStunDisplay(target);
        Buff Stun = new Buff("Choáng", "None", 0,(int) timeinSeconds, Buff.BuffType.DEBUFF);

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;
            lockAllSkills(player, timeinSeconds); // Khóa kỹ năng
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, (int) timeinSeconds * 20, 1, false, false)); // Thêm hiệu ứng mù
            Stun.apply(player);
        } else {
            target.setAI(false); // Tắt AI cho mob
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    unlockAllSkills(player); // Mở khóa kỹ năng
                    player.removePotionEffect(PotionEffectType.BLINDNESS); // Xóa hiệu ứng mù
                    Stun.remove(player);
                } else {
                    target.setAI(true);
                }
                removeStunDisplay(target);
            }
        }.runTaskLater(Main.getPlugin(), timeinSeconds * 20L);
    }
    //dong bang
    private static void createFreezeDisplay(LivingEntity target) {
        Location location = target.getLocation().add(0, 0, 0);
        ItemDisplay itemDisplay = (ItemDisplay) target.getWorld().spawn(location, ItemDisplay.class);
        ItemStack itemStack = new ItemStack(Material.PAPER); // Item hiển thị là băng
        ItemMeta meta = itemStack.getItemMeta();
        if(meta != null){
            meta.setCustomModelData(1311501);
            itemStack.setItemMeta(meta); // Gán lại item meta đã cập nhật
        }
        itemDisplay.setItemStack(itemStack);
        itemDisplay.setCustomName("Đóng Băng!");
        itemDisplay.setCustomNameVisible(true);
        itemDisplay.setTransformation(new Transformation(
                new Vector3f(0, 0, 0), // Vị trí (offset)
                new Quaternionf(),      // Xoay
                new Vector3f(1.5f, 1.5f, 1.5f), // Tăng kích thước
                new Quaternionf()       // Xoay bổ sung (không cần thiết ở đây)
        ));


        freezeDisplays.put(target, itemDisplay);
    }

    // Xóa hiển thị đóng băng trên đầu mục tiêu
    private static void removeFreezeDisplay(LivingEntity target) {
        ItemDisplay itemDisplay = freezeDisplays.remove(target);
        if (itemDisplay != null) {
            itemDisplay.remove();
        }
    }

    public static void applyFreeze(LivingEntity target, long durationMillis) {
        createFreezeDisplay(target); // Tạo hiển thị đóng băng trên đầu
        Buff Freeze = new Buff("Đóng Băng", "none", 0, (int) durationMillis, Buff.BuffType.DEBUFF);

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;
            player.setFreezeTicks((int) (durationMillis * 20)); // Đóng băng người chơi
            Freeze.apply(target);
            lockAllSkills(player, durationMillis); // Khóa kỹ năng
        } else {
            target.setAI(false); // Tắt AI cho mob
        }

        // Kết thúc hiệu ứng đóng băng sau thời gian
        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    unlockAllSkills(player);
                    Freeze.remove(player);
                } else {
                    target.setAI(true); // Bật lại AI cho mob
                }
                removeFreezeDisplay(target); // Xóa hiển thị đóng băng
            }
        }.runTaskLater(Main.getPlugin(), durationMillis * 20L);
    }
    //troi chan
    private static void createTroiChanDisplay(LivingEntity target) {
        Location location = target.getLocation().add(0, 0, 0);
        ItemDisplay itemDisplay = (ItemDisplay) target.getWorld().spawn(location, ItemDisplay.class);
        ItemStack itemStack = new ItemStack(Material.PAPER); // Item hiển thị là băng
        ItemMeta meta = itemStack.getItemMeta();
        if(meta != null){
            meta.setCustomModelData(19963);
            itemStack.setItemMeta(meta); // Gán lại item meta đã cập nhật
        }
        itemDisplay.setItemStack(itemStack);
        itemDisplay.setCustomName("Trói Chân!");
        itemDisplay.setCustomNameVisible(true);
        troichanDisplays.put(target, itemDisplay);
    }

    // Xóa hiển thị đóng băng trên đầu mục tiêu
    private static void removeTroiChanDisplay(LivingEntity target) {
        ItemDisplay itemDisplay = troichanDisplays.remove(target);
        if (itemDisplay != null) {
            itemDisplay.remove();
        }
    }

    public static void applyTroiChan(LivingEntity target, long durationMillis) {
        createTroiChanDisplay(target);
        Buff troiChan = new Buff("Trói Chân", "none", 0, (int) durationMillis, Buff.BuffType.DEBUFF);

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;
            troiChan.apply(player);
        } else {
            target.setAI(false); // Tắt AI cho mob
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    troiChan.remove(player);
                } else {
                    target.setAI(true); // Bật lại AI cho mob
                }
                removeTroiChanDisplay(target); // Xóa hiển thị đóng băng
            }
        }.runTaskLater(Main.getPlugin(), durationMillis * 20L);
    }

    //ngu
    private static void createNguDisplay(LivingEntity target) {
        Location location = target.getLocation().add(0, 0, 0);
        ItemDisplay itemDisplay = (ItemDisplay) target.getWorld().spawn(location, ItemDisplay.class);
        ItemStack itemStack = new ItemStack(Material.PAPER); // Item hiển thị là băng
        ItemMeta meta = itemStack.getItemMeta();
        if(meta != null){
            meta.setCustomModelData(19963);
            itemStack.setItemMeta(meta); // Gán lại item meta đã cập nhật
        }
        itemDisplay.setItemStack(itemStack);
        itemDisplay.setCustomName("Ngủ!");
        itemDisplay.setCustomNameVisible(true);
        nguDisplays.put(target, itemDisplay);
    }

    // Xóa hiển thị đóng băng trên đầu mục tiêu
    private static void removeNguDisplay(LivingEntity target) {
        ItemDisplay itemDisplay = nguDisplays.remove(target);
        if (itemDisplay != null) {
            itemDisplay.remove();
        }
    }

    public static void applyNgu(LivingEntity target, long durationMillis) {
        createNguDisplay(target);
        Buff ngu = new Buff("Ngủ", "none", 0, (int) durationMillis, Buff.BuffType.DEBUFF);

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;
            ngu.apply(player);
            lockAllSkills(player, durationMillis); // Khóa kỹ năng
        } else {
            target.setAI(false); // Tắt AI cho mob
        }
        target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, (int) durationMillis * 20, 5)); // 200 ticks (10 giây), cấp độ 1
        target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, (int) durationMillis * 20, 5)); // 200 ticks (10 giây), cấp độ 0

        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    unlockAllSkills(player);
                    ngu.remove(player);
                } else {
                    target.setAI(true); // Bật lại AI cho mob
                }
                removeNguDisplay(target); // Xóa hiển thị đóng băng
            }
        }.runTaskLater(Main.getPlugin(), durationMillis * 20L);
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
        String realName = extractName(skillName);
        return skillStatus.getOrDefault(realName, false);
    }

    public static void setSkillActive(String skillName, boolean isActive) {
        String realName = extractName(skillName);
        skillStatus.put(realName, isActive);
    }

    public static LivingEntity getTargetEntity(Player player, double range) {
        // Lấy vị trí và hướng nhìn của player
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection().normalize();

        // Tính toán vị trí cuối cùng theo khoảng cách
        Location targetLocation = eyeLocation.clone().add(direction.multiply(range));

        // Quét các entity trong phạm vi của khoảng cách
        for (Entity entity : player.getWorld().getNearbyEntities(eyeLocation, range, range, range)) {
            // Kiểm tra xem entity có phải là LivingEntity không và không phải chính người chơi
            if (entity instanceof LivingEntity && entity != player) {
                LivingEntity livingEntity = (LivingEntity) entity;
                // Kiểm tra xem entity có nằm trên đường thẳng giữa player và vị trí cuối không
                if (isEntityInLineOfSight(eyeLocation, targetLocation, livingEntity)) {
                    return livingEntity; // Trả về entity đầu tiên nằm trên đường ngắm
                }
            }
        }
        return null; // Không có entity nào trong tầm ngắm
    }

    private static boolean isEntityInLineOfSight(Location start, Location end, LivingEntity entity) {
        // Kiểm tra nếu entity nằm trong vùng đường ngắm
        Location entityLocation = entity.getLocation();
        Vector lineToEntity = entityLocation.toVector().subtract(start.toVector());
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double dotProduct = lineToEntity.normalize().dot(direction);

        // Nếu dotProduct gần với 1 nghĩa là entity gần đường ngắm
        return dotProduct > 0.99;
    }

    public static LivingEntity LayTargetTrongTamNhin(Player player, double range) {
        // Sử dụng ray tracing để tìm thực thể sống
        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), // Vị trí mắt của player
                player.getEyeLocation().getDirection(), // Hướng nhìn của player
                range, // Khoảng cách ray trace
                entity -> entity instanceof LivingEntity && entity != player // Lọc chỉ lấy LivingEntity
        );

        if (result != null && result.getHitEntity() instanceof LivingEntity) {
            return (LivingEntity) result.getHitEntity(); // Trả về LivingEntity đầu tiên tìm thấy
        }

        return null; // Không có thực thể nào trong tầm nhìn
    }

    public static int tinhDmgSkill(Player player, int baseDamage, String nameSkill, double heSoLevel, LivingEntity target) {
        // Kiểm tra xem playerData có null không
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) {
            System.out.println("PlayerData is null. Cannot calculate skill damage.");
            return 0; // Trả về 0 nếu playerData là null
        }

        // Lấy cấp độ kỹ năng
        int skillLevel = playerData.getSkillLevel(SkillManager.extractName(nameSkill));
        if (skillLevel == 0) {
            System.out.println("Skill level is 0. No skill level data found.");
            return 0; // Trả về 0 nếu không tìm thấy cấp độ kỹ năng
        }

        String playerClass = playerData.getCLASS();
        int power;
        if (playerClass.equalsIgnoreCase("MUCSU") ||
                playerClass.equalsIgnoreCase("PHAPSUNGUYENTO") ||
                    playerClass.equalsIgnoreCase("THUATSI")){
            power = playerData.getStats().getAP();
        }else {
            power = playerData.getStats().getSTR();
        }
        int dex = playerData.getStats().getDEX();
        // Tính toán sát thương
        double damage = baseDamage + power + (skillLevel * heSoLevel);
        int finaldmg = PlayerUntil.crit(power, dex, (int) damage, target, "skill");
        // Trả về kết quả, ép kiểu về int
        return finaldmg;
    }

    public static Set<Material> passThroughBlocks = new HashSet<>(Arrays.asList(
            // Glass và các biến thể
            Material.GLASS, Material.GLASS_PANE, Material.WHITE_STAINED_GLASS, Material.WHITE_STAINED_GLASS_PANE,
            Material.BLACK_STAINED_GLASS, Material.BLACK_STAINED_GLASS_PANE, Material.BLUE_STAINED_GLASS,
            Material.BLUE_STAINED_GLASS_PANE, Material.BROWN_STAINED_GLASS, Material.BROWN_STAINED_GLASS_PANE,
            Material.CYAN_STAINED_GLASS, Material.CYAN_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS,
            Material.GRAY_STAINED_GLASS_PANE, Material.GREEN_STAINED_GLASS, Material.GREEN_STAINED_GLASS_PANE,
            Material.LIGHT_BLUE_STAINED_GLASS, Material.LIGHT_BLUE_STAINED_GLASS_PANE,
            Material.LIGHT_GRAY_STAINED_GLASS, Material.LIGHT_GRAY_STAINED_GLASS_PANE,
            Material.LIME_STAINED_GLASS, Material.LIME_STAINED_GLASS_PANE, Material.MAGENTA_STAINED_GLASS,
            Material.MAGENTA_STAINED_GLASS_PANE, Material.ORANGE_STAINED_GLASS, Material.ORANGE_STAINED_GLASS_PANE,
            Material.PINK_STAINED_GLASS, Material.PINK_STAINED_GLASS_PANE, Material.PURPLE_STAINED_GLASS,
            Material.PURPLE_STAINED_GLASS_PANE, Material.RED_STAINED_GLASS, Material.RED_STAINED_GLASS_PANE,
            Material.YELLOW_STAINED_GLASS, Material.YELLOW_STAINED_GLASS_PANE,

            // Fences và các biến thể
            Material.OAK_FENCE, Material.SPRUCE_FENCE, Material.BIRCH_FENCE, Material.JUNGLE_FENCE,
            Material.ACACIA_FENCE, Material.DARK_OAK_FENCE, Material.NETHER_BRICK_FENCE, Material.WARPED_FENCE,
            Material.CRIMSON_FENCE,

            // Walls và các biến thể
            Material.COBBLESTONE_WALL, Material.MOSSY_COBBLESTONE_WALL, Material.BRICK_WALL, Material.PRISMARINE_WALL,
            Material.RED_SANDSTONE_WALL, Material.MOSSY_STONE_BRICK_WALL, Material.GRANITE_WALL, Material.STONE_BRICK_WALL,
            Material.NETHER_BRICK_WALL, Material.SANDSTONE_WALL, Material.RED_NETHER_BRICK_WALL, Material.END_STONE_BRICK_WALL,
            Material.DIORITE_WALL, Material.BLACKSTONE_WALL, Material.POLISHED_BLACKSTONE_WALL,
            Material.POLISHED_BLACKSTONE_BRICK_WALL,

            // Các block bán trong suốt khác
            Material.IRON_BARS, Material.CHAIN, Material.COBWEB
    ));

    public static String extractName(String displayName) {
        // Loại bỏ các ký tự màu trong displayName
        String plainName = displayName.replaceAll("&[0-9a-fk-or]", "");

        // Biểu thức regex để bắt phần tên giữa các dấu ngoặc vuông
        String regex = "\\[SKILL\\] (.*?) \\[Mana";

        // Tạo pattern và matcher
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(plainName);

        // Kiểm tra và trả về kết quả nếu có match
        if (matcher.find()) {
            return matcher.group(1); // Lấy phần tên
        }

        return plainName; // Trả về displayName đã được xử lý nếu không tìm thấy
    }


    public static boolean onPhanDmg(Player target) {
            return PlayerDataListener.phanDmg.contains(target.getUniqueId());
    }

    public static boolean isTargetInParty(Player shooter, LivingEntity target) {
        // Kiểm tra xem mục tiêu có trong party không
        List<Player> partyMembers = PartyManager.getPartyMembers(shooter);
        return partyMembers.contains(target);
    }

    public static void gaydmgSkill(Player player, LivingEntity target, int finaldmg) {
        // Kiểm tra nếu mục tiêu có phản damage và áp dụng nó
        if (target instanceof Player) {
            Player targetPlayer = (Player) target;

            // Kiểm tra nếu người chơi có kỹ năng phản damage
            if (onPhanDmg(targetPlayer)) {
                // Phản lại sát thương cho caster
                int reflectedDmg = calculateReflectedDamage(finaldmg);
                player.damage(reflectedDmg); // Gây sát thương ngược lại cho caster
                PlayerDataManager.showHologram(player, "phandon", reflectedDmg); // Hiển thị hologram phản damage cho caster
                return; // Dừng lại, không gây sát thương cho target nữa
            }
        }

        // Nếu không có phản damage, tiến hành gây sát thương cho target
        target.damage(finaldmg);
        PlayerDataManager.showHologram(target, "attack", finaldmg);

        // Giảm độ bền của vũ khí
        ItemManager.setDurabilityItem(player, player.getItemInHand());

        // Kiểm tra và giảm độ bền của giáp nếu target là Player
        if (target instanceof Player) {
            ItemManager.reduceArmorDurability((Player) target);
        }
    }

    // Tính toán sát thương phản lại (có thể thay đổi công thức này tùy theo nhu cầu)
    public static int calculateReflectedDamage(int originalDamage) {
        // Giả sử phản damage chỉ phản lại 50% sát thương
        return (int) (originalDamage * 0.5);
    }

    public static void itemdisplaySkill(LivingEntity entity, Material material, int startModelID, int endModelID, int scale, int trucX, int trucY, int trucZ, int duration) {
        // Tạo ItemStack với Material và startModelID
        ItemStack itemstack = new ItemStack(material);
        ItemMeta meta = itemstack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(startModelID);
            itemstack.setItemMeta(meta);
        }

        // Lấy vị trí của entity
        Location location = entity.getLocation();

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        itemDisplay.setItemStack(itemstack);

        // Tạo đối tượng Transformation mới
        Transformation transformation = itemDisplay.getTransformation();
        Transformation newTransformation = new Transformation(
                transformation.getTranslation(),
                new Quaternionf().rotateX((float) Math.toRadians(trucX))
                        .mul(new Quaternionf().rotateY((float) Math.toRadians(trucY)))
                        .mul(new Quaternionf().rotateZ((float) Math.toRadians(trucZ))),
                new Vector3f(scale, scale, scale),
                transformation.getRightRotation()
        );
        itemDisplay.setTransformation(newTransformation);

        // Nếu duration > 0, chạy các BukkitRunnable
        if (duration > 0) {
            // Model ID update runnable
            BukkitRunnable modelUpdater = new BukkitRunnable() {
                int currentModelID = startModelID;
                int ticksElapsed = 0;

                @Override
                public void run() {
                    if (ticksElapsed >= duration * 20) {
                        cancel(); // Stop after duration
                        return;
                    }

                    if (currentModelID <= endModelID) {
                        ItemStack updatedItemStack = itemDisplay.getItemStack();
                        ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                        if (updatedMeta != null) {
                            updatedMeta.setCustomModelData(currentModelID);
                            updatedItemStack.setItemMeta(updatedMeta);
                            itemDisplay.setItemStack(updatedItemStack);
                        }
                        currentModelID++;
                    }
                    ticksElapsed += 2; // Increment every 2 ticks
                }
            };
            modelUpdater.runTaskTimer(Main.getPlugin(), 0L, 2L);

            // Smooth follow entity runnable
            BukkitRunnable positionUpdater = new BukkitRunnable() {
                int ticksElapsed = 0;

                @Override
                public void run() {
                    if (ticksElapsed >= duration * 20 || !entity.isValid() || !itemDisplay.isValid()) {
                        if (itemDisplay.isValid()) {
                            itemDisplay.remove(); // Cleanup
                        }
                        cancel();
                        return;
                    }

                    // Gắn vị trí ItemDisplay trực tiếp theo vị trí entity
                    Location entityLocation = entity.getLocation();
                    Location targetLocation = entityLocation.clone(); // Tạo bản sao để giữ nguyên góc quay
                    targetLocation.setPitch(0); // Loại bỏ ảnh hưởng của góc nhìn lên/xuống
                    targetLocation.setYaw(0); // Loại bỏ ảnh hưởng của góc xoay trái/phải
                    targetLocation.add(0, 1.0, 0); // Điều chỉnh để đặt phía trên entity
                    itemDisplay.teleport(targetLocation);

                    ticksElapsed += 1; // Increment every tick
                }
            };
            positionUpdater.runTaskTimer(Main.getPlugin(), 0L, 1L); // Cập nhật mỗi tick (mượt nhất)
        } else {
            // Immediate display and removal logic for duration == 0
            new BukkitRunnable() {
                int currentModelID = startModelID;

                @Override
                public void run() {
                    if (currentModelID > endModelID) {
                        // Xóa ItemDisplay khi đã đạt endModelID
                        itemDisplay.remove();
                        cancel();
                        return;
                    }

                    // Cập nhật model id cho itemstack
                    ItemStack updatedItemStack = itemDisplay.getItemStack();
                    ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                    if (updatedMeta != null) {
                        updatedMeta.setCustomModelData(currentModelID);
                        updatedItemStack.setItemMeta(updatedMeta);
                        itemDisplay.setItemStack(updatedItemStack);
                    }

                    // Tăng model id lên
                    currentModelID++;

                    Location newLocation = location.clone().add(0, 1.0, 0); // Tăng độ cao
                    itemDisplay.teleport(newLocation); // Di chuyển ItemDisplay đến vị trí mới
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi 1 tick (0.05 giây)
        }
    }

    public static void itemdisplaySkillbuff(Player player, Material material, int startModelID, int endModelID, int scale, int trucX, int trucY, int trucZ) {
        // Tạo ItemStack với Material và startModelID
        ItemStack itemstack = new ItemStack(material);
        ItemMeta meta = itemstack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(startModelID);
            itemstack.setItemMeta(meta);
        }

        // Lấy vị trí của player
        Location location = player.getLocation();

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        itemDisplay.setItemStack(itemstack);

        // Tạo đối tượng Transformation mới
        Transformation transformation = itemDisplay.getTransformation();

        // Điều chỉnh scale và xoay
        Transformation newTransformation = new Transformation(
                transformation.getTranslation(), // Giữ nguyên vị trí
                new Quaternionf().rotateX((float) Math.toRadians(trucX))
                        .mul(new Quaternionf().rotateY((float) Math.toRadians(trucY)))
                        .mul(new Quaternionf().rotateZ((float) Math.toRadians(trucZ))),
                new Vector3f(scale, scale, scale), // Cập nhật scale
                transformation.getRightRotation() // Giữ nguyên xoay phải
        );
        itemDisplay.setTransformation(newTransformation);

        // Chạy hiệu ứng thay đổi model id từ startModelID đến endModelID và nâng lên
        new BukkitRunnable() {
            int currentModelID = startModelID;
            double currentHeight = 0.0; // Khởi tạo độ cao ban đầu của ItemDisplay

            @Override
            public void run() {
                if (currentModelID > endModelID) {
                    // Xóa ItemDisplay khi đã đạt endModelID
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Cập nhật model id cho itemstack
                ItemStack updatedItemStack = itemDisplay.getItemStack();
                ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                if (updatedMeta != null) {
                    updatedMeta.setCustomModelData(currentModelID);
                    updatedItemStack.setItemMeta(updatedMeta);
                    itemDisplay.setItemStack(updatedItemStack);
                }

                // Tăng model id lên
                currentModelID++;

                // Nâng ItemDisplay lên dần dần (1 block mỗi lần nâng)
                currentHeight += 0.5; // Nâng lên nhanh chóng, bạn có thể điều chỉnh giá trị này nếu muốn chậm hơn hoặc nhanh hơn.
                Location newLocation = location.clone().add(0, currentHeight, 0); // Tăng độ cao
                itemDisplay.teleport(newLocation); // Di chuyển ItemDisplay đến vị trí mới
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi 1 tick (0.05 giây)
    }

}
