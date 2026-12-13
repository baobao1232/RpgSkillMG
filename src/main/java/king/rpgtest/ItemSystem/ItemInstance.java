package king.rpgtest.ItemSystem;
import king.rpgtest.Main;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import java.util.UUID;

/** Stable identity for generated items; never re-roll an existing instance. */
public final class ItemInstance {
    private ItemInstance(){}
    private static NamespacedKey key(String name){return new NamespacedKey(Main.getPlugin(),name);}
    public static UUID id(ItemStack item){
        if(item==null||!item.hasItemMeta())return null;
        String raw=item.getItemMeta().getPersistentDataContainer().get(key("uuid_item"),PersistentDataType.STRING);
        if(raw==null)return null;
        try{return UUID.fromString(raw);}catch(IllegalArgumentException ex){return null;}
    }
    public static String definition(ItemStack item){
        if(item==null||!item.hasItemMeta())return null;
        var pdc=item.getItemMeta().getPersistentDataContainer();
        return pdc.get(key("filename"),PersistentDataType.STRING);
    }
    public static ItemStack initialize(ItemStack item,String definition,boolean independent){
        if(item==null||item.getType().isAir())return null;
        var meta=item.getItemMeta();if(meta==null)return null;
        var pdc=meta.getPersistentDataContainer();
        pdc.set(key("filename"),PersistentDataType.STRING,definition);
        pdc.set(key("item_schema"),PersistentDataType.INTEGER,1);
        if(independent){
            if(id(item)==null)pdc.set(key("uuid_item"),PersistentDataType.STRING,UUID.randomUUID().toString());
            meta.setMaxStackSize(1);
            item.setAmount(1);
        }else pdc.remove(key("uuid_item"));
        item.setItemMeta(meta);return item;
    }
    /** Identification generates the intended revealed stats but keeps the original identity. */
    public static ItemStack identified(ItemStack original,ItemStack revealed){
        if(original==null||original.getAmount()!=1||revealed==null||!revealed.hasItemMeta())return null;
        String def=definition(original);
        if(def==null||!def.equalsIgnoreCase(definition(revealed)))return null;
        var meta=revealed.getItemMeta();var pdc=meta.getPersistentDataContainer();
        UUID originalId=id(original);
        if(originalId!=null)pdc.set(key("uuid_item"),PersistentDataType.STRING,originalId.toString());
        pdc.remove(key("unidentified"));
        revealed.setItemMeta(meta);
        return initialize(revealed,def,true);
    }
}
