package king.rpgtest.Class.MucSu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class HoiSinh extends Skill {
    public HoiSinh(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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

    @Override
    public void use(Player player) {
        double radius = 1.0; // Bán kính tìm kiếm ArmorStand
        Location location = player.getLocation();

        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof ArmorStand) {
                ArmorStand armorStand = (ArmorStand) entity;
                PersistentDataContainer container = armorStand.getPersistentDataContainer();

                // Lấy thông tin từ MetaData
                String playerName = container.get(new NamespacedKey(Main.getPlugin(), "player_deadth_name"), PersistentDataType.STRING);

                if (playerName != null) {
                    List<Player> partyMembers = PartyManager.getPartyMembers(player);
                    boolean isInParty = partyMembers.stream()
                            .anyMatch(partyMember -> partyMember.getName().equals(playerName));

                    if (isInParty) {
                        player.sendMessage(ChatColor.GREEN + "Player " + playerName + " is in your party!");

                        // Tìm player theo tên và hồi sinh họ với 1/10 số máu
                        Player deadPlayer = player.getServer().getPlayer(playerName);
                        if (deadPlayer != null) {
                            new BukkitRunnable() {
                                @Override
                                public void run() {
                                    deadPlayer.teleport(location); // Di chuyển đến vị trí người chơi hiện tại
                                    deadPlayer.setGameMode(org.bukkit.GameMode.SURVIVAL);
                                    deadPlayer.setHealth(deadPlayer.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue() / 10); // Set health to 1/10 of max health
                                    deadPlayer.sendMessage(ChatColor.GREEN + "You have been revived with 1/10 health!");

                                    // Xóa ArmorStand
                                    armorStand.remove();
                                }
                            }.runTaskLater(Main.getPlugin(), 20L); // Chạy sau 1 giây
                        } else {
                            player.sendMessage(ChatColor.RED + "Player " + playerName + " not found online.");
                        }

                    } else {
                        player.sendMessage(ChatColor.RED + "Player " + playerName + " is not in your party.");
                    }
                }
            }
        }
    }
}
