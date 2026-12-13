package king.rpgtest.Class.TrieuHoiSu;

import king.rpgtest.Main;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class PetManager {

    private static final Map<UUID, List<LivingEntity>> pets = new HashMap<>();

    public static Player ownerOf(LivingEntity pet){
        for(var entry:pets.entrySet())if(entry.getValue().contains(pet))return org.bukkit.Bukkit.getPlayer(entry.getKey());
        return null;
    }
    public static void addPet(Player player, LivingEntity pet) {
        UUID uid = player.getUniqueId();
        pets.putIfAbsent(uid, new ArrayList<>());
        pets.get(uid).add(pet);
    }

    public static List<LivingEntity> getPets(Player player) {
        UUID uid = player.getUniqueId();
        List<LivingEntity> list = pets.get(uid);

        if (list == null) return new ArrayList<>();

        // Tạo bản sao an toàn
        List<LivingEntity> result = new ArrayList<>(list);

        // Không xóa pet trực tiếp trong map
        result.removeIf(p -> p == null || !p.isValid() || p.isDead());

        return result;
    }

    public static boolean hasPet(Player player) {
        return !getPets(player).isEmpty();
    }

    public static void removePet(Player player, LivingEntity pet) {
        UUID uid = player.getUniqueId();
        List<LivingEntity> list = pets.get(uid);

        if (list != null) {
            list.remove(pet);
        }

        if (pet != null && pet.isValid()) {
            pet.remove();
        }
    }

    public static void removeAllPets(Player player) {
        UUID uid = player.getUniqueId();
        List<LivingEntity> list = pets.remove(uid);

        if (list != null) {
            for (LivingEntity pet : list) {
                if (pet != null && pet.isValid()) {
                    pet.remove();
                }
            }
        }
    }

    public static boolean isPetType(LivingEntity entity, String type) {
        if (entity == null) return false;

        String t = entity.getPersistentDataContainer().get(
                new NamespacedKey(Main.getPlugin(), "pet_type"),
                PersistentDataType.STRING
        );

        return t != null && t.equalsIgnoreCase(type);
    }

    public static void removePetsOfType(Player player, String type) {
        List<LivingEntity> current = getPets(player);

        for (LivingEntity pet : current) {
            if (isPetType(pet, type)) {
                removePet(player, pet);
            }
        }
    }

    private Location getFormationOffset(Player owner, LivingEntity pet, int index, int total) {
        if (total == 1) return new Location(owner.getWorld(), 0, 0, -1.8);

        if (total == 2) {
            return switch (index) {
                case 0 -> new Location(owner.getWorld(), 1.5, 0, -1.2);
                case 1 -> new Location(owner.getWorld(), -1.5, 0, -1.2);
                default -> new Location(owner.getWorld(), 0, 0, -1);
            };
        }

        if (total == 3) {
            return switch (index) {
                case 0 -> new Location(owner.getWorld(), 1.6, 0, 0.5);
                case 1 -> new Location(owner.getWorld(), -1.6, 0, 0.5);
                case 2 -> new Location(owner.getWorld(), 0, 0, -1.8);
                default -> new Location(owner.getWorld(), 0, 0, -1);
            };
        }

        if (total == 4) {
            return switch (index) {
                case 0 -> new Location(owner.getWorld(), 1.8, 0, 0.8);
                case 1 -> new Location(owner.getWorld(), -1.8, 0, 0.8);
                case 2 -> new Location(owner.getWorld(), 1.8, 0, -1.2);
                case 3 -> new Location(owner.getWorld(), -1.8, 0, -1.2);
                default -> new Location(owner.getWorld(), 0, 0, -1);
            };
        }

        // 5+ pets → vòng tròn nhỏ
        double angle = (2 * Math.PI / total) * index;
        double radius = 2.5;

        return new Location(
                owner.getWorld(),
                Math.cos(angle) * radius,
                0,
                Math.sin(angle) * radius
        );
    }

}
