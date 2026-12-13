package king.rpgtest.CombatSystem.Mobs;

import org.bukkit.configuration.file.YamlConfiguration;
import java.util.*;

public record MobStats(String id,String mythic,String name,int level,Rank rank,LootType lootType,
                       double hp,double str,double ap,double def,double dex,double eva,double spd,double atkspd,
                       Map<String,Double> resistance,boolean overrideAttack,boolean overrideRewards,
                       int exp,double moneyMin,double moneyMax,double labelHeight,boolean alwaysShow,MobBehavior.Rules behavior,WorldBossScheduler.Schedule schedule) {
    public enum LootType { NORMAL, WORLD_BOSS }
    public enum Rank {
        NORMAL("§7","NORMAL"), ELITE("§a","ELITE"), RARE("§b","RARE"),
        MINI_BOSS("§d","MINI BOSS"), BOSS("§c","BOSS");
        public final String color,label;
        Rank(String color,String label){this.color=color;this.label=label;}
    }
    private static double n(YamlConfiguration c,String k,double fallback,double min,double max){
        double v=c.getDouble(k,fallback);
        return Double.isFinite(v)?Math.max(min,Math.min(max,v)):fallback;
    }
    public static MobStats parse(String id,YamlConfiguration c){
        String mythic=c.getString("mythic-mob",id).trim();
        if(mythic.isEmpty())throw new IllegalArgumentException("Missing mythic-mob");
        Rank rank=Rank.valueOf(c.getString("rank","NORMAL").toUpperCase(Locale.ROOT).replace(' ','_').replace('-','_'));
        Map<String,Double> res=new LinkedHashMap<>();
        for(String key:List.of("FIRE","ICE","POISON","WILTED"))
            res.put(key,n(c,"resistance."+key,0,0,100));
        String money=c.getString("rewards.money","0").trim();
        String[] range=money.split("-",2);
        double low=Double.parseDouble(range[0].trim()),high=range.length==2?Double.parseDouble(range[1].trim()):low;
        if(!Double.isFinite(low)||!Double.isFinite(high)||low<0||high<low||high>1e9)throw new IllegalArgumentException("Invalid rewards.money");
        return new MobStats(id,mythic,c.getString("name",mythic),(int)n(c,"level",1,1,100000),rank,LootType.valueOf(c.getString("loot-type","NORMAL").trim().toUpperCase(Locale.ROOT)),
                n(c,"stats.HP",20,1,1024),n(c,"stats.STR",0,0,1000000),n(c,"stats.AP",0,0,1000000),
                n(c,"stats.DEF",0,0,1000000),n(c,"stats.DEX",0,0,1000000),n(c,"stats.EVA",0,0,1000000),
                n(c,"stats.SPD",100,0,1000),n(c,"stats.ATKSPD",100,1,1000),
                Map.copyOf(res),c.getBoolean("combat.override-melee",false),c.getBoolean("rewards.override",false),
                (int)n(c,"rewards.exp",0,0,1000000),low,high,n(c,"display.height",.45,0,20),c.getBoolean("display.always-show",false),MobBehavior.parse(c),WorldBossScheduler.parse(c));
    }
    public double resist(String element){return resistance.getOrDefault(element,0.0);}
    public double money(){return Math.round((moneyMin+Math.random()*(moneyMax-moneyMin))*100)/100.0;}
}
