package king.rpgtest.QuestsSystem;

import king.rpgtest.Main;
import king.rpgtest.ItemSystem.ItemInstance;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Admin-only staged editor. A draft is never published until explicit Save. */
public final class QuestEditor implements Listener {
    private static final Map<UUID,Draft> drafts=new HashMap<>();
    private static final Map<UUID,Pending> pending=new ConcurrentHashMap<>();
    private record Pending(Draft draft,Consumer<String> apply,Runnable reopen){}
    private static final class Draft {
        final String id; final Path file; final String original; final YamlConfiguration yaml;
        Draft(String id,Path file,String original,YamlConfiguration yaml){this.id=id;this.file=file;this.original=original;this.yaml=yaml;}
    }
    private static final class Menu implements InventoryHolder {
        final Inventory inv; final Map<Integer,Runnable> buttons=new HashMap<>();
        Menu(String title){inv=Bukkit.createInventory(this,54,title);}
        public Inventory getInventory(){return inv;}
        void button(int slot,Material mat,String name,Runnable action,String... lore){
            ItemStack i=new ItemStack(mat);var m=i.getItemMeta();m.setDisplayName(name);m.setLore(Arrays.asList(lore));i.setItemMeta(m);inv.setItem(slot,i);buttons.put(slot,action);
        }
    }
    private static boolean admin(Player p){return p.isOnline()&&!p.hasMetadata("NPC")&&p.hasPermission("rpgtest.rpg.admin");}
    private static Path dir(){return new File(Main.getPlugin().getDataFolder(),"quests").toPath();}
    private static boolean valid(String s){return s!=null&&s.matches("[a-z0-9_-]{1,64}");}
    private static String id(String s){return s.trim().toLowerCase(Locale.ROOT);}
    private static int integer(String s,int min,int max){int n=Integer.parseInt(s.trim());if(n<min||n>max)throw new IllegalArgumentException("Giá trị "+min+" đến "+max);return n;}
    private static List<String> csv(String s){return s.equals("-")?List.of():Arrays.stream(s.split(",")).map(String::trim).filter(x->!x.isEmpty()).toList();}
    public static void start(){Bukkit.getPluginManager().registerEvents(new QuestEditor(),Main.getPlugin());}
    public static void shutdown(){drafts.clear();pending.clear();}
    private static void prompt(Player p,Draft d,String message,Consumer<String> action,Runnable reopen){
        pending.put(p.getUniqueId(),new Pending(d,action,reopen));p.closeInventory();p.sendMessage("§e[Quest Editor] "+message+" | cancel để hủy nhập.");
    }
    /** Called before the legacy RPG chat handler broadcasts the message. */
    public static boolean capture(AsyncPlayerChatEvent event){
        Player p=event.getPlayer();Pending input=pending.remove(p.getUniqueId());if(input==null)return false;
        event.setCancelled(true);String message=event.getMessage();
        Bukkit.getScheduler().runTask(Main.getPlugin(),()->{
            if(!admin(p)||(input.draft!=null&&drafts.get(p.getUniqueId())!=input.draft))return;
            if(!message.equalsIgnoreCase("cancel"))try{input.apply.accept(message.trim());}catch(RuntimeException ex){p.sendMessage("§c"+Objects.toString(ex.getMessage(),"Dữ liệu không hợp lệ"));}
            input.reopen.run();
        });return true;
    }
    public static void command(Player p,String[] args){
        if(!admin(p)){p.sendMessage("§cKhông có quyền.");return;}
        pending.remove(p.getUniqueId());
        if(args.length>2&&args[1].equalsIgnoreCase("create")){create(p,args[2]);return;}
        if(args.length>2&&args[1].equalsIgnoreCase("edit")){load(p,args[2]);return;}
        if(drafts.containsKey(p.getUniqueId()))editor(p,drafts.get(p.getUniqueId()));else list(p,0);
    }
    private static List<Path> files(){
        try(var stream=Files.list(dir())){return stream.filter(f->f.getFileName().toString().endsWith(".yml")).sorted().toList();}catch(IOException ex){return List.of();}
    }
    private static void list(Player p,int page){
        if(!admin(p))return;List<Path> files=files();int pg=Math.max(0,Math.min(page,Math.max(0,(files.size()-1)/45)));
        Menu m=new Menu("Quest Creator • "+(pg+1));
        for(int i=0;i<45&&pg*45+i<files.size();i++){
            Path f=files.get(pg*45+i);YamlConfiguration y=YamlConfiguration.loadConfiguration(f.toFile());String q=id(y.getString("id",f.getFileName().toString().replace(".yml","")));
            m.button(i,y.getBoolean("enabled",true)?Material.BOOK:Material.GRAY_DYE,"§e"+y.getString("name",q),()->load(p,q),"§7ID: "+q,"§7"+y.getString("type","SIDE"),"§eBấm để sửa");
        }
        m.button(45,Material.ARROW,"§eTrang trước",()->list(p,pg-1));
        m.button(49,Material.EMERALD,"§aTạo nhiệm vụ",()->prompt(p,null,"Nhập ID mới (a-z, 0-9, _ hoặc -)",s->create(p,s),()->{if(!drafts.containsKey(p.getUniqueId()))list(p,pg);}));
        m.button(53,Material.ARROW,"§eTrang sau",()->list(p,pg+1));p.openInventory(m.inv);
    }
    private static void create(Player p,String raw){
        if(drafts.containsKey(p.getUniqueId())){p.sendMessage("§cLưu hoặc hủy bản nháp hiện tại trước.");editor(p,drafts.get(p.getUniqueId()));return;}
        String q=id(raw);if(!valid(q)||QuestManager.get(q)!=null||Files.exists(dir().resolve(q+".yml"))){p.sendMessage("§cID không hợp lệ hoặc đã tồn tại.");return;}
        YamlConfiguration y=new YamlConfiguration();y.set("id",q);y.set("name",q);y.set("description","");y.set("type","SIDE");y.set("enabled",true);y.set("requirements.level",1);y.set("npc.start",-1);y.set("npc.finish",-1);y.createSection("objectives");
        Draft d=new Draft(q,dir().resolve(q+".yml"),null,y);drafts.put(p.getUniqueId(),d);editor(p,d);
    }
    private static void load(Player p,String raw){
        if(drafts.containsKey(p.getUniqueId())){p.sendMessage("§cLưu hoặc hủy bản nháp hiện tại trước.");editor(p,drafts.get(p.getUniqueId()));return;}
        String q=id(raw);if(!valid(q))return;
        for(Path f:files())try{
            String original=Files.readString(f);YamlConfiguration y=new YamlConfiguration();y.loadFromString(original);
            if(!q.equals(id(y.getString("id",f.getFileName().toString().replace(".yml","")))))continue;
            Draft d=new Draft(q,f,original,y);drafts.put(p.getUniqueId(),d);editor(p,d);return;
        }catch(Exception ex){p.sendMessage("§cKhông đọc được "+f.getFileName());}
        p.sendMessage("§cKhông tìm thấy quest.");
    }
    private static void field(Menu m,int slot,Material mat,String title,Player p,Draft d,String path,String tip,Consumer<String> apply){
        m.button(slot,mat,"§e"+title,()->prompt(p,d,tip,apply,()->editor(p,d)),"§7"+Objects.toString(d.yaml.get(path),"-"));
    }
    private static void editor(Player p,Draft d){
        if(!admin(p)||drafts.get(p.getUniqueId())!=d)return;var y=d.yaml;Menu m=new Menu("Quest Editor: "+d.id);
        field(m,10,Material.NAME_TAG,"Tên",p,d,"name","Nhập tên",s->{if(s.isBlank()||s.length()>100)throw new IllegalArgumentException("Tên 1-100 ký tự");y.set("name",s);});
        field(m,11,Material.PAPER,"Mô tả",p,d,"description","Nhập mô tả",s->y.set("description",s));
        m.button(12,Material.BOOK,"§eLoại nhiệm vụ",()->types(p,d),"§7"+y.getString("type"));
        m.button(13,Material.LEVER,"§eKích hoạt",()->{y.set("enabled",!y.getBoolean("enabled",true));editor(p,d);},"§7"+y.getBoolean("enabled",true));
        field(m,14,Material.EXPERIENCE_BOTTLE,"Level yêu cầu",p,d,"requirements.level","Nhập level",s->y.set("requirements.level",integer(s,1,10000)));
        field(m,15,Material.IRON_SWORD,"Class yêu cầu",p,d,"requirements.classes","Nhập class cách nhau dấu phẩy; - để xóa",s->y.set("requirements.classes",csv(s)));
        field(m,16,Material.WRITABLE_BOOK,"Quest tiền đề",p,d,"requirements.completed-quests","Nhập ID cách nhau dấu phẩy; - để xóa",s->y.set("requirements.completed-quests",csv(s)));
        m.button(19,Material.VILLAGER_SPAWN_EGG,"§eNPC giao",()->npcs(p,d,"npc.start",0),"§7"+y.getInt("npc.start",-1));
        m.button(20,Material.VILLAGER_SPAWN_EGG,"§eNPC trả",()->npcs(p,d,"npc.finish",0),"§7"+y.getInt("npc.finish",-1));
        m.button(21,Material.PLAYER_HEAD,"§eChia tiến độ PT",()->{y.set("party.share-kill-progress",!y.getBoolean("party.share-kill-progress"));editor(p,d);},"§7"+y.getBoolean("party.share-kill-progress"));
        m.button(23,Material.TARGET,"§bStage & Objective",()->stages(p,d),"§7Thêm, sửa, sắp xếp Stage");
        m.button(25,Material.CHEST,"§6Phần thưởng",()->rewards(p,d));
        m.button(31,Material.WRITABLE_BOOK,"§bHội thoại NPC",()->dialogues(p,d));
        m.button(45,Material.BARRIER,"§cHủy bản nháp",()->confirm(p,d));
        m.button(49,Material.EMERALD_BLOCK,"§aLưu và áp dụng",()->save(p,d));
        p.openInventory(m.inv);
    }
    private static void dialogues(Player p,Draft d){
        Menu m=new Menu("Hội thoại nhiệm vụ");
        int i=10;for(String mode:List.of("offer","progress","complete")){
            String path="dialog."+mode;
            m.button(i++,Material.WRITABLE_BOOK,"§e"+switch(mode){case "offer"->"Giao nhiệm vụ";case "progress"->"Nhắc tiến độ";default->"Trả nhiệm vụ";},()->dialogPages(p,d,mode,0),"§7"+d.yaml.getStringList(path).size()+" trang");
        }
        m.button(49,Material.ARROW,"Quay lại",()->editor(p,d));p.openInventory(m.inv);
    }
    private static void dialogPages(Player p,Draft d,String mode,int page){
        String path="dialog."+mode;List<String> pages=new ArrayList<>(d.yaml.getStringList(path));
        int pg=Math.max(0,Math.min(page,Math.max(0,(pages.size()-1)/36)));Menu m=new Menu("Lời thoại "+mode);
        for(int i=0;i<36&&pg*36+i<pages.size();i++){
            int index=pg*36+i;
            m.button(i,Material.PAPER,"§eTrang "+(index+1),()->{
                Menu detail=new Menu("Chỉnh trang "+(index+1));
                detail.button(20,Material.WRITABLE_BOOK,"§aSửa nội dung",()->prompt(p,d,"Nhập lời thoại; dùng | để xuống dòng",s->{pages.set(index,s.replace("|","\n"));d.yaml.set(path,pages);},()->dialogPages(p,d,mode,pg)));
                detail.button(24,Material.BARRIER,"§cXóa trang",()->{pages.remove(index);d.yaml.set(path,pages);dialogPages(p,d,mode,pg);});
                detail.button(49,Material.ARROW,"Quay lại",()->dialogPages(p,d,mode,pg));p.openInventory(detail.inv);
            },pages.get(index).split("\\n"));
        }
        m.button(45,Material.ARROW,"Trang trước",()->dialogPages(p,d,mode,pg-1));
        m.button(47,Material.EMERALD,"§aThêm trang",()->{if(pages.size()>=100)return;prompt(p,d,"Nhập lời thoại; dùng | để xuống dòng",s->{pages.add(s.replace("|","\n"));d.yaml.set(path,pages);},()->dialogPages(p,d,mode,(pages.size()-1)/36));});
        m.button(49,Material.ARROW,"Quay lại",()->dialogues(p,d));m.button(53,Material.ARROW,"Trang sau",()->dialogPages(p,d,mode,pg+1));p.openInventory(m.inv);
    }
    private static void types(Player p,Draft d){
        Menu m=new Menu("Loại nhiệm vụ");int i=0;for(var type:QuestManager.Type.values())m.button(i++,Material.BOOK,"§e"+type,()->{d.yaml.set("type",type.name());editor(p,d);});
        m.button(49,Material.ARROW,"§eQuay lại",()->editor(p,d));p.openInventory(m.inv);
    }
    private static void npcs(Player p,Draft d,String path,int page){
        List<net.citizensnpcs.api.npc.NPC> list=new ArrayList<>();for(var npc:CitizensAPI.getNPCRegistry())if(!npc.isSpawned()||npc.getEntity()==null||!king.rpgtest.NPCSystem.CompanionAI.isBot(npc.getEntity()))list.add(npc);
        list.sort(Comparator.comparingInt(n->n.getId()));int pg=Math.max(0,Math.min(page,Math.max(0,(list.size()-1)/45)));Menu m=new Menu("Chọn NPC");
        for(int i=0;i<45&&pg*45+i<list.size();i++){var n=list.get(pg*45+i);m.button(i,Material.PLAYER_HEAD,"§e"+n.getName(),()->{d.yaml.set(path,n.getId());editor(p,d);},"§7ID "+n.getId());}
        m.button(45,Material.ARROW,"Trang trước",()->npcs(p,d,path,pg-1));
        m.button(47,Material.BARRIER,"Không gắn NPC",()->{d.yaml.set(path,-1);editor(p,d);});
        m.button(49,Material.ARROW,"Quay lại",()->editor(p,d));
        m.button(51,Material.PAPER,"Nhập ID",()->prompt(p,d,"Nhập ID Citizens (-1 = không gắn)",s->d.yaml.set(path,integer(s,-1,Integer.MAX_VALUE)),()->editor(p,d)));
        m.button(53,Material.ARROW,"Trang sau",()->npcs(p,d,path,pg+1));p.openInventory(m.inv);
    }
    private static List<String> stageOrder(Draft d){
        var sec=d.yaml.getConfigurationSection("stages");if(sec==null)return new ArrayList<>();
        List<String> order=new ArrayList<>(d.yaml.getStringList("stage-order"));if(order.isEmpty())order.addAll(sec.getKeys(false));return order;
    }
    private static void stages(Player p,Draft d){
        Menu m=new Menu("Stage Editor");List<String> order=stageOrder(d);
        if(order.isEmpty()){
            m.button(10,Material.BOOK,"§eMục tiêu kiểu cũ",()->objectives(p,d,"objectives"),"§7Không tự chuyển stage");
            m.button(13,Material.EMERALD,"§aChuyển sang Stage Engine",()->{
                var old=d.yaml.getConfigurationSection("objectives");
                if(old!=null)for(var entry:old.getValues(true).entrySet())if(!(entry.getValue() instanceof org.bukkit.configuration.ConfigurationSection))d.yaml.set("stages.stage_1.objectives."+entry.getKey(),entry.getValue());
                d.yaml.set("stages.stage_1.name","Giai đoạn 1");d.yaml.set("stages.stage_1.mode","ALL");
                d.yaml.set("stage-order",List.of("stage_1"));d.yaml.set("objectives",null);d.yaml.set("completion.automatic",true);stages(p,d);
            });
        }else{
            for(int i=0;i<order.size()&&i<32;i++){String key=order.get(i);String root="stages."+key;
                m.button(i,Material.BOOK,"§e"+(i+1)+". "+d.yaml.getString(root+".name",key),()->stage(p,d,key),"§7"+d.yaml.getString(root+".mode","ALL"),"§7"+goals(d,root+".objectives").size()+" mục tiêu");}
            m.button(47,Material.EMERALD,"§aThêm Stage",()->{if(order.size()>=32)return;prompt(p,d,"Nhập ID Stage",v->{String key=id(v);if(!valid(key)||order.contains(key))throw new IllegalArgumentException("ID không hợp lệ/trùng");d.yaml.set("stages."+key+".name",key);d.yaml.set("stages."+key+".mode","ALL");order.add(key);d.yaml.set("stage-order",order);},()->stages(p,d));});
            m.button(51,Material.LEVER,"§eTự trao thưởng khi hết Stage",()->{d.yaml.set("completion.automatic",!d.yaml.getBoolean("completion.automatic",true));stages(p,d);},"§7"+d.yaml.getBoolean("completion.automatic",true));
            m.button(52,Material.PAPER,"§eThông báo END",()->prompt(p,d,"Nhập thông báo hoàn thành",v->d.yaml.set("completion.message",v),()->stages(p,d)));
        }
        m.button(49,Material.ARROW,"Quay lại",()->editor(p,d));p.openInventory(m.inv);
    }
    private static void stage(Player p,Draft d,String key){
        String root="stages."+key;Menu m=new Menu("Stage: "+key);List<String> order=stageOrder(d);
        field(m,10,Material.NAME_TAG,"Tên Stage",p,d,root+".name","Nhập tên Stage",v->d.yaml.set(root+".name",v));
        m.button(12,Material.LEVER,"§eChế độ",()->{var values=QuestManager.StageMode.values();var current=QuestManager.StageMode.valueOf(d.yaml.getString(root+".mode","ALL"));d.yaml.set(root+".mode",values[(current.ordinal()+1)%values.length].name());stage(p,d,key);},"§7"+d.yaml.getString(root+".mode","ALL"),"§7ALL / ANY / SEQUENTIAL");
        m.button(14,Material.TARGET,"§aMục tiêu",()->objectives(p,d,root+".objectives"));
        m.button(16,Material.WRITABLE_BOOK,"§eHội thoại Stage",()->prompt(p,d,"Nhập lời thoại; | phân cách trang; - để xóa",v->d.yaml.set(root+".dialogue",v.equals("-")?List.of():Arrays.asList(v.split("\\|"))),()->stage(p,d,key)));
        m.button(22,Material.PAPER,"§eThông báo hoàn thành Stage",()->prompt(p,d,"Nhập thông báo",v->d.yaml.set(root+".complete-message",v),()->stage(p,d,key)));
        for(int slot:new int[]{27,35})m.button(slot,Material.ARROW,slot==27?"§eĐưa lên":"§eĐưa xuống",()->{int i=order.indexOf(key),j=i+(slot==27?-1:1);if(j>=0&&j<order.size()){Collections.swap(order,i,j);d.yaml.set("stage-order",order);}stages(p,d);});
        m.button(31,Material.BOOK,"§eSao chép Stage",()->{if(order.size()>=32)return;prompt(p,d,"Nhập ID Stage mới",v->{String dest=id(v);if(!valid(dest)||order.contains(dest))throw new IllegalArgumentException("ID không hợp lệ/trùng");var sec=d.yaml.getConfigurationSection(root);for(var entry:sec.getValues(true).entrySet())if(!(entry.getValue() instanceof org.bukkit.configuration.ConfigurationSection))d.yaml.set("stages."+dest+"."+entry.getKey(),entry.getValue());order.add(dest);d.yaml.set("stage-order",order);},()->stages(p,d));});
        m.button(45,Material.BARRIER,"§cXóa Stage",()->{if(order.size()<=1){p.sendMessage("§cPhải giữ ít nhất một Stage.");return;}Menu c=new Menu("Xác nhận xóa Stage");c.button(22,Material.RED_WOOL,"§cXóa "+key,()->{d.yaml.set(root,null);order.remove(key);d.yaml.set("stage-order",order);stages(p,d);});c.button(49,Material.ARROW,"Hủy",()->stage(p,d,key));p.openInventory(c.inv);});
        m.button(49,Material.ARROW,"Quay lại",()->stages(p,d));p.openInventory(m.inv);
    }
    private static Set<String> goals(Draft d,String base){var sec=d.yaml.getConfigurationSection(base);return sec==null?Set.of():sec.getKeys(false);}
    private static void objectives(Player p,Draft d,String base){
        Menu m=new Menu("Mục tiêu nhiệm vụ");int i=0;
        for(String key:goals(d,base)){String path=base+"."+key;m.button(i++,Material.PAPER,"§e"+key,()->objective(p,d,base,key),"§7"+d.yaml.getString(path+".type"),"§7"+d.yaml.getString(path+".target")+" x"+d.yaml.getInt(path+".amount",1));}
        m.button(47,Material.EMERALD,"§aThêm mục tiêu",()->{
            if(goals(d,base).size()>=32){p.sendMessage("§cTối đa 32 mục tiêu.");return;}
            prompt(p,d,"Nhập ID mục tiêu",s->{String key=id(s);if(!valid(key)||goals(d,base).contains(key))throw new IllegalArgumentException("ID không hợp lệ/trùng");String path=base+"."+key;d.yaml.set(path+".type","KILL_MOB");d.yaml.set(path+".target","*");d.yaml.set(path+".amount",1);d.yaml.set(path+".label",key);},()->objectives(p,d,base));
        });
        m.button(49,Material.ARROW,"Quay lại",()->stages(p,d));p.openInventory(m.inv);
    }
    private static void objective(Player p,Draft d,String base,String key){
        String path=base+"."+key;Menu m=new Menu("Objective: "+key);
        m.button(10,Material.TARGET,"§eLoại",()->{Menu types=new Menu("Chọn loại mục tiêu");int i=0;for(var goal:QuestManager.Goal.values())types.button(i++,Material.PAPER,"§e"+goal,()->{d.yaml.set(path+".type",goal.name());objective(p,d,base,key);});types.button(49,Material.ARROW,"Quay lại",()->objective(p,d,base,key));p.openInventory(types.inv);},"§7"+d.yaml.getString(path+".type"));
        boolean talk="TALK_NPC".equals(d.yaml.getString(path+".type"));
        if(talk){
            m.button(12,Material.NAME_TAG,"§eNhập ID NPC cần nói chuyện",()->prompt(p,d,"Nhập Citizens NPC ID",v->setTalkNpc(d,path,integer(v,0,Integer.MAX_VALUE)),()->objective(p,d,base,key)),"§7"+d.yaml.getString(path+".target","Chưa chọn"),"§aTự dẫn đường tới NPC");
            m.button(13,Material.PLAYER_HEAD,"§aChọn NPC trong danh sách",()->talkNpcs(p,d,base,key,0));
        }else{
        m.button(12,Material.NAME_TAG,"§eTarget",()->prompt(p,d,"Nhập ID mob/item/quest/NPC, hoặc world,x,y,z,radius",s->d.yaml.set(path+".target",s),()->objective(p,d,base,key)),"§7"+d.yaml.getString(path+".target"));
        }
        m.button(14,Material.PAPER,"§eSố lượng",()->prompt(p,d,"Nhập số lượng",s->d.yaml.set(path+".amount",integer(s,1,1000000)),()->objective(p,d,base,key)),"§7"+d.yaml.getInt(path+".amount",1));
        m.button(16,Material.WRITABLE_BOOK,"§eMô tả",()->prompt(p,d,"Nhập mô tả mục tiêu",s->d.yaml.set(path+".label",s),()->objective(p,d,base,key)),"§7"+d.yaml.getString(path+".label"));
        m.button(21,Material.COMPASS,"§aLấy vị trí hiện tại",()->{Location l=p.getLocation();d.yaml.set(path+".type","VISIT_LOCATION");d.yaml.set(path+".target",l.getWorld().getName()+","+l.getBlockX()+","+l.getBlockY()+","+l.getBlockZ()+",3");objective(p,d,base,key);});
        m.button(23,Material.CHEST,"§aLấy ID item trên tay",()->{String def=ItemInstance.definition(p.getInventory().getItemInMainHand());if(def==null){p.sendMessage("§cKhông có item RPG.");return;}d.yaml.set(path+".target",def.replaceFirst("(?i)\\.yml$",""));objective(p,d,base,key);});
        if(!talk)m.button(30,Material.COMPASS,"§aĐặt điểm chỉ đường tại đây",()->{Location l=p.getLocation();d.yaml.set(path+".waypoint",l.getWorld().getName()+","+l.getX()+","+l.getY()+","+l.getZ());objective(p,d,base,key);},"§7"+d.yaml.getString(path+".waypoint","Chưa đặt"));
        if(!talk)m.button(32,Material.PAPER,"§eNhập điểm chỉ đường",()->prompt(p,d,"Nhập world,x,y,z hoặc - để xóa",v->{if(v.equals("-")){d.yaml.set(path+".waypoint",null);return;}String[] a=v.split(",");if(a.length!=4||Bukkit.getWorld(a[0])==null)throw new IllegalArgumentException("World hoặc tọa độ không hợp lệ");for(int i=1;i<4;i++)if(!Double.isFinite(Double.parseDouble(a[i])))throw new IllegalArgumentException("Tọa độ không hợp lệ");d.yaml.set(path+".waypoint",v);},()->objective(p,d,base,key)));
        m.button(45,Material.BARRIER,"§cXóa mục tiêu",()->{Menu c=new Menu("Xác nhận xóa mục tiêu");c.button(22,Material.RED_WOOL,"§cXóa "+key,()->{d.yaml.set(path,null);objectives(p,d,base);});c.button(49,Material.ARROW,"Hủy",()->objective(p,d,base,key));p.openInventory(c.inv);});
        m.button(49,Material.ARROW,"Quay lại",()->objectives(p,d,base));p.openInventory(m.inv);
    }
    private static void setTalkNpc(Draft d,String path,int id){
        var npc=CitizensAPI.getNPCRegistry().getById(id);
        if(npc==null)throw new IllegalArgumentException("NPC không tồn tại: "+id);
        if(npc.isSpawned()&&npc.getEntity()!=null&&king.rpgtest.NPCSystem.CompanionAI.isBot(npc.getEntity()))throw new IllegalArgumentException("Không chọn bot chiến đấu");
        d.yaml.set(path+".target",Integer.toString(id));
        d.yaml.set(path+".waypoint",null);
    }
    private static void talkNpcs(Player p,Draft d,String base,String key,int page){
        String path=base+"."+key;
        List<net.citizensnpcs.api.npc.NPC> list=new ArrayList<>();
        for(var npc:CitizensAPI.getNPCRegistry())if(!npc.isSpawned()||npc.getEntity()==null||!king.rpgtest.NPCSystem.CompanionAI.isBot(npc.getEntity()))list.add(npc);
        list.sort(Comparator.comparingInt(n->n.getId()));
        int pg=Math.max(0,Math.min(page,Math.max(0,(list.size()-1)/45)));
        Menu m=new Menu("NPC cần nói chuyện");
        for(int i=0;i<45&&pg*45+i<list.size();i++){
            var n=list.get(pg*45+i);m.button(i,Material.PLAYER_HEAD,"§e"+n.getName(),()->{setTalkNpc(d,path,n.getId());objective(p,d,base,key);},"§7ID "+n.getId(),"§aTrack vị trí NPC tự động");
        }
        m.button(45,Material.ARROW,"Trang trước",()->talkNpcs(p,d,base,key,pg-1));
        m.button(49,Material.ARROW,"Quay lại",()->objective(p,d,base,key));
        m.button(53,Material.ARROW,"Trang sau",()->talkNpcs(p,d,base,key,pg+1));p.openInventory(m.inv);
    }
    private static void rewards(Player p,Draft d){
        Menu m=new Menu("Phần thưởng");var y=d.yaml;
        m.button(10,Material.EXPERIENCE_BOTTLE,"§eEXP",()->prompt(p,d,"Nhập EXP",s->y.set("rewards.exp",integer(s,0,1000000)),()->rewards(p,d)),"§7"+y.getInt("rewards.exp"));
        m.button(12,Material.GOLD_INGOT,"§eVàng",()->prompt(p,d,"Nhập tiền",s->{double n=Double.parseDouble(s);if(!Double.isFinite(n)||n<0||n>1e9)throw new IllegalArgumentException("Tiền không hợp lệ");y.set("rewards.money",n);},()->rewards(p,d)),"§7"+y.getDouble("rewards.money"));
        m.button(14,Material.NETHER_STAR,"§eStat points",()->prompt(p,d,"Nhập điểm",s->y.set("rewards.stat-points",integer(s,0,1000)),()->rewards(p,d)),"§7"+y.getInt("rewards.stat-points"));
        m.button(16,Material.ENCHANTED_BOOK,"§eSkill points",()->prompt(p,d,"Nhập điểm",s->y.set("rewards.skill-points",integer(s,0,1000)),()->rewards(p,d)),"§7"+y.getInt("rewards.skill-points"));
        m.button(22,Material.CHEST,"§eDanh sách item",()->prompt(p,d,"Nhập id số_lượng, id số_lượng; - để xóa hết",s->y.set("rewards.items",csv(s)),()->rewards(p,d)),y.getStringList("rewards.items").toArray(String[]::new));
        m.button(24,Material.EMERALD,"§aThêm item đang cầm",()->{String def=ItemInstance.definition(p.getInventory().getItemInMainHand());if(def==null){p.sendMessage("§cKhông có item RPG.");return;}List<String> items=new ArrayList<>(y.getStringList("rewards.items"));items.add(def.replaceFirst("(?i)\\.yml$","")+" 1");y.set("rewards.items",items);rewards(p,d);});
        m.button(49,Material.ARROW,"Quay lại",()->editor(p,d));p.openInventory(m.inv);
    }
    private static void confirm(Player p,Draft d){Menu m=new Menu("Hủy bản nháp?");m.button(22,Material.RED_WOOL,"§cHủy thay đổi",()->{drafts.remove(p.getUniqueId());pending.remove(p.getUniqueId());list(p,0);});m.button(49,Material.ARROW,"Quay lại",()->editor(p,d));p.openInventory(m.inv);}
    private static void save(Player p,Draft d){
        if(!admin(p)||drafts.get(p.getUniqueId())!=d)return;
        try{
            var y=d.yaml;List<String> bases=new ArrayList<>();List<String> order=stageOrder(d);if(order.isEmpty())bases.add("objectives");else for(String stage:order){if(!valid(stage))throw new IllegalArgumentException("Stage ID");QuestManager.StageMode.valueOf(y.getString("stages."+stage+".mode","ALL"));bases.add("stages."+stage+".objectives");}for(String base:bases)if(goals(d,base).isEmpty()||goals(d,base).size()>32)throw new IllegalArgumentException("Mỗi Stage cần 1-32 mục tiêu");
            QuestManager.Type.valueOf(y.getString("type","SIDE"));
            for(String path:List.of("npc.start","npc.finish")){int npc=y.getInt(path,-1);if(npc>=0&&CitizensAPI.getNPCRegistry().getById(npc)==null)throw new IllegalArgumentException("NPC không tồn tại: "+npc);}
            for(String req:y.getStringList("requirements.completed-quests"))if(!valid(req)||req.equals(d.id)||QuestManager.get(req)==null)throw new IllegalArgumentException("Quest tiền đề không hợp lệ: "+req);
            for(String base:bases)for(String key:goals(d,base)){
                String path=base+"."+key;var type=QuestManager.Goal.valueOf(y.getString(path+".type"));String target=y.getString(path+".target","*");integer(Integer.toString(y.getInt(path+".amount")),1,1000000);
                if(type==QuestManager.Goal.TALK_NPC&&CitizensAPI.getNPCRegistry().getById(integer(target,0,Integer.MAX_VALUE))==null)throw new IllegalArgumentException("NPC mục tiêu không tồn tại");
                if(type==QuestManager.Goal.VISIT_LOCATION){String[] a=target.split(",");if(a.length!=5||Bukkit.getWorld(a[0])==null)throw new IllegalArgumentException("Vị trí không hợp lệ");for(int i=1;i<5;i++)if(!Double.isFinite(Double.parseDouble(a[i])))throw new IllegalArgumentException("Tọa độ không hợp lệ");if(Double.parseDouble(a[4])<=0)throw new IllegalArgumentException("Radius phải >0");}
                if((type==QuestManager.Goal.COLLECT_ITEM||type==QuestManager.Goal.DELIVER_ITEM)&&!valid(target))throw new IllegalArgumentException("Item ID không hợp lệ: "+target);
            }
            int total=0;for(String spec:y.getStringList("rewards.items")){String[] a=spec.trim().split("\\s+");if(a.length>2||!valid(a[0]))throw new IllegalArgumentException("Item reward không hợp lệ");total+=a.length==2?integer(a[1],1,64):1;if(total>128)throw new IllegalArgumentException("Tối đa 128 reward items");}
            String current=Files.exists(d.file)?Files.readString(d.file):null;if(!Objects.equals(current,d.original))throw new IllegalArgumentException("File đã đổi bởi admin khác; hủy và mở lại.");
            Path temp=Files.createTempFile(dir(),"quest-",".tmp");try{y.save(temp.toFile());Files.move(temp,d.file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(temp);}
            QuestManager.reload();drafts.remove(p.getUniqueId());pending.remove(p.getUniqueId());p.sendMessage("§aĐã lưu "+d.id);list(p,0);
        }catch(Exception ex){p.sendMessage("§cKhông lưu: "+ex.getMessage());}
    }
    @EventHandler public void click(InventoryClickEvent e){
        if(!(e.getView().getTopInventory().getHolder() instanceof Menu m))return;e.setCancelled(true);
        if(!(e.getWhoClicked() instanceof Player p)||!admin(p)||e.getRawSlot()<0||e.getRawSlot()>=54)return;
        Runnable action=m.buttons.get(e.getRawSlot());if(action!=null)Bukkit.getScheduler().runTask(Main.getPlugin(),()->{if(admin(p)&&p.getOpenInventory().getTopInventory().getHolder()==m)action.run();});
    }
    @EventHandler public void drag(InventoryDragEvent e){if(e.getView().getTopInventory().getHolder() instanceof Menu)e.setCancelled(true);}
    @EventHandler public void quit(PlayerQuitEvent e){drafts.remove(e.getPlayer().getUniqueId());pending.remove(e.getPlayer().getUniqueId());}
}
