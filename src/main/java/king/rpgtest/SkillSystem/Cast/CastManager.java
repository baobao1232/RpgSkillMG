package king.rpgtest.SkillSystem.Cast;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class CastManager {
    // Lưu trữ chuỗi cast của player (ví dụ: "LRL" hoặc "RR")
    public static final ConcurrentHashMap<String, StringBuilder> castMap = new ConcurrentHashMap<>();

    // Lưu trữ trạng thái casting của player (true - đang casting, false - không)
    private static final ConcurrentHashMap<String, Boolean> castingStatusMap = new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<String, String> requiredCastMap = new ConcurrentHashMap<>();


    // Thêm chuỗi cast vào map (cập nhật chuỗi)
    public static void addCastEvent(String playerName, String castType) {
        // Lấy chuỗi cast hiện tại hoặc khởi tạo chuỗi mới
        StringBuilder currentCast = castMap.getOrDefault(playerName, new StringBuilder());

        // Kiểm tra độ dài hiện tại, nếu vượt quá 5 ký tự thì hủy trước khi thêm
        if (currentCast.length() >= 6) {
            clearCastEvent(playerName); // Hủy trạng thái casting
            return;
        }

        // Thêm chuỗi mới vào cast hiện tại
        currentCast.append(castType);
        castMap.put(playerName, currentCast);
    }


    // Kiểm tra nếu chuỗi cast của player khớp với yêu cầu
    public static boolean checkCast(String playerName, String requiredCast) {
        StringBuilder castEvent = castMap.getOrDefault(playerName, new StringBuilder());
        return requiredCast.equals(castEvent.toString());
    }

    public static String getCast(String playerName) {
        StringBuilder castEvent = castMap.getOrDefault(playerName, new StringBuilder());
        return castEvent.toString();
    }


    // Xóa chuỗi cast sau khi hoàn thành
    public static void clearCastEvent(String playerName) {
        CastInput.reset(playerName);
        castMap.remove(playerName);  // Xóa chuỗi cast đã lưu
        castingStatusMap.remove(playerName);  // Xóa trạng thái casting
    }

    // Đưa player vào trạng thái casting
    public static void setCastingStatus(String playerName, boolean isCasting) {
        castingStatusMap.put(playerName, isCasting);
    }

    // Kiểm tra xem player có đang trong trạng thái casting hay không
    public static boolean isCasting(String playerName) {
        return castingStatusMap.getOrDefault(playerName, false);
    }

    public static void setRequiredCast(String playerName, String requiredCast) {
        requiredCastMap.put(playerName, requiredCast);
    }

    public static String getRequiredCast(String playerName) {
        return requiredCastMap.getOrDefault(playerName, "");
    }

    public static void clearRequiredCast(String playerName) {
        requiredCastMap.remove(playerName);
    }
}