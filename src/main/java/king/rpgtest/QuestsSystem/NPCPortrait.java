package king.rpgtest.QuestsSystem;

import net.citizensnpcs.api.npc.NPC;
import org.bukkit.entity.Player;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/** 8x8 flat face from the live skin, including the hat layer. No player-head item. */
public final class NPCPortrait {
    private static final Map<String,int[]> CACHE=Collections.synchronizedMap(new LinkedHashMap<String,int[]>(128,.75f,true){
        protected boolean removeEldestEntry(Map.Entry<String,int[]> e){return size()>256;}
    });
    private static final Map<String,CompletableFuture<int[]>> INFLIGHT=new ConcurrentHashMap<>();
    private static final ExecutorService IO=new ThreadPoolExecutor(2,2,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(32),r->{Thread t=new Thread(r,"RPG-NPC-skin");t.setDaemon(true);return t;});
    private NPCPortrait(){}
    public static int[] fallback(){
        int[] a=new int[64];Arrays.fill(a,0xffb68a63);
        for(int y=0;y<2;y++)for(int x=0;x<8;x++)a[y*8+x]=0xff553b29;
        a[26]=a[29]=0xffeeeeee;a[27]=a[28]=0xff59432f;a[53]=a[54]=0xff86583e;return a;
    }
    public static CompletableFuture<int[]> load(NPC npc){
        if(!(npc.getEntity() instanceof Player p))return CompletableFuture.completedFuture(fallback());
        URL url;
        try{url=p.getPlayerProfile().getTextures().getSkin();}catch(RuntimeException ex){return CompletableFuture.completedFuture(fallback());}
        if(url==null||!"textures.minecraft.net".equalsIgnoreCase(url.getHost())||!url.getPath().matches("/texture/[a-fA-F0-9]{32,128}")||url.getQuery()!=null||url.getUserInfo()!=null)return CompletableFuture.completedFuture(fallback());
        String key=url.getPath();int[] cached=CACHE.get(key);if(cached!=null)return CompletableFuture.completedFuture(cached);
        try{
            return INFLIGHT.computeIfAbsent(key,k->{
                CompletableFuture<int[]> future=CompletableFuture.supplyAsync(()->download(k),IO);
                return future;
            }).whenComplete((value,error)->INFLIGHT.remove(key));
        }catch(RejectedExecutionException ex){return CompletableFuture.completedFuture(fallback());}
    }
    private static int[] download(String path){
        HttpURLConnection connection=null;
        try{
            connection=(HttpURLConnection)URI.create("https://textures.minecraft.net"+path).toURL().openConnection();
            connection.setInstanceFollowRedirects(false);connection.setConnectTimeout(2500);connection.setReadTimeout(2500);
            if(connection.getResponseCode()!=200)return fallback();
            byte[] data;try(InputStream in=connection.getInputStream()){data=in.readNBytes(262145);}
            if(data.length>262144)return fallback();
            BufferedImage skin;
            try(var in=ImageIO.createImageInputStream(new ByteArrayInputStream(data))){
                var readers=ImageIO.getImageReaders(in);if(!readers.hasNext())return fallback();var reader=readers.next();
                try{reader.setInput(in,true,true);int w=reader.getWidth(0),h=reader.getHeight(0);if(w<64||w>512||w%64!=0||(h!=w&&h!=w/2))return fallback();skin=reader.read(0);}finally{reader.dispose();}
            }
            int scale=skin.getWidth()/64;
            BufferedImage face=new BufferedImage(8,8,BufferedImage.TYPE_INT_ARGB);Graphics2D g=face.createGraphics();
            try{g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g.drawImage(skin,0,0,8,8,8*scale,8*scale,16*scale,16*scale,null);
                g.drawImage(skin,0,0,8,8,40*scale,8*scale,48*scale,16*scale,null);
            }finally{g.dispose();}
            int[] pixels=face.getRGB(0,0,8,8,null,0,8);CACHE.put(path,pixels);return pixels;
        }catch(Exception ex){return fallback();}finally{if(connection!=null)connection.disconnect();}
    }
}
