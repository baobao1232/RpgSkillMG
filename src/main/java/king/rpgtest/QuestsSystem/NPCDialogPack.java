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
                    for(int i=0;i<12;i++){
                        String name="row_"+i+".png";entry(zip,"assets/rpgquest/textures/font/"+name,png(image.getSubimage(0,i*9,320,9)));
                        if(i>0)json.append(',');json.append("{\"type\":\"bitmap\",\"file\":\"rpgquest:font/").append(name).append("\",\"height\":9,\"ascent\":7,\"chars\":[\"").append((char)(0xE000+i)).append("\"]}");
                    }
                    entry(zip,"assets/rpgquest/textures/font/pixel.png",png(pixel));
                    json.append(",{\"type\":\"bitmap\",\"file\":\"rpgquest:font/pixel.png\",\"height\":9,\"ascent\":7,\"chars\":[\"").append((char)0xE020).append("\"]}");
                    json.append(",{\"type\":\"space\",\"advances\":{");
                    for(int i=-512;i<=512;i++){if(i>-512)json.append(',');json.append('"').append((char)(0xE400+i+512)).append("\":").append(i);}
                    json.append("}}]}");entry(zip,"assets/rpgquest/font/panel.json",json.toString().getBytes(StandardCharsets.UTF_8));
                }
                Files.move(tmp,dir.resolve("quest-dialog-pack.zip"),StandardCopyOption.REPLACE_EXISTING);
            }finally{Files.deleteIfExists(tmp);}
        }catch(IOException|RuntimeException ex){Main.getPlugin().getLogger().warning("Quest dialog resource pack: "+ex.getMessage());}
    }
}
