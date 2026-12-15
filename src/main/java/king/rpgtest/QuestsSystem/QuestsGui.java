package king.rpgtest.QuestsSystem;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import java.util.*;
public final class QuestsGui {
    public static final class Menu implements InventoryHolder {
        final Inventory inventory;final Map<Integer,String> quests=new HashMap<>();final int npc,page;
        Menu(int npc,int page){this.npc=npc;this.page=page;inventory=Bukkit.createInventory(this,54,"Nhiệm vụ");}
        public Inventory getInventory(){return inventory;}
    }
    public static void openQuestGUI(Player p){open(p,-1,0);}
    public static void open(Player p,int npc,int page){
        if(!king.rpgtest.PlayerData.PlayerDataManager.canReceiveRpgExp(p))return;
        List<QuestManager.Quest> list=QuestManager.definitions().stream().filter(q->(npc<0||q.start()==npc||q.finish()==npc)&&(q.type()!=QuestManager.Type.HIDDEN||!QuestManager.status(p,q).equals("NEW")||npc>=0&&QuestManager.eligible(p,q))).toList();
        page=Math.max(0,Math.min(page,Math.max(0,(list.size()-1)/45)));Menu menu=new Menu(npc,page);
        for(int i=0;i<45&&page*45+i<list.size();i++){
            var q=list.get(page*45+i);String status=QuestManager.status(p,q);boolean ready=QuestManager.ready(p,q);
            Material material=ready?Material.LIME_DYE:switch(status){case "ACTIVE"->Material.WRITABLE_BOOK;case "DONE"->Material.BOOK;case "CLAIMING"->Material.BARRIER;default->QuestManager.eligible(p,q)?Material.ENCHANTED_BOOK:Material.GRAY_DYE;};
            ItemStack item=new ItemStack(material);var meta=item.getItemMeta();meta.setDisplayName("§e"+q.name());List<String> lore=new ArrayList<>();
            lore.add("§7"+q.type()+" | Lv."+q.level()+" | "+(ready?"READY":status));lore.add("§f"+q.description());
            var stage=QuestManager.currentStage(p,q);if(QuestManager.staged(q)&&stage!=null)lore.add("§bStage "+(QuestManager.stageIndex(p,q)+1)+"/"+QuestManager.stages(q).size()+": "+stage.name()+" ["+stage.mode()+"]");
            for(var o:QuestManager.currentGoals(p,q))lore.add("§7"+o.label()+" §e"+QuestManager.progress(p,q,o)+"/"+o.amount());
            lore.add("§aEXP "+q.reward().exp()+" | Vàng "+q.reward().money());
            lore.add("§7"+String.join(", ",q.reward().items()));
            lore.add("§eChuột trái: nhận / trả");lore.add("§bChuột phải: chỉ hướng NPC");if(q.id().equals(QuestManager.tracked(p)))lore.add("§aĐang theo dõi");lore.add("§7Shift + chuột phải: bỏ nhiệm vụ");
            meta.setLore(lore);item.setItemMeta(meta);menu.inventory.setItem(i,item);menu.quests.put(i,q.id());
        }
        for(int slot:new int[]{45,53}){ItemStack item=new ItemStack(Material.ARROW);var meta=item.getItemMeta();meta.setDisplayName(slot==45?"§eTrang trước":"§eTrang sau");item.setItemMeta(meta);menu.inventory.setItem(slot,item);}
        ItemStack stop=new ItemStack(Material.BARRIER);var sm=stop.getItemMeta();sm.setDisplayName("§cTắt chỉ hướng");stop.setItemMeta(sm);menu.inventory.setItem(49,stop);
        p.openInventory(menu.inventory);
    }
}
