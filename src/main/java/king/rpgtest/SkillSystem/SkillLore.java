package king.rpgtest.SkillSystem;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkillLore {
    private static final Map<String, String[]> skillInfoMap = new HashMap<>();

    static {
        //Newbie
        skillInfoMap.put("Chấn Động", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Xung Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thuật Hồi Máu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        // BACTHAYPHAOSUNG
        skillInfoMap.put("Bạt Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Pháo Chống Tank", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Cơn Thịnh Nộ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Đạn Liên Hoàn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Pháo Canon", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Nhiệt Cảm Phi Đạn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Pháo Hoả Tiễn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Pháo Đóng Băng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Pháo Trọng Lực", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Khống Chế Hoả Lực", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Khí Thế Bùng Nổ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        //KIEMKHACH
        skillInfoMap.put("Xiên Liên", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Đâm Liên Chớp", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ngân Quang Lạc Nhẫn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Rút Đao Trảm", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("KIếm Vũ Tinh Thông", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Tam Đoạn Trảm", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Kiếm Định Thiên Hạ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Lưỡi Kiếm Bão Táp", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Hồi Phong Thức", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Lưu Tinh Thức", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        //PHAPSUNGUYENTO
        skillInfoMap.put("Vòng Quang Điện", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Hoả Diễm Bạo Đạn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ám Dạ Phi Ảnh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Chuyên Tâm Toàn Phần", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Dịch Chuyển", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Địa Ngục Sấm Sét", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Không Độ Tuyệt Đối", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Liệt Diễm Xung Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        //MUCSU
        skillInfoMap.put("Hào Quang Hộ Mệnh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thánh Quang Trị Liệu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ánh Sáng Phước Lành", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thánh Trừng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Lời Nguyện Cầu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Sóng Ánh Sáng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ngọn Lửa Thần Thánh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Linh Hồn Bất Diệt", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ám Chú Thánh Giá", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ánh Sáng Thánh Giới", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});

        //TRIEUHOISU
        skillInfoMap.put("Triệu Hồi Sói", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});

        //KISI
        skillInfoMap.put("Lạc Phượng Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thuẫn Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Gầm Rú", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Khiêu Khích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Anh Dũng Bật Nhảy", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thuẫn Phản", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Cố Thủ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Phản Công Bão Táp", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Tinh Thần Kị Sĩ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Tĩnh Như Nước Đọng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});

        //THUATSI
        skillInfoMap.put("Tâm Thức Siêu Việt", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Bóng Lửa", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Làn Sóng Hắc Ám", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Tứ Tinh Lao Quang", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Mũi Tên Nguyền Rủa", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Mũi Tên Rút Máu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Quỷ Ám", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thuật Hút Máu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("U Hồn Đeo Bám", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Cánh Cửa Tử Vong", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
    }

    public static ItemStack addLore(ItemStack item, String skillName, int damage, int cooldown, int mana, int levelRequired, int level, int maxlevel, Player player, String guiType) {
        if (item == null || !item.hasItemMeta()) {
            return item;
        }

        if (skillName == null || guiType == null || player == null) {
            throw new IllegalArgumentException("skillName, guiType, hoặc player không được là null.");
        }

        // Lấy dữ liệu của người chơi, kiểm tra null
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) {
            throw new IllegalStateException("Dữ liệu của người chơi không tồn tại.");
        }

        ItemMeta meta = item.getItemMeta();

        if (item != null && item.hasItemMeta()) {

            String skillDisplayName;
            String playerClass = playerData.getCLASS();
            if(guiType.equalsIgnoreCase("skilltree")){
                skillDisplayName = "&a"+skillName;
            }else{
                if (playerClass.equals("BACTHAYPHAOSUNG")) {
                    skillDisplayName = "&8[&c&lSKILL&8] &a" + skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8]";
                } else {
                    skillDisplayName = "&8[&c&lSKILL&8] &c" + skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8]";
                }
            }

            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&',skillDisplayName));


            List<String> lore = new ArrayList<>();
            String skillNoColor = ChatColor.stripColor(SkillManager.extractName(skillDisplayName));
            int str = playerData.getStats().getSTR();
            // Thêm mô tả kỹ năng với mã màu tùy theo loại GUI
            switch (guiType) {

                case "skill":
                    switch (skillNoColor) {
                        //bacthayphaosung
                        case "Bạt Kích":
                            int baseDmgBatKich = damage + level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add(" &7Bắn ra một viên đạn về phía mục tiêu.");
                            lore.add(" &7Khi trúng đích, viên đạn sẽ phát nổ");
                            lore.add(" &7và &chất tung &eMục Tiêu &7lên không.");
                            lore.add(" &8[&c" + baseDmgBatKich + " &f+ &c" + str + "&f + (&c" + level + " &f* &c1.6&f)&8] &7sát thương");
                            lore.add("");
                            break;

                        case "Pháo Chống Tank":
                            int baseDmgPhao = damage + level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn ra một viên đạn không thể");
                            lore.add("&7 ngăn chặn về phía &emục tiêu&f.");
                            lore.add("&7 Khi trúng đích, viên đạn có thể gây");
                            lore.add("&7 ngẫu nhiên một trong các hiệu ứng:");
                            lore.add("&7 &cThiêu Đốt&7, &8Mù&7, hoặc &eHất Tung&7.");
                            lore.add(" &8[&c" + baseDmgPhao + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.2&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Cơn Thịnh Nộ":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tạo một vụ nổ xung quanh bản thân.");
                            lore.add("&7 &eHất tung&7 tất cả &emục tiêu&7 văng ra xa.");
                            break;
                        case "Đạn Liên Hoàn":
                            int baseDmgDanLienHoan = damage + level * 3;
                            int cosoDan = level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn liên tục &c" + cosoDan + "&7 viên đạn siêu tốc về trước");
                            lore.add("&7 Gây sát thương lên các &emục tiêu&7 bị dính đạn");
                            lore.add(" &8[&c" + baseDmgDanLienHoan + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.4&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Pháo Canon":
                            int baseDmgPhaoCanon = damage + level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Triệu hồi đại pháo bay thẳng về trước");
                            lore.add("&7 Gây sát thương khi trúng &emục tiêu");
                            lore.add("&7 Sau đó phát nổ &chất tung &7mọi &emục tiêu&7 xung quanh.");
                            lore.add("&8 [&c" + baseDmgPhaoCanon + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.7&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Khí Thế Bùng Nổ":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Gia tăng tốc độ di chuyển,");
                            lore.add("&7 Giúp bạn linh hoạt và né tránh dễ dàng hơn.");
                            lore.add("&7 Sức mạnh bùng nổ theo từng cấp độ.");
                            lore.add("&7 Tăng &bSPD&7: &a2&7/&a2&7/&a3&7/&a4&7/&a7");
                            lore.add("");
                            break;
                        case "Nhiệt Cảm Phi Đạn":
                            int baseDmgNhietCam = damage + level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Ném &chộp quẹt&f xuống đất,");
                            lore.add("&7 tạo ra cơn mưa đạn kinh hoàng.");
                            lore.add("&7 Từng viên đạn rơi xuống,");
                            lore.add("&7 gây sát thương mạnh mẽ cho &ekẻ thù");
                            lore.add("&7 trong bán kính xung quanh.");
                            lore.add("&8 [&c" + baseDmgNhietCam + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c2.0&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Pháo Đóng Băng":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn một viên pháo về phía trước");
                            lore.add("&7 Khi đụng &emục tiêu&7 hoặc xuống đất");
                            lore.add("&7 &bĐóng băng &7mặt đất xung quanh &emục tiêu");
                            lore.add("&7 Có tỉ lệ &c10%&7 mục tiêu (player) bị &bĐóng băng");
                            lore.add("");
                            break;
                        case "Pháo Trọng Lực":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Viên pháo này mang trong mình sức mạnh");
                            lore.add("&7 trọng lực, khiến &ekẻ thù&7 không thể thoát.");
                            lore.add("&7 Khi phát nổ, nó sẽ tạo ra");
                            lore.add("&7 hiệu ứng làm &6chậm&f, khiến địch");
                            lore.add("&7 phải chật vật di chuyển.");
                            lore.add("");
                            break;
                        case "Khống Chế Hoả Lực":
                            int time = 3 * level;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tăng cường tỉ lệ &6Crit&7 cho bản thân và đồng đội.");
                            lore.add("&7 Buff được duy trì trong &a" + time + "&7 giây.");
                            lore.add("&7 Tăng &6CRIT&7: &f5%&7/&a10%&7/&e15%&7/&620%&7/&c40%");
                            lore.add("");
                            break;
                        case "Pháo Hoả Tiễn":
                            int baseDmgPhaoHoaTien = damage + level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Quét tất cả &emục tiêu&7 xung quanh bản thân");
                            lore.add("&7 và tặng cho mỗi &emục tiêu&7 1 quả tên lửa làm quà.");
                            lore.add("&8 [&c" + baseDmgPhaoHoaTien + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.8&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Xiên Liên":
                            int baseDmgXienLien = damage + level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Dùng mũi kiếm quét 1 đường từ dưới lên");
                            lore.add("&7 &eHất tung &7kẻ địch đang nhìn lên không trung");
                            lore.add("&8 [&c" + baseDmgXienLien + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.3&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Đâm Liên Chớp":
                            int baseDmgDamLienChop = damage + level * 3;
                            int solan = level * 2;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Đâm liên tục về phía trước &8(&c"+ solan +"&8)");
                            lore.add("&7 Gây tổn thương cho &emục tiêu&7 trước mặt");
                            lore.add("&8 [&c" + baseDmgDamLienChop + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Hồi Phong Thức":
                            int basedmgHoiPhongThuc = damage + level * 3;
                            int radius_hoiphong = level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Lướt thẳng về &emục tiêu&7 ở phía trước mặt &8(&c" + radius_hoiphong + "&8)");
                            lore.add("&7 Chém 1 nhát thật mạnh vào mục tiêu");
                            lore.add("&8 [&c" + basedmgHoiPhongThuc + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.7&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Ngân Quang Lạc Nhẫn":
                            int basedmgNganQuang = damage + level * 3;
                            int radius_nganquang = level * 2;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tung mình lên không trung, vung kiếm tạo vòng");
                            lore.add("&7 sáng chói lóa, quét sạch &ekẻ địch&7 xung quanh &8(&c" + radius_nganquang + "&8)");
                            lore.add("&8 [&c" + basedmgNganQuang + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Rút Đao Trảm":
                            int basedmgRutDaoTram = damage + level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 &eHất tung&7 mục tiêu lên không trung,");
                            lore.add("&7 lao theo với một nhát chém uy lực,");
                            lore.add("&7 khiến &ekẻ địch&7 văng mạnh xuống mặt đất.");
                            lore.add("&8 [&c" + basedmgRutDaoTram + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.6&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Kiếm Vũ Tinh Thông":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bên trong bạn là một ngọn lửa không bao giờ tắt,");
                            lore.add("&7 khuếch đại sức mạnh vượt khỏi giới hạn phàm nhân.");
                            lore.add("&7 Vĩnh viễn tăng &cSTR&7: &a3&7/&a5&7/&a7&7/&a9&7/&a15");
                            lore.add("&7trở thành biểu tượng của quyền uy tuyệt đối.");
                            lore.add("");
                            break;
                        case "Tam Đoạn Trảm":
                            int basedmgTamDoanTram = (damage + level) * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Chém liên tục 3 lần về phía trước,");
                            lore.add("&7 mỗi nhát chém gây sát thương cho &emục tiêu&7.");
                            lore.add("&7 Mỗi đòn khiến mục tiêu bị đẩy lùi.");
                            lore.add("&8 [&c" + basedmgTamDoanTram + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            break;
                        case "Kiếm Định Thiên Hạ":
                            lore.add("Khi kích hoạt, kỹ năng này sẽ tăng cường sức mạnh vật lý ");
                            lore.add("tổng cộng của bạn lên 20%, giúp bạn mạnh mẽ hơn trong trận chiến!");
                            break;
                        //MUc su
                        case "Linh Hồn Bất Diệt":
                            lore.add("&fĐược ban phước bởi những linh hồn cổ xưa,");
                            lore.add("&fBạn sẽ hồi sinh từ cái chết với sức mạnh huyền bí.");
                            lore.add("&fĐược bảo vệ bởi lớp màng ma thuật, bạn phục hồi");
                            lore.add("&fmột phần lớn sinh lực");
                            break;
                        case "Ánh Sáng Phước Lành":
                            lore.add ("");
                            lore.add("&cLevel: " + level + "     &bMana: " + mana );
                            lore.add("&fSau một bài ngâm xướng, người sử dụng tạo ra một vòng sáng");
                            lore.add("&fthần thánh. Tất cả thành viên trong party đứng trong vòng");
                            lore.add("&fsẽ được hồi phục &a" + SkillManager.healAmout(player, 3, 0.5) + " máu &ftheo thời gian trong &e" + 20 * level + " giây.");
                            lore.add("&fThời gian hồi chiêu là &e" + cooldown + " giây");
                            break;
                        case "Ám Chú Thánh Giá":
                            lore.add("");
                            break;
                    }
                    break;

                case "skillTree":
                    switch (skillNoColor){
                        //bacthayphaosung
                        case "Bạt Kích":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add(" &7Bắn ra một viên đạn về phía mục tiêu.");
                            lore.add(" &7Khi trúng đích, viên đạn sẽ phát nổ");
                            lore.add(" &7và &chất tung &eMục Tiêu &7lên không.");
                            lore.add("");
                            break;
                        case "Pháo Chống Tank":
                            lore.add("");
                            lore.add("&7 Bắn ra một viên đạn về phía &emục tiêu&7.");
                            lore.add("&7 Khi trúng đích, viên đạn có thể gây");
                            lore.add("&7 ngẫu nhiên một trong các hiệu ứng:");
                            lore.add("&7 Thiêu Đốt&7, &8Mù&7, hoặc &eHất Tung&7.");
                            lore.add("");
                            break;
                        case "Cơn Thịnh Nộ":
                            lore.add("");
                            lore.add("&7 Tạo một vụ nổ xung quanh bản thân.");
                            lore.add("&7 &eHất tung&7 tất cả &emục tiêu&7 văng ra xa");
                            lore.add("");
                            break;
                        case "Đạn Liên Hoàn":
                            lore.add("");
                            lore.add("&7 Bắn liên tục các viên đạn siêu tốc về trước");
                            lore.add("&7 Gây sát thương lên các &emục tiêu&7 bị dính đạn");
                            lore.add("");
                            break;
                        case "Pháo Canon":
                            lore.add("");
                            lore.add("&7 Triệu hồi đại pháo bay thẳng về trước");
                            lore.add("&7 Gây sát thương khi trúng &emục tiêu");
                            lore.add("&7 Sau đó phát nổ &chất tung &7mọi &emục tiêu&7 xung quanh");
                            lore.add("");
                            break;
                        case "Khí Thế Bùng Nổ":
                            lore.add("");
                            lore.add("&7 Gia tăng tốc độ di chuyển,");
                            lore.add("&7 Giúp bạn linh hoạt và né tránh dễ dàng hơn.");
                            lore.add("&7 Sức mạnh bùng nổ theo từng cấp độ.");
                            lore.add("");
                            break;
                        case "Nhiệt Cảm Phi Đạn":
                            lore.add("");
                            lore.add("&7 Ném hộp quẹt xuống đất,");
                            lore.add("&7 tạo ra cơn mưa đạn kinh hoàng.");
                            lore.add("&7 Từng viên đạn rơi xuống,");
                            lore.add("&7 gây sát thương mạnh mẽ cho &ekẻ thù");
                            lore.add("7 trong bán kính xung quanh.");
                            lore.add("");
                            break;
                        case "Pháo Đóng Băng":
                            lore.add("");
                            lore.add("&7 Bắn một viên pháo về phía trước");
                            lore.add("&7 Khi đụng &emục tiêu&7 hoặc xuống đất");
                            lore.add("&7 &bĐóng băng &7mặt đất xung quanh &emục tiêu");
                            lore.add("&7 Có tỉ lệ &c10%&7 mục tiêu bị &bĐóng băng");
                            lore.add("");
                            break;
                        case "Pháo Trọng Lực":
                            lore.add("");
                            lore.add("&7 Viên pháo này mang trong mình sức mạnh");
                            lore.add("&7 trọng lực, khiến &ekẻ thù&7 không thể thoát.");
                            lore.add("&7 Khi phát nổ, nó sẽ tạo ra");
                            lore.add("&7 hiệu ứng làm &6chậm&f, khiến địch");
                            lore.add("&7 phải chật vật di chuyển.");
                            lore.add("");
                            break;
                        case "Khống Chế Hoả Lực":
                            lore.add("");
                            lore.add("&7 Tăng cường tỉ lệ &eCrit &7cho bản thân và đồng đội.");
                            lore.add("");
                            break;
                        case "Pháo Hoả Tiễn":
                            lore.add("");
                            lore.add("Quét tất cả mục tiêu xung quanh bản thân");
                            lore.add("và tặng cho mỗi mục tiêu 1 quả tên lửa làm quà");
                            lore.add("");
                            break;
                            //kiemkhach
                        case "Xiên Liên":
                            lore.add("");
                            lore.add("&7 Dùng mũi kiếm quét 1 đường từ dưới lên");
                            lore.add("&7 &eHất tung &7kẻ địch đang nhìn lên không trung");
                            lore.add("");
                            break;
                        case "Đâm Liên Chớp":
                            lore.add("");
                            lore.add("&7 Đâm liên tục về phía trước");
                            lore.add("&7 Gây tổn thương cho &emục tiêu&7 trước mặt");
                            lore.add("");
                            break;
                        case "Hồi Phong Thức":
                            lore.add("");
                            lore.add("&7 Lướt thẳng về &emục tiêu&7 ở phía trước mặt");
                            lore.add("&7 Chém 1 nhát thật mạnh vào mục tiêu");
                            lore.add("");
                            break;
                        case "Ngân Quang Lạc Nhẫn":
                            lore.add("");
                            lore.add("&7 Tung mình lên không trung, vung kiếm tạo vòng");
                            lore.add("&7 sáng chói lóa, quét sạch &ekẻ địch&7 xung quanh");
                            lore.add("");
                            break;
                        case "Rút Đao Trảm":
                            lore.add("");
                            lore.add("&7 &eHất tung&7 mục tiêu lên không trung,");
                            lore.add("&7 lao theo với một nhát chém uy lực,");
                            lore.add("&7 khiến &ekẻ địch&7 văng mạnh xuống mặt đất.");
                            lore.add("");
                            break;
                        case "Kiếm Vũ Tinh Thông":
                            lore.add("");
                            lore.add("&7 Bên trong bạn là một ngọn lửa không bao giờ tắt,");
                            lore.add("&7 khuếch đại sức mạnh vượt khỏi giới hạn phàm nhân.");
                            lore.add("&7 Vĩnh viễn tăng &cSTR&7: &a3&7/&a5&7/&a7&7/&a9&7/&a15");
                            lore.add("&7trở thành biểu tượng của quyền uy tuyệt đối.");
                            lore.add("");
                            break;
                        case "Tam Đoạn Trảm":
                            lore.add("");
                            lore.add("&7 Chém liên tục 3 lần về phía trước,");
                            lore.add("&7 mỗi nhát chém gây sát thương cho &emục tiêu&7.");
                            lore.add("&7 Mỗi đòn khiến mục tiêu bị đẩy lùi.");
                            lore.add("");
                            break;
                        //mucsu
                        case "Ánh Sáng Phước Lành":
                            lore.add("&fSau một bài ngâm xướng, người sử dụng tạo ra một vòng sáng");
                            lore.add("&fthần thánh. Tất cả thành viên trong party đứng trong vòng");
                            break;
                        case "Ám Chú Thánh Giá":
                            lore.add("Phát ra một vòng ánh sáng thần thánh, bao trùm mục tiêu trong tầm ");
                            lore.add("ảnh hưởng. Những đối tượng bị trúng phải sẽ rơi vào trạng thái ngủ say");
                            break;
                        case "Ánh Sáng Thánh Giới":
                            lore.add("Nâng cao bản thân lên không trung, sau đó bắn ra một vòng tròn");
                            lore.add("ánh sáng gây sát thương AoE cho kẻ thù. Cuối cùng một vòng tròn ");
                            lore.add("thứ hai sẽ hồi phục máu cho các đồng đội trong vùng ảnh hưởng");
                            break;
                        case "Hào Quang Hộ Mệnh":
                            lore.add("Ngâm xướng trong 3 giây, tạo ra một hào quang bảo vệ quanh mình");
                            lore.add("hồi phục một ít máu cho bản thân.");
                            break;
                        case "Linh Hồn Bất Diệt":
                            lore.add("Với sức mạnh thiêng liêng của những vị thần, người sử dụng triệu hồi");
                            lore.add("ánh sáng huyền bí để hồi sinh một đồng đội đang trong trạng thái chết");
                            lore.add("Kỹ năng này mang lại cơ hội thứ hai cho linh hồn, cho phép họ trở lại");
                            lore.add("với cuộc chiến, được bảo vệ bởi ánh sáng và sự tha thứ.");
                            break;
                        case "Lời Nguyện Cầu":
                            lore.add("Dâng lên một lời cầu nguyện đầy linh thiêng, truyền tải sức mạnh");
                            lore.add("từ các vị thần đến toàn bộ đồng đội. Kỹ năng này hồi phục 10% mana cho tất cả thành viên");
                            break;
                        case "Ngọn Lửa Thần Thánh":
                            lore.add("Triệu hồi một ngọn lửa thiêng liêng bùng cháy tại vị trí mà họ đang nhìn.");
                            lore.add("Nếu có kẻ thù đứng trong vùng lửa đó, chúng sẽ bị khóa kỹ năng");
                            lore.add("không thể thực hiện phép thuật trong một khoảng thời gian nhất định.");
                            lore.add("Ngọn lửa này không chỉ thiêu đốt mà còn mang đến sự sợ hãi cho những ai dám đối diện.");
                            break;
                        case "Sóng Ánh Sáng":
                            lore.add("Phát ra một đợt sóng ánh sáng mạnh mẽ từ tay, bắn thẳng về phía trước.");
                            lore.add("Đợt sóng này không chỉ gây sát thương cho mục tiêu mà còn đẩy lùi chúng ra xa");
                            lore.add("tạo khoảng cách an toàn cho bản thân");
                            break;
                        case "Thánh Quang Trị Liệu":
                            lore.add("Sau khi ngâm xướng, một dòng năng lượng thiêng liêng được giải phóng, hồi phục");
                            lore.add("một ít máu cho bản thân và tất cả đồng đội xung quanh.");
                            break;
                        case "Thánh Trừng":
                            lore.add("Một thánh giá linh thiêng được tạo ra lơ lửng ở không trung, chiếu rọi ánh sáng ");
                            lore.add("mạnh mẽ. Sau 3 giây, thánh giá rơi xuống và tạo thành một vòng tròn ánh sáng");
                            lore.add("Tất cả mục tiêu nằm trong vòng tròn sẽ chịu sát thương theo thời gian");
                            break;
                    }

                    int playerLevel = 0;
                    if (playerData != null) {
                        Integer skillLevel = playerData.getSkillLevel(skillName);
                        if (skillLevel != null) {
                            playerLevel = skillLevel;
                        }
                    }
                    lore.add(" &cThông tin:");
                    lore.add("");
                    if (playerLevel <= 0) {
                        playerLevel = 0;
                    }
                    if (playerLevel == maxlevel) {
                        lore.add("  &c• &fLevel: &cMAX");
                    } else {
                        lore.add("  &c• &fLevel: &a" + playerLevel);
                    }
                    lore.add("  &c• &fMax Levels: &a" + maxlevel);
                    lore.add("");
                    lore.add(" &cYêu cầu:");
                    lore.add("");
                    lore.add("  &c• &fLevels req: &e" + levelRequired);
                    lore.add("  &c• &fSkill Points: &a" + playerData.getStats().getSkillPoints());
                    lore.add("");
                    lore.add("&8[&f᎘&8/&f᎙&8] &fCộng điểm");
                    break;
            }

            // Thêm thông tin về level required và các điểm kỹ năng với mã màu

            // Áp dụng màu sắc cho lore
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
            return item;
        }
        return item;
    }

}

