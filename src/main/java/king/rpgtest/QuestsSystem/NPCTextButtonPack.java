package king.rpgtest.QuestsSystem;
import king.rpgtest.Main;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

/** Optional client-wide button skin for testing. Never pushed automatically. */
public final class NPCTextButtonPack {
    private NPCTextButtonPack(){}
    private static void entry(ZipOutputStream zip,String path,byte[] bytes)throws IOException{
        zip.putNextEntry(new ZipEntry(path));zip.write(bytes);zip.closeEntry();
    }
    private static byte[] png(boolean hover)throws IOException{
        BufferedImage img=new BufferedImage(200,20,BufferedImage.TYPE_INT_ARGB);
        if(hover){Graphics2D g=img.createGraphics();try{g.setColor(new Color(255,210,70,65));g.fillRect(0,0,200,20);}finally{g.dispose();}}
        ByteArrayOutputStream out=new ByteArrayOutputStream();ImageIO.write(img,"png",out);return out.toByteArray();
    }
    public static void generate(){
        Path dir=Main.getPlugin().getDataFolder().toPath().resolve("dialog-assets");
        try{
            Files.createDirectories(dir);Path tmp=Files.createTempFile(dir,"text-buttons-",".tmp");
            try{
                try(ZipOutputStream zip=new ZipOutputStream(Files.newOutputStream(tmp))){
                    entry(zip,"pack.mcmeta","{\"pack\":{\"pack_format\":64,\"description\":\"RPG Text Button Test - global widget skin\"}}".getBytes(StandardCharsets.UTF_8));
                    String base="assets/minecraft/textures/gui/sprites/widget/";
                    entry(zip,base+"button.png",png(false));
                    entry(zip,base+"button_highlighted.png",png(true));
                }
                Files.move(tmp,dir.resolve("quest-text-buttons-test.zip"),StandardCopyOption.REPLACE_EXISTING);
            }finally{Files.deleteIfExists(tmp);}
        }catch(IOException|RuntimeException ex){Main.getPlugin().getLogger().warning("Text button test pack: "+ex.getMessage());}
    }
}
