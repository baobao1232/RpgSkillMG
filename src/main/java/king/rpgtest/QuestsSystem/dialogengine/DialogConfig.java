package king.rpgtest.QuestsSystem.dialogengine;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Level;

/** Versioned, non-destructive migration of the dialog layout configuration. */
public final class DialogConfig {
    private static final int VERSION=2;
    private static final String NAME="dialog-layout.yml";
    private DialogConfig(){}
    public static YamlConfiguration load(JavaPlugin plugin){
        YamlConfiguration defaults=new YamlConfiguration();
        try(InputStream in=plugin.getResource(NAME)){
            if(in==null)throw new IOException("Missing bundled "+NAME);
            defaults.load(new InputStreamReader(in,StandardCharsets.UTF_8));
        }catch(IOException|InvalidConfigurationException ex){
            plugin.getLogger().log(Level.SEVERE,"Cannot read bundled dialog config",ex);
        }
        normalize(defaults,new ArrayList<>());
        Path file=plugin.getDataFolder().toPath().resolve(NAME);
        YamlConfiguration config=new YamlConfiguration();
        boolean existed=Files.isRegularFile(file);
        List<String> changes=new ArrayList<>();
        if(existed){
            try{config.load(file.toFile());}
            catch(IOException|InvalidConfigurationException ex){
                plugin.getLogger().log(Level.WARNING,"Invalid dialog config; recovery requires a backup",ex);
                config=new YamlConfiguration();
                changes.add("invalid YAML");
            }
        }
        int previous=config.getInt("config-version",0);
        if(previous>VERSION){
            plugin.getLogger().warning("Dialog config is from a newer plugin version; file left unchanged.");
            return config;
        }
        for(String key:defaults.getKeys(true)){
            if(defaults.isConfigurationSection(key))continue;
            if(!config.contains(key)){
                config.set(key,defaults.get(key));
                changes.add("added "+key);
            }
        }
        normalize(config,changes);
        if(!existed||!changes.isEmpty()){
            Path tmp=null;
            try{
                Files.createDirectories(file.getParent());
                if(existed){
                    Path backup=Files.createTempFile(file.getParent(),"dialog-layout.backup-",".yml");
                    Files.copy(file,backup,StandardCopyOption.REPLACE_EXISTING);
                    plugin.getLogger().info("Dialog config backup: "+backup.getFileName());
                }
                tmp=Files.createTempFile(file.getParent(),"dialog-layout-",".tmp");
                config.options().setHeader(List.of("RPG Dialog Engine - automatically migrated; valid user settings preserved.",
                    "Experimental renderers require the generated resource pack."));
                config.save(tmp.toFile());
                try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
                catch(AtomicMoveNotSupportedException ex){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
                plugin.getLogger().info("Dialog config "+(existed?"updated":"created")+" (schema "+VERSION+"): "+String.join(", ",changes));
            }catch(IOException|RuntimeException ex){
                plugin.getLogger().log(Level.WARNING,"Could not persist dialog config; using validated settings in memory",ex);
            }finally{
                if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(IOException ignored){}
            }
        }
        return config;
    }
    private static void normalize(YamlConfiguration c,List<String> changes){
        integer(c,"text.width",300,160,360,changes);
        integer(c,"text.top-padding",0,0,4,changes);
        integer(c,"canvas.width",360,240,480,changes);
        integer(c,"canvas.top",12,0,48,changes);
        bool(c,"canvas.experimental-panel",false,changes);
        bool(c,"canvas.experimental-bitmap",false,changes);
        if(c.getBoolean("canvas.experimental-panel")&&c.getBoolean("canvas.experimental-bitmap")){
            c.set("canvas.experimental-bitmap",false);
            changes.add("disabled conflicting bitmap renderer");
        }
        if(!(c.get("config-version") instanceof Integer v)||v!=VERSION){
            c.set("config-version",VERSION);
            changes.add("schema "+VERSION);
        }
    }
    private static void integer(YamlConfiguration c,String key,int fallback,int min,int max,List<String> changes){
        Object raw=c.get(key);int value=fallback;
        if(raw instanceof Number n){
            double d=n.doubleValue();
            if(Double.isFinite(d)&&d==Math.rint(d))value=(int)Math.max(min,Math.min(max,d));
        }else if(raw instanceof String s){
            try{value=Math.max(min,Math.min(max,Integer.parseInt(s.trim())));}catch(NumberFormatException ignored){}
        }
        if(!(raw instanceof Integer i)||i!=value){c.set(key,value);changes.add("normalized "+key);}
    }
    private static void bool(YamlConfiguration c,String key,boolean fallback,List<String> changes){
        Object raw=c.get(key);if(raw instanceof Boolean)return;
        boolean value=fallback;
        if(raw instanceof String s){
            if(s.trim().equalsIgnoreCase("true"))value=true;
            else if(s.trim().equalsIgnoreCase("false"))value=false;
        }
        c.set(key,value);changes.add("normalized "+key);
    }
}
