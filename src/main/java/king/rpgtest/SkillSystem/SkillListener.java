package king.rpgtest.SkillSystem;

import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import king.rpgtest.Class.XaThu.Skills.PassiveSkills.KhiTheBungNo;
import king.rpgtest.Class.KiSi.Skills.PassiveSkills.CoThu;
import king.rpgtest.Class.KiemKhach.Skills.PassiveSkills.KiemVuTinhThong;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.PassiveSkills.TinhHoaPhapThuat;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastManager;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static king.rpgtest.SkillSystem.SkillGui.createSkillGui;

public class SkillListener implements Listener {

    private final SkillManager skillManager;
    private final Map<Player, Integer> previousHotbarSlots; // Lưu trữ slot hotbar trước đó của mỗi người chơi

    public SkillListener(SkillManager skillManager) {
        this.skillManager = skillManager;
        this.previousHotbarSlots = new HashMap<>();
    }

    private static final List<String> PASSIVE_SKILLS = Arrays.asList(
        "Kiếm Vũ Tinh Thông", "Khí Thế Bùng Nổ", "Cố Thủ", "Tinh Hoa Pháp Thuật"

    );

    @EventHandler
    public void onSkillTreeClick(InventoryClickEvent event) {
        DynamicSkillTree.click(event, this::applySkillPassive);
    }

    @EventHandler
    public void onSkillTreeDrag(org.bukkit.event.inventory.InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DynamicSkillTree.Holder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void clickGuiSkills(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DynamicSkillTree.Holder) return;
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getOriginalTitle();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        if (playerData == null) {
            player.sendMessage(ChatColor.RED + "Lỗi: Chưa có dữ liệu nhân vật. Vui lòng chọn nhân vật trước khi mở menu kỹ năng.");
            return;
        }

        if (title.equalsIgnoreCase("Kỹ năng" + " (" + playerData.getCLASS() + ")")) {
            int slotClicked = event.getRawSlot();

            if (event.isShiftClick()){
                event.setCancelled(true);
                return;
            }

            if(event.getClick() == ClickType.NUMBER_KEY){
                event.setCancelled(true);
                return;
            }
            // Kiểm tra nếu người chơi click vào slot không hợp lệ
            if (slotClicked == 7){
                event.setCancelled(true);
                return;
            }
            if (slotClicked >= 54) {
                event.setCancelled(true);
                return;
            }

            // Kiểm tra nếu có item trong slot đã click
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null && clickedItem.hasItemMeta()) {
                String nameSkill = SkillManager.extractName(ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName()));
                String itemName = ChatColor.stripColor(nameSkill);

                // Kiểm tra xem item có phải là kỹ năng thụ động không
                if (PASSIVE_SKILLS.contains(itemName)) {
                    event.setCancelled(true); // Không cho phép kéo hoặc thay đổi vị trí kỹ năng thụ động
                    player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_passive_warning", null));
                    return; // Ngừng xử lý
                }
            }

            // Mở skill tree khi click vào slot 17
            if (slotClicked == 17) {
                event.setCancelled(true);
                if (event.getCursor() != null && !event.getCursor().getType().isAir()) return;
                Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
                    if (player.isOnline() && player.getOpenInventory().getTopInventory() == event.getView().getTopInventory()) {
                        player.openInventory(SkillGui.createSkillTree(player, skillManager.getSkillsList()));
                    }
                });
                return;
            }
        }
    }

    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        int newHotbarSlot = event.getNewSlot();

        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        previousHotbarSlots.put(player, event.getPreviousSlot());

        ItemStack item = player.getInventory().getItem(newHotbarSlot);

        // Kiểm tra xem slot hotbar mới không nằm trong khoảng từ 2 đến 8 và không có kỹ năng
        if (newHotbarSlot > 2 && newHotbarSlot < 9 && (item == null || !item.hasItemMeta())) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_hotbar.empty",null));
            if (previousHotbarSlots.get(player) > 2 && previousHotbarSlots.get(player) < 9) {
                player.getInventory().setHeldItemSlot(0); // Slot 1 có index là 0
            } else {
                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
            }
            return;
        }

        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasDisplayName()) {
                String skillName = SkillManager.extractName(meta.getDisplayName());
                // Loại bỏ màu sắc từ tên kỹ năng
                String strippedSkillName = ChatColor.stripColor(skillName);
                Skill skill = skillManager.getSkillByName(strippedSkillName);

                if (skill != null) {
                    ItemStack weapon = player.getInventory().getItemInMainHand();
                    if (!ItemManager.checkAndWarn(player, weapon)){
                        player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_noweapon", null));
                        player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                        return;
                    }

                    int skillIndex = skillManager.getSkillsList().indexOf(skill); // Lấy index của kỹ năng trong danh sách
                    if (skillIndex != -1) { // Kiểm tra nếu index hợp lệ
                        if (skillManager.hasCooldown(player, skill.getName())) {
                            long cooldown = skillManager.getRemainingCooldown(player, skill.getName());
                            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_cooldown", cooldown + "giây"));
                            player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                        } else {
                            long cooldown = skillManager.useSkill(player, skillIndex, newHotbarSlot); // Sử dụng useSkill từ SkillManager
                            if (cooldown == -1) {
                                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                                return;
                            }
                            if (cooldown > 0) {
                                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                            }
                        }
                    } else {
                        player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_error_notfound",null));
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event){
        Player player = event.getPlayer();
        skillManager.removeCooldown(player);
        //PlayerDataManager.savePlayerDataonCache(player);
    }

    @EventHandler
    public void onAcceptClick(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DynamicSkillTree.Holder) return;
        String title = event.getView().getOriginalTitle();
        Player player = (Player) event.getWhoClicked();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        PlayerData playerData2 = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (title.startsWith("Kỹ năng") && playerData2 != null && playerData != null) {
            int CurrentID = playerData2.getLastCharacterSelect();
            Inventory clickedInventory = event.getClickedInventory();
            int slotClicked = event.getRawSlot();

            // Kiểm tra xem người chơi có click vào item "đồng ý" ở slot 52 không
            if (slotClicked == 53) {
                // Kiểm tra xem PlayerData có tồn tại không
                if (playerData != null) {
                    Bukkit.getLogger().info("Debug: PlayerData found.");

                    // Duyệt qua các slot từ 45 đến 50 để kiểm tra xem có item không
                    for (int slot = 45; slot <= 50; slot++) {
                        ItemStack item = clickedInventory.getItem(slot);
                        if (item != null && item.getType() != Material.AIR) {
                            // Lưu tên của item vào cache của player
                            String itemName = SkillManager.extractName(ChatColor.stripColor(item.getItemMeta().getDisplayName()));
                            playerData.getSLOTSKILL().put(slot, itemName);
                        } else {
                            playerData.getSLOTSKILL().put(slot, "");
                        }
                    }

                    // Lưu PlayerData đã được cập nhật lại vào cache
                    PlayerDataManager.savePlayerData(playerData2, CurrentID);
                    player.closeInventory();
                    PlayerDataManager.displaySkills(player); // Load lại hotbar sau khi cập nhật kỹ năng
                } else {
                    Bukkit.getLogger().info("Debug: PlayerData not found.");
                    // Nếu không tìm thấy PlayerData, bạn có thể thông báo cho người chơi hoặc thực hiện các xử lý phù hợp khác
                    player.sendMessage(Main.getPlugin().getMessage("message.items.admin.playerdata_notfound", null) );
                }
            }
        }
    }

    @EventHandler
    public void onClearSkills(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DynamicSkillTree.Holder) return;
        Player player = (Player) event.getWhoClicked();

        Inventory clickedInventory = event.getInventory(); // Thay đổi này
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedInventory != null && event.getView().getOriginalTitle().startsWith("Kỹ năng")) {
            if (clickedItem != null && clickedItem.getItemMeta() != null) {
                String displayName = SkillManager.extractName(clickedItem.getItemMeta().getDisplayName());
                if (displayName != null && displayName.startsWith("Clear Hotbar")) {
                    event.setCancelled(true);
                    // Clear hotbar từ slot 3 đến slot 8
                    for (int i = 3; i <= 8; i++) {
                        player.getInventory().setItem(i, null);
                    }
                    CharacterData playerData = PlayerDataManager.getCharacterData(player);
                    playerData.clearSkills();

                    // Tạo lại GUI kỹ năng với danh sách kỹ năng mới và mở nó cho người chơi
                    Inventory newSkillGui = SkillGui.createSkillGui(player, "Kỹ năng");
                    player.openInventory(newSkillGui);

                    // Hiển thị lại các kỹ năng trong hotbar sau khi đã clear
                    PlayerDataManager.displaySkills(player);
                }
            }
        }
    }

    // làm cái pcaket stun ở đây

//
//    @EventHandler
//    public void onjump(PlayerJumpEvent event) {
//        Player player = event.getPlayer();
//        if(CastManager.isCasting(player.getName())){
//            event.setCancelled(true);
//        }
//        if (Buff.hasBuff(player, "Choáng") || Buff.hasBuff(player, "Đóng Băng") || Buff.hasBuff(player, "Trói Chân")) {
//            event.setCancelled(true);
//        }
//    }
//
//    @EventHandler
//    public void onmove(PlayerMoveEvent event) {
//        Player player = event.getPlayer();
//
//
//        if (Buff.hasBuff(player, "Choáng") || Buff.hasBuff(player, "Đóng Băng") || Buff.hasBuff(player, "Trói Chân")) {
//            event.setCancelled(true);
//        }
//    }

    private static ItemStack createSkillItem(String name) {
        ItemStack item;
        if (!name.isEmpty()) {
            item = new ItemStack(Material.PAPER); // Sử dụng loại Material phù hợp nếu tên kỹ năng không rỗng
        } else {
            item = new ItemStack(Material.GLASS); // Sử dụng loại Material phù hợp nếu tên kỹ năng rỗng
        }
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    public int convertCacheslot(int cacheSlot){
        switch (cacheSlot) {
            case 45:
                return 3;
            case 46:
                return 4;
            case 47:
                return 5;
            case 48:
                return 6;
            case 49:
                return 7;
            case 50:
                return 8;
            default:
                // Trả về giá trị ban đầu nếu không phải là các cacheSlot được chỉ định
                return cacheSlot;
        }
    }

    @EventHandler
    public void onClassItemClick(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DynamicSkillTree.Holder) return;
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();
        Inventory clickedInventory = event.getClickedInventory();

        if (clickedItem == null || clickedInventory == null) return;

        if (event.getView().getOriginalTitle().equals("Chọn Class")) {
            event.setCancelled(true);

            String displayName = clickedItem.getItemMeta().getDisplayName();
            String className = ChatColor.stripColor(displayName);

            String CLASSNAME = className.toUpperCase();
            PlayerDataManager.setPlayerClass(player, CLASSNAME);
            player.sendMessage("Bạn đã chọn class thành công");
            player.closeInventory();
        }
    }

    public static int getPlayerLevel(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        return playerData.getLEVEL();
    }

    private String getPlayerClass(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        String playerClass = playerData.getCLASS();

        if (playerClass != null) {
            switch (playerClass) {
                case "NEWBIE":
                    return "NEWBIE";
                case "KIEMKHACH":
                    return "KIEMKHACH";
                case "PHAPSUNGUYENTO":
                    return "PHAPSUNGUYENTO";
                case "XATHU":
                    return "XATHU";
                case "MUCSU":
                    return "MUCSU";
                case "TRIEUHOISU":
                    return "TRIEUHOISU";
                case "KISI":
                    return "KISI";
                case "THUATSI":
                    return "THUATSI";
                case "NHACCONG":
                    return "NHACCONG";
                default:
                    return "NEWBIE";
            }
        } else {
            return "NEWBIE"; // Thêm câu lệnh return ở đây
        }
    }

    //Huỷ bỏ sự kiện click vào item ở slot 4 > 9 ở hotbar player khi mở inventory (E)
    @EventHandler
    public void onClickSlot49(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof DynamicSkillTree.Holder) return;
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        int clickedSlot = event.getRawSlot();
        Inventory inventory = player.getInventory();

        if (inventory.getType() == InventoryType.PLAYER) {
            if (clickedSlot >= 39 && clickedSlot <= 44) {
                if (player.getGameMode() != GameMode.CREATIVE) {
                    event.setCancelled(true);
//                    player.sendMessage(ChatColor.RED + "Bạn không thể click vào slot này trong inventory của mình!");
//                    player.sendMessage("Slot : " + clickedSlot);
                }
            }
        }

        if (clickedInventory != null && event.getView().getOriginalTitle().endsWith("Chest")) {
            player.sendMessage("slot: " + clickedSlot);
            if(clickedSlot >= 84 && clickedSlot <= 89){
                if (player.getGameMode() != GameMode.CREATIVE) {
                    event.setCancelled(true);
                }
            }
        }
    }

    private void applySkillPassive(Player player, String itemName, int newlevel){
        // Gọi phương thức applyPassiveKiemVuTinhThong
        if (itemName.equals("Kiếm Vũ Tinh Thông")) { // Thay đổi tên nếu cần
            KiemVuTinhThong skill = new KiemVuTinhThong("Kiếm Vũ Tinh Thông", 15, 0, 0, 0, "KIEMKHACH", newlevel, 5, 123, "", null, null);
            skill.applyPassiveKiemVuTinhThong(player);
        }

        if (itemName.equals("Khí Thế Bùng Nổ")){
            KhiTheBungNo skill = new KhiTheBungNo("Khí Thế Bùng Nổ", 20,0,0,0, "XATHU", newlevel, 5, 123, "", null, null);
            skill.applyPassiveKhiTheBungNo(player);
        }

        if (itemName.equals("Cố Thủ")){
            CoThu skill = new CoThu("Cố Thủ", 20, 0,0,0, "KISI", newlevel, 5, 123, "", null, null);
            skill.applyCoThu(player);
        }

        if (itemName.equals("Tinh Hoa Pháp Thuật")){
            TinhHoaPhapThuat skill = new TinhHoaPhapThuat("Tinh Hoa Pháp Thuật", 40, 0,0,0, "PHAPSUNGUYENTO", newlevel, 10, 123, "", null, null);
            skill.applyTinhHoaPhapThuat(player);

        }

    }

    //cast skill
    @EventHandler
    public void onCastSkill(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        String playerClass = PlayerDataManager.getPlayerClass(player);
        // Kiểm tra nếu player đang trong trạng thái casting
        if (!CastManager.isCasting(player.getName())) {
            return; // Nếu không trong trạng thái casting thì không xử lý
        }

        // Kiểm tra nếu action đến từ tay chính (main hand)
        if (event.getHand() == EquipmentSlot.HAND) {
            ItemStack item = player.getInventory().getItemInMainHand();
            String requiredClassList = PlayerDataManager.getRequiredClass(item);

            if (!ItemManager.isClassAllowed(playerClass, requiredClassList)) {
                player.sendMessage(Main.getPlugin().getMessage("message.skills.member.skill_wrong_weapon", null));
                event.setCancelled(true); // Hủy sự kiện nếu class không khớp
                return;
            }

            // Kiểm tra nếu người chơi click chuột trái
            if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
                // Người chơi nhấn chuột trái - "L"
                CastManager.addCastEvent(player.getName(), "L");
//                displayHologramWithEffect(player, "L");
                event.setCancelled(true); // Hủy sự kiện nếu xử lý chuột trái
            }
            // Kiểm tra nếu người chơi click chuột phải
            else if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                // Người chơi nhấn chuột phải - "R"
                CastManager.addCastEvent(player.getName(), "R");
//                displayHologramWithEffect(player, "R");
                event.setCancelled(true); // Hủy sự kiện nếu xử lý chuột phải
            }
        }
    }

//    public static void displayHologramWithEffect(Player player, String castType) {
//        // Lấy vị trí và hướng nhìn của player
//        Location playerLocation = player.getLocation();
//        Vector direction = playerLocation.getDirection().normalize(); // Hướng nhìn của player
//
//        // Tính toán vị trí ngay phía trước mặt player (1 block trước và 1.5 block cao)
//        Location hologramLocation = playerLocation.add(direction.multiply(1)).add(0, 1.2, 0); // Dịch lên trục Y và hướng về trước mặt
//
//        // Tạo hiệu ứng khói ngay vị trí
//        hologramLocation.getWorld().spawnParticle(Particle.SMOKE_NORMAL, hologramLocation, 20, 0.3, 0.3, 0.3, 0);
//
//        // Tạo message hologram (chữ "L" hoặc "R")
//        String hologramMessage = "§f" + castType;
//
//        // Tạo và di chuyển hologram theo player
//        String hologramName = "Holo_" + player.getUniqueId() + "_" + System.nanoTime(); // Đặt tên duy nhất
//        createMovingHologram(player, hologramLocation, hologramMessage, hologramName);
//    }

    private static void createMovingHologram(Player player, Location location, String message, String hologramName) {
        try {
            // Xóa hologram cũ nếu tồn tại
            deleteHologram(hologramName);

            // Tạo hologram mới
            Hologram hologram = DHAPI.createHologram(hologramName, location);
            DHAPI.addHologramLine(hologram, message);

            // Tạo một BukkitRunnable để cập nhật vị trí hologram
            BukkitRunnable moveTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (!player.isOnline() || PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                        this.cancel(); // Dừng nếu player offline hoặc chết
                        return;
                    }

                    // Lấy vị trí và hướng nhìn của player
                    Location playerLocation = player.getLocation();
                    Vector direction = playerLocation.getDirection().normalize(); // Hướng nhìn của player

                    // Tính toán vị trí mới (1 block trước mặt, 1.5 block cao)
                    Location updatedLocation = playerLocation.add(direction.multiply(1)).add(0, 1.2, 0);

                    // Di chuyển hologram tới vị trí mới
                    DHAPI.moveHologram(hologram, updatedLocation);
                }
            };
            moveTask.runTaskTimer(Main.getPlugin(), 0L, 5L); // Chạy task mỗi 5 ticks

            // Tạo hiệu ứng tại vị trí hologram
            BukkitRunnable effectTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (hologram == null || PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                        this.cancel(); // Dừng nếu hologram null
                        return;
                    }

                    // Thêm hiệu ứng redstone màu đỏ tại vị trí hiện tại của hologram
                    Location effectLocation = hologram.getLocation().clone();
                    Particle.DustOptions redDust = new Particle.DustOptions(Color.RED, 1.0F); // Màu đỏ, kích thước hạt 1.0
                    effectLocation.getWorld().spawnParticle(Particle.REDSTONE, effectLocation, 10, 0.2, 0.2, 0.2, redDust);
                }
            };
            effectTask.runTaskTimer(Main.getPlugin(), 0L, 5L); // Chạy task mỗi 5 ticks


            // Xóa hologram và các task liên quan sau 1 giây
            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                deleteHologram(hologramName);
                moveTask.cancel();
                effectTask.cancel();
            }, 20L); // 1 giây = 2 ticks

        } catch (Exception e) {
            Bukkit.getLogger().severe("Failed to create moving hologram: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void deleteHologram(String hologramName) {
        try {
            // Xóa hologram
            Hologram hologram = DHAPI.getHologram(hologramName);
            if (hologram != null) {
                hologram.delete();
            }
        } catch (Exception e) {
            Bukkit.getLogger().severe("Failed to delete hologram: " + hologramName);
            e.printStackTrace();
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String msg = event.getMessage();
        String[] args = msg.split(" ");

        if (args.length == 0) return;

        String cmd = args[0].toLowerCase();
        if (!cmd.equals("/thor") && !cmd.equals("/smite")) return;

        event.setCancelled(true);
        Player sender = event.getPlayer();

        if (args.length < 2) {
            sender.sendMessage("§cCú pháp: " + cmd + " <player>");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cKhông tìm thấy người chơi tên: §e" + args[1]);
            return;
        }

        // xử lý riêng từng command
        if (cmd.equals("/thor")) {
            // ✅ Hiển thị hiệu ứng riêng cho THOR
            SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2686, 2694, 3, 0, 0, 0, 0);
            DamageSystem.dealDamage(sender, target, 3, true, false, 1.6);

            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1f, 1.2f);
            sender.getWorld().playSound(sender.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 2f);

        } else if (cmd.equals("/smite")) {
            // ✅ Hiệu ứng riêng cho SMITE
            target.getWorld().strikeLightningEffect(target.getLocation());
            DamageSystem.dealDamage(sender, target, 5, true, false, 1.8);

            sender.sendMessage("§6⚡ Bạn đã giáng sét vào §e" + target.getName());
        }
    }


}