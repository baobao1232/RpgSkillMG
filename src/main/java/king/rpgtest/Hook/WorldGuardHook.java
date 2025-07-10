package king.rpgtest.Hook;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;
import org.bukkit.World;

public class WorldGuardHook {

    /**
     * Kiểm tra xem PvP có được phép tại location này không
     * @param location Location cần kiểm tra
     * @return true nếu PvP được phép, false nếu bị deny
     */
    public static boolean isPvPEnabled(Location location) {
        try {
            // Kiểm tra WorldGuard có tồn tại không
            if (!isWorldGuardEnabled()) {
                return true; // Nếu không có WorldGuard thì mặc định cho phép PvP
            }

            World world = location.getWorld();
            if (world == null) {
                return false;
            }

            // Lấy RegionManager cho world
            RegionManager regionManager = WorldGuard.getInstance()
                    .getPlatform()
                    .getRegionContainer()
                    .get(BukkitAdapter.adapt(world));

            if (regionManager == null) {
                return true; // Không có region manager thì cho phép
            }

            // Lấy tất cả regions tại location này
            ApplicableRegionSet regions = regionManager.getApplicableRegions(
                    BukkitAdapter.asBlockVector(location)
            );

            // Kiểm tra flag PvP
            StateFlag.State pvpState = regions.queryState(null, Flags.PVP);

            // Nếu DENY thì return false, ngược lại return true
            return pvpState != StateFlag.State.DENY;

        } catch (Exception e) {
            // Nếu có lỗi thì mặc định cho phép PvP
            e.printStackTrace();
            return true;
        }
    }

    /**
     * Kiểm tra WorldGuard có được kích hoạt không
     * @return true nếu WorldGuard có sẵn
     */
    private static boolean isWorldGuardEnabled() {
        try {
            return WorldGuardPlugin.inst() != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kiểm tra PvP cho một region cụ thể
     * @param location Location cần kiểm tra
     * @param regionId ID của region cần kiểm tra
     * @return true nếu PvP được phép trong region đó
     */
    public static boolean isPvPEnabledInRegion(Location location, String regionId) {
        try {
            if (!isWorldGuardEnabled()) {
                return true;
            }

            World world = location.getWorld();
            if (world == null) {
                return false;
            }

            RegionManager regionManager = WorldGuard.getInstance()
                    .getPlatform()
                    .getRegionContainer()
                    .get(BukkitAdapter.adapt(world));

            if (regionManager == null) {
                return true;
            }

            ProtectedRegion region = regionManager.getRegion(regionId);
            if (region == null) {
                return true; // Region không tồn tại thì cho phép
            }

            StateFlag.State pvpState = region.getFlag(Flags.PVP);
            return pvpState != StateFlag.State.DENY;

        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }
}