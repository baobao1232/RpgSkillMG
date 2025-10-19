package king.rpgtest.MarketPlaceSystem.MarketSkinSystem;

import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinData;

import java.util.ArrayList;
import java.util.List;

public class MarketSkinData {
    public List<String> skins = new ArrayList<>();

    public boolean hasSkin(String id) {
        return skins.contains(id);
    }

    public void addSkin(String id) {
        if (!skins.contains(id)) {
            skins.add(id);
        }
    }

    public boolean giveSkin(ItemSkinData receiver, String id) {
        // Kiểm tra nếu người gửi có skin và người nhận chưa có skin đó
        if (this.hasSkin(id) && !receiver.hasSkin(id)) {
            // Thêm skin vào danh sách của người nhận
            receiver.addSkin(id);
            // Xóa skin khỏi danh sách của người gửi
            this.skins.remove(id);
            return true;  // Trả về true nếu chuyển giao thành công
        }
        return false;  // Trả về false nếu không thể chuyển giao (không có skin hoặc người nhận đã có)
    }
}
