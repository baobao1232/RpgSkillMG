package king.rpgtest.NPCSystem;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.*;
import king.rpgtest.SkillSystem.*;
import king.rpgtest.CombatSystem.Mobs.*;
import net.citizensnpcs.api.CitizensAPI;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.util.*;

/** Companion mode uses existing NPC character data and actual skill implementations. */
public final class CompanionAI implements Listener {
    private record Focus(LivingEntity target,long expires){}
    private static final Map<UUID,Focus> focus=new HashMap<>();
    private static final Map<UUID,Focus> attackers=new HashMap<>();
    private static final Map<UUID,TextDisplay> labels=new HashMap<>();
    private static final Map<UUID,String> labelText=new HashMap<>();
    private static final Map<UUID,String> casting=new HashMap<>();
    private static final Map<UUID,Long> castUntil=new HashMap<>();
    private static final String LABEL_TAG="rpgtest_bot_nameplate";
    private static String classLabel(String cls){return switch(cls.toUpperCase(Locale.ROOT)){
        case "KISI"->"Kị Sĩ";case "KIEMKHACH"->"Kiếm Khách";case "XATHU"->"Xạ Thủ";case "MUCSU"->"Mục Sư";
        case "PHAPSUNGUYENTO"->"Pháp Sư Nguyên Tố";case "THUATSI"->"Thuật Sĩ";case "TRIEUHOISU"->"Triệu Hồi Sư";case "NHACCONG"->"Nhạc Công";default->cls;};}
    private static void label(Player bot,NPCSkillUser u){
        UUID id=bot.getUniqueId();TextDisplay d=labels.get(id);
        Location at=bot.getLocation().add(0,bot.getHeight()+.35,0);
        if(d==null||!d.isValid()||!d.getWorld().equals(bot.getWorld())){
            if(d!=null)d.remove();
            d=bot.getWorld().spawn(at,TextDisplay.class,x->{
                x.addScoreboardTag(LABEL_TAG);x.setPersistent(false);x.setGravity(false);
                x.setBillboard(Display.Billboard.CENTER);x.setShadowed(true);x.setSeeThrough(false);
                x.setDefaultBackground(false);x.setBackgroundColor(Color.fromARGB(0,0,0,0));x.setViewRange(1.0f);x.setTeleportDuration(2);
                var tr=x.getTransformation();tr.getScale().set(.85f,.85f,.85f);x.setTransformation(tr);
            });labels.put(id,d);labelText.remove(id);
            var npc=CitizensAPI.getNPCRegistry().getNPC(bot);
            if(npc!=null)npc.data().setPersistent("nameplate-visible",false);
            bot.setCustomNameVisible(false);
        }
        String cast=castUntil.getOrDefault(id,0L)>System.currentTimeMillis()?casting.get(id):null;
        String text="§e"+u.getName()+" §7[Lv."+u.getLevel()+"]\n§b"+classLabel(u.getClassName())+
            "\n§cHP "+(int)Math.ceil(bot.getHealth())+"/"+(int)bot.getMaxHealth()+" §9MP "+u.getMana()+"/"+u.getCharacterData().getMAXMP()+
            (cast==null?"":"\n§6✦ "+cast);
        if(!text.equals(labelText.get(id))){
            d.text(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(text));
            labelText.put(id,text);
        }
        d.teleport(at);
    }
    public static void casting(Player p,String skill,long ticks){
        if(!isBot(p))return;casting.put(p.getUniqueId(),skill);castUntil.put(p.getUniqueId(),System.currentTimeMillis()+ticks*50L+500);
    }
    private static LivingEntity threat(Player bot,Player leader){
        long now=System.currentTimeMillis();Focus f=attackers.get(bot.getUniqueId());
        if(f!=null&&f.expires>now&&target(f.target)&&near(bot,f.target,20))return f.target;
        attackers.remove(bot.getUniqueId());
        LivingEntity best=null;double score=Double.POSITIVE_INFINITY;
        for(Entity e:bot.getNearbyEntities(14,8,14)){
            if(!(e instanceof Mob mob)||!target(mob)||!DamageSystem.canHit(bot,mob))continue;
            LivingEntity victim=mob.getTarget();
            if(!(victim instanceof Player p)||!PartyManager.getPartyMembers(bot).contains(p))continue;
            double rank=bot.getLocation().distanceSquared(mob.getLocation())+(p.equals(bot)?0:36);
            if(rank<score){best=mob;score=rank;}
        }
        return best;
    }
    private static final Map<UUID,UUID> owners=new HashMap<>();
    private static final Map<UUID,Map<String,Long>> cooldowns=new HashMap<>();
    private static final Map<UUID,Long> nextAction=new HashMap<>();
    private static final Map<UUID,Long> nextMove=new HashMap<>();
    private static final Map<UUID,LivingEntity> combatTarget=new HashMap<>();
    private static final Map<UUID,Location> destinations=new HashMap<>();
    private static final Map<UUID,Long> nextBasic=new HashMap<>();
    private static final Map<String,List<String>> OFFENSE=Map.of(
        "KISI",List.of("Lạc Phượng Kích","Thuẫn Kích","Anh Dũng Bật Nhảy"),
        "KIEMKHACH",List.of("Xiên Liên","Đâm Liên Chớp","Hồi Phong Thức","Ngân Quang Lạc Nhẫn","Rút Đao Trảm","Tam Đoạn Trảm","Lưỡi Kiếm Bão Táp"),
        "XATHU",List.of("Phẫn Hoả Tiễn","Loạn Kích Tiễn","Liên Hoàn Tiễn","Bộc Phá","Xuyên Vân Tiễn","Viêm Tiễn Truy Tung","Thiên Hoả Loạn Tiễn"),
        "MUCSU",List.of("Sóng Ánh Sáng","Thiên Phạt"),
        "PHAPSUNGUYENTO",List.of("Hoả Diễm Bạo Đạn","Vòng Quang Điện","Ám Dạ Phi Ảnh","Mưa Sao Băng","Địa Ngục Sấm Sét","Không Độ Tuyệt Đối","Liệt Diễm Xung Kích"),
        "THUATSI",List.of("Bạo Liệt Hoả","Bóng Lửa","Tứ Tinh Quang Lao","Mũi Tên Nguyền Rủa","Huyết Linh Thuật","Quỷ Ám","U Hồn Đeo Bám","Cánh Cửa Tử Vong"),
        "TRIEUHOISU",List.of("Triệu Hồi Sói","Triệu Hồi Griffin"),
        "NHACCONG",List.of("Sóng Xung Kích","Giai Điệu Tử Thần"));
    private static final Set<String> CLOSE=Set.of("Vòng Quang Điện","Địa Ngục Sấm Sét","Không Độ Tuyệt Đối","Thiên Phạt","Sóng Ánh Sáng","Giai Điệu Tử Thần","Sóng Xung Kích");
    private static void walk(Player bot,Location at){
        var npc=CitizensAPI.getNPCRegistry().getNPC(bot);if(npc==null)return;
        Location old=destinations.get(bot.getUniqueId());
        if(old!=null&&old.getWorld().equals(at.getWorld())&&old.distanceSquared(at)<1&&npc.getNavigator().isNavigating())return;
        destinations.put(bot.getUniqueId(),at.clone());npc.getNavigator().setTarget(at);
        npc.getNavigator().getLocalParameters().speedModifier(1.12f);
    }
    private static boolean reposition(Player bot,LivingEntity mob,double desired){
        long now=System.currentTimeMillis();UUID id=bot.getUniqueId();
        if(now<nextMove.getOrDefault(id,0L))return false;
        var offset=bot.getLocation().toVector().subtract(mob.getLocation().toVector()).setY(0);
        if(offset.lengthSquared()<.01)offset=new org.bukkit.util.Vector(1,0,0);
        offset.normalize();
        double angle=(java.util.concurrent.ThreadLocalRandom.current().nextBoolean()?1:-1)*.65;
        double x=offset.getX()*Math.cos(angle)-offset.getZ()*Math.sin(angle);
        double z=offset.getX()*Math.sin(angle)+offset.getZ()*Math.cos(angle);
        Location at=mob.getLocation().clone().add(x*desired,0,z*desired);
        for(int dy:new int[]{0,1,-1}){
            Location candidate=at.clone().add(0,dy,0);
            if(candidate.getBlock().isPassable()&&candidate.clone().add(0,1,0).getBlock().isPassable()&&candidate.clone().subtract(0,1,0).getBlock().getType().isSolid()){
                walk(bot,candidate);nextMove.put(id,now+1400);status.put(id,"REPOSITION");return true;
            }
        }
        nextMove.put(id,now+1000);return false;
    }
    public static void aimCast(Player bot){
        LivingEntity target=combatTarget.get(bot.getUniqueId());
        if(target!=null&&target.isValid()&&!target.isDead()&&bot.getWorld().equals(target.getWorld())){
            var npc=CitizensAPI.getNPCRegistry().getNPC(bot);if(npc!=null)npc.faceLocation(target.getEyeLocation());
        }
    }
    private static final Map<UUID,String> status=new HashMap<>();
    private static YamlConfiguration config;
    public static void start(){
        File f=new File(Main.getPlugin().getDataFolder(),"bots/companion.yml");
        if(!f.exists())Main.getPlugin().saveResource("bots/companion.yml",false);
        config=YamlConfiguration.loadConfiguration(f);
        for(World w:Bukkit.getWorlds())for(TextDisplay d:w.getEntitiesByClass(TextDisplay.class))if(d.getScoreboardTags().contains(LABEL_TAG))d.remove();
        Bukkit.getPluginManager().registerEvents(new CompanionAI(),Main.getPlugin());
        Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),()->{
            for(NPCSkillUser u:NPCManager.getInstance().getAllNPCs()){
                if(u.getEntity() instanceof Player bot&&isBot(bot)&&bot.isValid()&&!bot.isDead())label(bot,u);
            }
        },2L,2L);
    }
    public static void equip(Player p,NPCSkillUser u){
        String cls=u.getClassName().toLowerCase(Locale.ROOT);
        String prefix=cls.equals("phapsunguyento")?"phapsu":cls;
        var manager=new king.rpgtest.ItemSystem.ItemManager(Main.getPlugin());
        for(int level:new int[]{50,30,15,1}){
            if(level>u.getLevel())continue;
            String id="gl_"+prefix+"_weapon_"+level;
            var item=manager.loadItemFromFileWithName(id);
            if(item==null||item.getType().isAir())continue;
            if(king.rpgtest.ItemSystem.ItemManager.isItemUnidentified(item))item=manager.loadItemFromFileWithNameForGiamDinh(id);
            if(item==null||item.getType().isAir()||king.rpgtest.ItemSystem.ItemManager.isItemUnidentified(item))continue;
            p.getInventory().setHeldItemSlot(0);p.getInventory().setItemInMainHand(item);
            var npc=CitizensAPI.getNPCRegistry().getNPC(p);
            if(npc!=null)npc.getOrAddTrait(net.citizensnpcs.api.trait.trait.Equipment.class).set(net.citizensnpcs.api.trait.trait.Equipment.EquipmentSlot.HAND,item);
            if(king.rpgtest.ItemSystem.ItemManager.checkAndWarn(p,item))return;
        }
        p.getInventory().setItemInMainHand(new org.bukkit.inventory.ItemStack(Material.AIR));
        status.put(p.getUniqueId(),"NO VALID CLASS WEAPON");
        Main.getPlugin().getLogger().warning("No valid RPG weapon for bot "+u.getName()+" class "+cls);
    }
    public static void own(NPCSkillUser bot,Player p){owners.put(bot.getEntity().getUniqueId(),p.getUniqueId());}
    public static boolean isBot(Entity e){return e!=null&&owners.containsKey(e.getUniqueId());}
    public static boolean mayInvite(Player p,Player bot){return isBot(bot)&&p.getUniqueId().equals(owners.get(bot.getUniqueId()));}
    public static Player lookup(String name){for(NPCSkillUser u:NPCManager.getInstance().getAllNPCs())if(u.getEntity() instanceof Player p&&p.isValid()&&u.getName().equalsIgnoreCase(name))return p;return null;}
    public static String status(Player p){return status.getOrDefault(p.getUniqueId(),"IDLE");}
    public static void clear(Player p){UUID id=p.getUniqueId();owners.remove(id);focus.remove(id);attackers.remove(id);casting.remove(id);castUntil.remove(id);labelText.remove(id);TextDisplay plate=labels.remove(id);if(plate!=null)plate.remove();cooldowns.remove(id);nextAction.remove(id);nextMove.remove(id);nextBasic.remove(id);combatTarget.remove(id);destinations.remove(id);status.remove(id);SkillManager.clearExecution(p);ExecutionSession.invalidate(p);king.rpgtest.SkillSystem.Buff.Buff.removeAllBuffs(p);king.rpgtest.SkillSystem.Buff.StatusEffect.clear(p);king.rpgtest.Class.TrieuHoiSu.PetManager.removeAllPets(p);if(PartyManager.parties!=null)for(List<Player> list:PartyManager.parties.values())list.remove(p);}
    private static boolean real(Player p){return p!=null&&p.isOnline()&&!p.isDead()&&!p.hasMetadata("NPC");}
    private static boolean target(LivingEntity e){return e!=null&&e.isValid()&&!e.isDead()&&!(e instanceof Player)&&!(e instanceof ArmorStand)&&!e.hasMetadata("NPC")&&king.rpgtest.Class.TrieuHoiSu.PetManager.ownerOf(e)==null;}
    private static void mark(Player p,LivingEntity mob){if(real(p)&&target(mob))focus.put(p.getUniqueId(),new Focus(mob,System.currentTimeMillis()+10000));}
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=false)
    public void hit(EntityDamageByEntityEvent e){
        Entity source=e.getDamager();if(source instanceof Projectile projectile&&projectile.getShooter() instanceof Entity shooter)source=shooter;
        if(e.getEntity() instanceof Player p&&source instanceof LivingEntity l&&target(l)){
            // A mob attempting to strike a companion is a threat even if another listener cancels the hit.
            if(isBot(p)){attackers.put(p.getUniqueId(),new Focus(l,System.currentTimeMillis()+12000));NPCSkillUser u=NPCManager.getInstance().getNPC(p);if(u!=null)u.setInCombat();}
            else if(real(p))mark(p,l);
        }
        if(!e.isCancelled()&&e.getFinalDamage()>0&&source instanceof Player p&&e.getEntity() instanceof LivingEntity l)mark(p,l);
    }
    @EventHandler public void quit(PlayerQuitEvent e){focus.remove(e.getPlayer().getUniqueId());for(NPCSkillUser u:new ArrayList<>(NPCManager.getInstance().getAllNPCs()))if(e.getPlayer().getUniqueId().equals(owners.get(u.getEntity().getUniqueId())))NPCManager.getInstance().removeNPC(u.getEntity());}
    @EventHandler(priority=EventPriority.HIGHEST) public void pickup(EntityPickupItemEvent e){if(isBot(e.getEntity()))e.setCancelled(true);}
    private static double n(String k,double d,double min,double max){double v=config==null?d:config.getDouble(k,d);return Double.isFinite(v)?Math.max(min,Math.min(max,v)):d;}
    private static boolean near(Player p,LivingEntity e,double range){return p.getWorld().equals(e.getWorld())&&p.getLocation().distanceSquared(e.getLocation())<=range*range;}
    private static void navigate(Player bot,LivingEntity to,double range){
        var npc=CitizensAPI.getNPCRegistry().getNPC(bot);if(npc==null)return;
        if(!bot.getWorld().equals(to.getWorld())){npc.getNavigator().cancelNavigation();return;}
        if(near(bot,to,range)){npc.getNavigator().cancelNavigation();npc.faceLocation(to.getEyeLocation());}
        else walk(bot,to.getLocation());
    }
    private static void stop(Player p){destinations.remove(p.getUniqueId());var npc=CitizensAPI.getNPCRegistry().getNPC(p);if(npc!=null)npc.getNavigator().cancelNavigation();}
    private static double hp(Player p){return p.getHealth()/Math.max(1,p.getMaxHealth());}
    private static double mp(Player p){CharacterData d=PlayerDataManager.getCharacterData(p);return d==null?1:(double)d.getCURRENTMP()/Math.max(1,d.getMAXMP());}
    private static boolean cast(Player bot,NPCSkillUser u,Skill s){
        if(s==null||((s.getCast()==null||s.getCast().isBlank())&&!normalized(s.getName()).equals("Hào Quang Hộ Mệnh"))||u.getSkillLevel(SkillManager.extractName(s.getName()))<=0||SkillManager.hasActiveSkill(bot)||SkillManager.isSkillLocked(bot))return false;
        if(!king.rpgtest.Hook.WorldGuardHook.isPvPEnabled(bot.getLocation())){status.put(bot.getUniqueId(),"BLOCKED: WorldGuard PVP flag");return false;}
        if(!king.rpgtest.ItemSystem.ItemManager.checkAndWarn(bot,bot.getInventory().getItemInMainHand())){status.put(bot.getUniqueId(),"INVALID WEAPON");return false;}
        CharacterData d=u.getCharacterData();int cost=Math.max(0,s.getMana());if(d.getCURRENTMP()<cost)return false;
        Map<String,Long> cd=cooldowns.computeIfAbsent(bot.getUniqueId(),x->new HashMap<>());long now=System.currentTimeMillis();if(cd.getOrDefault(s.getName(),0L)>now)return false;
        d.setCURRENTMP(d.getCURRENTMP()-cost);
        if(cost>0)king.rpgtest.effect.CombatHolograms.show(bot,bot,"mana-loss",cost,null);
        cd.put(s.getName(),now+1000L*Math.max(1,SkillManager.getCooldownByLevel(bot,s)));
        try{s.use(bot);status.put(bot.getUniqueId(),"CAST "+s.getName());return true;}catch(RuntimeException ex){SkillManager.clearExecution(bot);Main.getPlugin().getLogger().warning("Companion skill "+s.getName()+": "+ex.getMessage());return false;}
    }
    private static final Map<String,String> SKILL_NAMES=Map.ofEntries(
        Map.entry("ThanhQuangTriLieu","Thánh Quang Trị Liệu"),
        Map.entry("AnhSangPhuocLanh","Ánh Sáng Phước Lành"),
        Map.entry("LoiChucPhucCuaThan","Lời Chúc Phúc Của Thần"),
        Map.entry("SongAnhSang","Sóng Ánh Sáng"),
        Map.entry("ThienPhat","Thiên Phạt"),
        Map.entry("KhieuKhich","Khiêu Khích"),
        Map.entry("GamRu","Gầm Rú"),
        Map.entry("TrieuHoiSoi","Triệu Hồi Sói"),
        Map.entry("TrieuHoiGriffin","Triệu Hồi Griffin"));
    private static String normalized(String s){return java.text.Normalizer.normalize(ChatColor.stripColor(SkillManager.extractName(s)),java.text.Normalizer.Form.NFC).trim();}
    private static boolean named(Player bot,NPCSkillUser u,String... names){
        for(String name:names)for(Skill s:NPCClassSkills.getSkillsForClass(u.getClassName()))
            if(normalized(s.getName()).equalsIgnoreCase(SKILL_NAMES.getOrDefault(name,name))&&cast(bot,u,s))return true;
        return false;
    }
    public static void castResult(Player p,String result){if(isBot(p))status.put(p.getUniqueId(),result);}
    public static boolean mayFinishCast(Player p){UUID owner=owners.get(p.getUniqueId());return owner!=null&&owner.equals(PartyManager.getLeaderUUIDByPlayer(p))&&real(Bukkit.getPlayer(owner));}

    public static void tick(NPCSkillUser u){
        if(!(u.getEntity() instanceof Player bot))return;
        UUID id=bot.getUniqueId();UUID owner=owners.get(id);UUID leaderId=PartyManager.getLeaderUUIDByPlayer(bot);Player leader=leaderId==null?null:Bukkit.getPlayer(leaderId);
        if(owner==null||!owner.equals(leaderId)||!real(leader)||!bot.getWorld().equals(leader.getWorld())){stop(bot);status.put(id,"IDLE");return;}
        if(SkillManager.hasActiveSkill(bot)){aimCast(bot);return;}
        if(SkillManager.isSkillLocked(bot)){stop(bot);status.put(id,"CONTROLLED");return;}
        long now=System.currentTimeMillis();Focus f=focus.get(leaderId);LivingEntity mob=f!=null&&f.expires>now&&target(f.target)&&near(leader,f.target,24)?f.target:null;
        LivingEntity threat=threat(bot,leader);if(threat!=null){mob=threat;u.setInCombat();}
        if(mob==null){LivingEntity previous=combatTarget.get(id);if(target(previous)&&near(leader,previous,20)&&near(bot,previous,16)&&u.isInCombat())mob=previous;}
        if(mob==null){focus.remove(leaderId);combatTarget.remove(id);}else combatTarget.put(id,mob);
        if(threat==null&&!near(bot,leader,n("follow.max-distance",20,6,48))){navigate(bot,leader,3);status.put(id,"FOLLOW");return;}
        List<Player> members=PartyManager.getPartyMembers(bot).stream().filter(p->p!=bot&&!p.isDead()&&near(bot,p,18)&&(real(p)||isBot(p))).toList();
        String cls=u.getClassName().toUpperCase(Locale.ROOT);
        if(now<nextAction.getOrDefault(id,0L))return;
        nextAction.put(id,now+750);
        if(cls.equals("MUCSU")){
            if(members.stream().anyMatch(p->hp(p)<n("healer.hp-threshold",.65,.1,.95))){
                stop(bot);if(named(bot,u,"ThanhQuangTriLieu"))return;
                Player injured=members.stream().min(Comparator.comparingDouble(CompanionAI::hp)).orElse(leader);
                boolean areaHeal=NPCClassSkills.getSkillsForClass(cls).stream().anyMatch(s->normalized(s.getName()).equals("Ánh Sáng Phước Lành")&&u.getSkillLevel(SkillManager.extractName(s.getName()))>0&&cooldowns.getOrDefault(id,Collections.emptyMap()).getOrDefault(s.getName(),0L)<=now);
                if(areaHeal&&!near(bot,injured,1.3)){navigate(bot,injured,1.3);status.put(id,"APPROACH HEAL TARGET");return;}
                if(areaHeal&&named(bot,u,"AnhSangPhuocLanh"))return;
                if(!status(bot).startsWith("BLOCKED")&&!status(bot).equals("INVALID WEAPON"))status.put(id,"HEAL WAIT: level / MP / cooldown");
            }
            if(hp(bot)<.45&&named(bot,u,"Hào Quang Hộ Mệnh"))return;
            if(members.stream().anyMatch(p->mp(p)<n("healer.mp-threshold",.4,.1,.9))){stop(bot);if(named(bot,u,"LoiChucPhucCuaThan"))return;}
        }
        if(mob==null){navigate(bot,leader,n("follow.distance",3,2,8));status.put(id,"FOLLOW");return;}
        boolean ranged=Set.of("XATHU","PHAPSUNGUYENTO","THUATSI","TRIEUHOISU").contains(cls);
        double desired=ranged?6:cls.equals("MUCSU")?3.0:2.3;
        if(!near(bot,mob,ranged?8:3.5)||!bot.hasLineOfSight(mob)){
            walk(bot,mob.getLocation());status.put(id,"CHASE");return;
        }
        aimCast(bot);
        if(cls.equals("KISI")&&named(bot,u,"KhieuKhich","GamRu")){u.setInCombat();return;}
        List<Skill> ready=new ArrayList<>();
        for(Skill skill:NPCClassSkills.getSkillsForClass(cls)){
            String name=normalized(skill.getName());
            if(!OFFENSE.getOrDefault(cls,List.of()).contains(name)||u.getSkillLevel(SkillManager.extractName(skill.getName()))<=0||skill.getMana()>u.getMana())continue;
            if(cooldowns.getOrDefault(id,Collections.emptyMap()).getOrDefault(skill.getName(),0L)>now)continue;
            if(cls.equals("TRIEUHOISU")&&!king.rpgtest.Class.TrieuHoiSu.PetManager.getPets(bot).isEmpty())continue;
            ready.add(skill);
        }
        Collections.shuffle(ready);
        for(Skill skill:ready){
            double reach=CLOSE.contains(normalized(skill.getName()))?3:ranged?8:3.5;
            if(!near(bot,mob,reach))continue;
            aimCast(bot);
            if(cast(bot,u,skill)){u.setInCombat();return;}
        }
        if(near(bot,mob,ranged?7:3)&&bot.hasLineOfSight(mob)&&now>=nextBasic.getOrDefault(id,0L)&&king.rpgtest.ItemSystem.ItemManager.checkAndWarn(bot,bot.getInventory().getItemInMainHand())){
            aimCast(bot);bot.swingMainHand();DamageSystem.dealDamage(bot,mob,0,false,false,1);
            nextBasic.put(id,now+1000);u.setInCombat();status.put(id,"ATTACK");
        }
        if(ranged&&near(bot,mob,3.5)){reposition(bot,mob,desired);return;}
        if(!ranged&&!near(bot,mob,3)){walk(bot,mob.getLocation());return;}
        if(ranged&&!ready.isEmpty()&&ready.stream().allMatch(s->CLOSE.contains(normalized(s.getName())))){walk(bot,mob.getLocation());return;}
        reposition(bot,mob,desired);
    }
}
