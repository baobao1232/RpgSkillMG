package king.rpgtest.ItemSystem.ItemSkinSystem;

import java.util.ArrayList;
import java.util.List;

public class ItemSkinData {
    public List<String> skins = new ArrayList<>();

    public boolean hasSkin(String id) {
        return skins.contains(id);
    }

    public void addSkin(String id) {
        if (!skins.contains(id)) {
            skins.add(id);
        }
    }
}
