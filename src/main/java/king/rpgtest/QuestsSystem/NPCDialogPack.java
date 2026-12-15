package king.rpgtest.QuestsSystem;

import king.rpgtest.Main;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.*;

/** Builds a mergeable vanilla resource pack; never pushes it over an existing server pack. */
public final class NPCDialogPack {
    private NPCDialogPack(){}
    private static void entry(ZipOutputStream zip,String path,byte[] bytes)throws IOException{zip.putNextEntry(new ZipEntry(path));zip.write(bytes);zip.closeEntry();}
    private static byte[] png(BufferedImage image)throws IOException{ByteArrayOutputStream out=new ByteArrayOutputStream();ImageIO.write(image,"png",out);return out.toByteArray();}
    public static void generate(){
        Path dir=Main.getPlugin().getDataFolder().toPath().resolve("dialog-assets");
        try{
            Files.createDirectories(dir);Path source=dir.resolve("dialog_background.png");
            if(!Files.exists(source)){
                BufferedImage image=new BufferedImage(320,108,BufferedImage.TYPE_INT_ARGB);
                Graphics2D g=image.createGraphics();try{
                    g.setColor(new Color(37,31,25));g.fillRect(0,0,320,108);
                    g.setColor(new Color(151,117,70));g.drawRect(0,0,319,107);g.drawRect(3,3,313,101);
                    g.setColor(new Color(25,23,20));g.fillRect(10,12,72,82);g.fillRect(90,12,220,82);
                    g.setColor(new Color(101,81,52));g.drawRect(10,12,72,82);g.drawRect(90,12,220,82);
                }finally{g.dispose();}ImageIO.write(image,"png",source.toFile());
            }
            BufferedImage image=ImageIO.read(source.toFile());if(image==null||image.getWidth()!=320||image.getHeight()!=108)throw new IOException("dialog_background.png must be 320x108");
            BufferedImage pixel=new BufferedImage(7,9,BufferedImage.TYPE_INT_ARGB);Graphics2D g=pixel.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,1,7,7);g.dispose();
            Path tmp=Files.createTempFile(dir,"dialog-pack",".tmp");
            try{
                try(ZipOutputStream zip=new ZipOutputStream(Files.newOutputStream(tmp))){
                    entry(zip,"pack.mcmeta","{\"pack\":{\"pack_format\":64,\"description\":\"RPG Quest Dialog V2.1\"}}".getBytes(StandardCharsets.UTF_8));
                    StringBuilder json=new StringBuilder("{\"providers\":[");
                    BufferedImage atlas=new BufferedImage(320,108,BufferedImage.TYPE_INT_ARGB);
                    Graphics2D a=atlas.createGraphics();try{a.drawImage(image,0,0,null);a.setColor(new Color(37,31,25));for(int y=0;y<108;y+=9)for(int x=0;x<320;x+=16)a.fillRect(x+15,y,1,9);}finally{a.dispose();}
                    entry(zip,"assets/rpgquest/textures/font/frame.png",png(atlas));
                    json.append("{\"type\":\"bitmap\",\"file\":\"rpgquest:font/frame.png\",\"height\":9,\"ascent\":7,\"chars\":[");
                    for(int y=0;y<12;y++){if(y>0)json.append(',');json.append('"');for(int x=0;x<20;x++)json.append((char)(0xE100+y*20+x));json.append('"');}
                    json.append("]}]}");entry(zip,"assets/rpgquest/font/frame.json",json.toString().getBytes(StandardCharsets.UTF_8));
                }
                Files.move(tmp,dir.resolve("quest-dialog-pack.zip"),StandardCopyOption.REPLACE_EXISTING);
            }finally{Files.deleteIfExists(tmp);}
        }catch(IOException|RuntimeException ex){Main.getPlugin().getLogger().warning("Quest dialog resource pack: "+ex.getMessage());}
    }
}
