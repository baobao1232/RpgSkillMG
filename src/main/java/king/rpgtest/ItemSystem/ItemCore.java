package king.rpgtest.ItemSystem;

import king.rpgtest.Main;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.ChatColor;
import java.io.File;
import java.util.*;
import java.util.regex.Pattern;

/** Content-pack defaults only; existing custom item definitions keep their explicit rarity/set. */
public final class ItemCore {
    private ItemCore() {}
    private static YamlConfiguration cfg = new YamlConfiguration();
    private static final String[] RARITIES={"normal","uncommon","rare","epic","legend"};
    private static final String[] COLORS={"§f","§a","§b","§5","§6"};
    private static final String[] LABELS={"Thường","Tinh lương","Hiếm","Sử thi","Huyền thoại"};
    private static final int[] DEFAULT_WEIGHTS={550,280,120,45,5};
    private static final Pattern PACK=Pattern.compile("gl_(kisi|kiemkhach|xathu|mucsu|phapsu|thuatsi|trieuhoisu|nhaccong)_(weapon|helmet|chest|legs|boots|ring|necklace|bracelet)_(1|15|30|50)");
    private static NamespacedKey key(String k){return new NamespacedKey(Main.getPlugin(),k);}
    public static void load(){
        File file=new File(Main.getPlugin().getDataFolder(),"item-core.yml");
        if(!file.exists())Main.getPlugin().saveResource("item-core.yml",false);
        cfg=YamlConfiguration.loadConfiguration(file);
    }
    public static int wear(){return Math.max(0,Math.min(100,cfg.getInt("wear.per-hit",1)));}
    public static void apply(ItemStack item, ItemMeta meta, File file, org.bukkit.configuration.ConfigurationSection variant){
        var match=PACK.matcher(file.getName().replaceFirst("\\.yml$",""));
        if(!match.matches()||!file.toPath().toAbsolutePath().normalize().startsWith(new File(Main.getPlugin().getDataFolder(),"items/content_pack").toPath().toAbsolutePath().normalize()))return;
        var pdc=meta.getPersistentDataContainer();
        if(pdc.has(key("core_roll"),PersistentDataType.BYTE))return;
        pdc.set(key("core_roll"),PersistentDataType.BYTE,(byte)1);
        String part=match.group(2),cl=match.group(1); int level=Integer.parseInt(match.group(3));
        int scale=level==1?1:level==15?2:level==30?3:5;
        List<String> lore=meta.hasLore()?new ArrayList<>(meta.getLore()):new ArrayList<>();
        if(cfg.getBoolean("rarity.enabled",true)&&"normal".equalsIgnoreCase(variant.getString("rarity","normal"))){
            int rank=roll();
            pdc.set(key("rarity"),PersistentDataType.STRING,RARITIES[rank]);
            if(meta.hasDisplayName())meta.setDisplayName(COLORS[rank]+ChatColor.stripColor(meta.getDisplayName()));
            lore.add(COLORS[rank]+"Phẩm chất: "+LABELS[rank]);
            List<String> pool=new ArrayList<>(part.equals("weapon")?List.of("STR","AP","DEX","DEF","ID","EVA"):List.of("HP","MP","DEF","DEX","EVA","HPREGEN","MPREGEN","STR","AP"));
            pool.removeIf(stat->pdc.getOrDefault(key(stat),PersistentDataType.INTEGER,0)!=0);
            // Do not give the opposite attack type as a random weapon affix.
            if(part.equals("weapon"))pool.remove(List.of("kisi","kiemkhach","xathu").contains(cl)?"AP":"STR");
            Collections.shuffle(pool);
            for(int i=0;i<Math.min(rank,pool.size());i++){
                String stat=pool.get(i);int value=java.util.concurrent.ThreadLocalRandom.current().nextInt(1,scale+1);
                pdc.set(key(stat),PersistentDataType.INTEGER,value);
                String line="§7"+stat+": %stats_"+stat.toLowerCase(Locale.ROOT)+"%";
                lore.add(new ItemManager(Main.getPlugin()).replaceAllStatPlaceholders(line,pdc));
            }
        }
        if(cfg.getBoolean("sets.enabled",true)&&List.of("helmet","chest","legs","boots").contains(part)&&!variant.contains("item_set")){
            String id="gl_"+cl+"_"+level;
            pdc.set(key("item_set"),PersistentDataType.STRING,id);
            lore.addAll(SetBonusManager.describe(id));
        }
        meta.setLore(lore);
    }
    private static int roll(){
        long total=0;int[] weights=new int[5];
        for(int i=0;i<5;i++){weights[i]=Math.max(0,Math.min(1000000,cfg.getInt("rarity.weights."+RARITIES[i],DEFAULT_WEIGHTS[i])));total+=weights[i];}
        if(total==0)return 0;
        long n=java.util.concurrent.ThreadLocalRandom.current().nextLong(total);
        for(int i=0;i<5;i++){n-=weights[i];if(n<0)return i;}return 0;
    }
    public static boolean salvage(Player player,ItemManager manager,String confirmation){
        if(!cfg.getBoolean("salvage.enabled",true)||king.rpgtest.CombatSystem.CombatTag.deny(player,"trade"))return true;
        if(player.isDead()||player.getGameMode()!=org.bukkit.GameMode.SURVIVAL||king.rpgtest.PlayerDeathSystem.PlayerDeathManager.isPlayerDead(player.getUniqueId())||king.rpgtest.PlayerData.PlayerDataManager.getCharacterData(player)==null)return true;
        ItemStack item=player.getInventory().getItemInMainHand();
        String def=ItemInstance.definition(item);UUID id=ItemInstance.id(item);
        if(def==null||!PACK.matcher(def).matches()||id==null||item.getAmount()!=1||ItemManager.isItemUnidentified(item)){player.sendMessage("§cChỉ phân giải trang bị content pack đã giám định.");return true;}
        var pdc=item.getItemMeta().getPersistentDataContainer();
        if(pdc.getOrDefault(key("lvcuonghoa"),PersistentDataType.INTEGER,0)>0){player.sendMessage("§cKhông phân giải trang bị đã cường hóa.");return true;}
        for(int i=1;i<=ItemManager.runeSlotCount(pdc);i++){String rune=pdc.get(key("slot_rune_"+i),PersistentDataType.STRING);if(rune!=null&&!rune.equalsIgnoreCase("NONE")){player.sendMessage("§cKhông phân giải trang bị đã khảm Rune.");return true;}}
        int rank=Arrays.asList(RARITIES).indexOf(pdc.getOrDefault(key("rarity"),PersistentDataType.STRING,"normal"));rank=Math.max(0,rank);
        int amount=1+rank+Math.max(0,pdc.getOrDefault(key("level_required"),PersistentDataType.INTEGER,0)/15);
        if(!id.toString().equals(confirmation)){player.sendMessage("§ePhân giải "+item.getItemMeta().getDisplayName()+" §e→ "+amount+" nguyên liệu"+(rank>=3?" + 1 tinh thể":"")+". Xác nhận: /it salvage "+id);return true;}
        ItemStack reward=manager.loadItemFromFileWithName(cfg.getString("salvage.material","gl_iron_fragment"));
        ItemStack bonus=rank>=3?manager.loadItemFromFileWithName(cfg.getString("salvage.bonus-material","gl_magic_crystal")):null;
        if(reward==null||reward.getMaxStackSize()<amount||(rank>=3&&(bonus==null||bonus.getMaxStackSize()<1))){player.sendMessage("§cConfig nguyên liệu không hợp lệ.");return true;}
        reward.setAmount(amount);
        ItemStack[] before=Arrays.stream(player.getInventory().getStorageContents()).map(x->x==null?null:x.clone()).toArray(ItemStack[]::new);
        player.getInventory().setItemInMainHand(null);
        if(!player.getInventory().addItem(reward).isEmpty()||(bonus!=null&&!player.getInventory().addItem(bonus).isEmpty())){
            player.getInventory().setStorageContents(before);player.sendMessage("§cKhông đủ chỗ chứa nguyên liệu.");return true;
        }
        king.rpgtest.QuestsSystem.QuestManager.record(player,king.rpgtest.QuestsSystem.QuestManager.Goal.SALVAGE_ITEM,ItemInstance.definition(item),1);
        NativeEquipmentListener.queue(player);player.sendMessage("§aPhân giải thành công.");return true;
    }
}
