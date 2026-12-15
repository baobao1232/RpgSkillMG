package king.rpgtest.QuestsSystem.dialogengine;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.*;
import javax.imageio.ImageIO;

/** Original resource-pack compiler. All font providers are namespaced. */
public final class CanvasAssetCompiler {
    private CanvasAssetCompiler(){}
    private static void entry(ZipOutputStream z,String name,byte[] data)throws IOException{
        z.putNextEntry(new ZipEntry(name));z.write(data);z.closeEntry();
    }
    public static void write(ZipOutputStream zip,Path background,Path portrait)throws IOException{
        BufferedImage canvas=new BufferedImage(CanvasFont.WIDTH,CanvasFont.HEIGHT,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=canvas.createGraphics();
        try{
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(ImageIO.read(background.toFile()),0,0,canvas.getWidth(),canvas.getHeight(),null);
            g.drawImage(ImageIO.read(portrait.toFile()),8,8,64,64,null);
            // Bitmap provider measures the rightmost non-transparent pixel in each cell.
            // Only the last pixel is forced opaque, preserving the rest of the original art.
            for(int row=0;row<CanvasFont.ROWS;row++)for(int col=0;col<CanvasFont.COLS;col++){
                int x=(col+1)*CanvasFont.CELL-1,y=(row+1)*CanvasFont.CELL-1;
                canvas.setRGB(x,y,canvas.getRGB(x,y)|0xFF000000);
            }
        }finally{g.dispose();}
        ByteArrayOutputStream png=new ByteArrayOutputStream();
        ImageIO.write(canvas,"png",png);
        entry(zip,"assets/rpgdialog/textures/font/canvas.png",png.toByteArray());
        StringBuilder json=new StringBuilder("{\"providers\":[{\"type\":\"bitmap\",\"file\":\"rpgdialog:font/canvas.png\",\"height\":16,\"ascent\":12,\"chars\":[");
        for(int row=0;row<CanvasFont.ROWS;row++){
            if(row>0)json.append(',');
            json.append('"');
            for(int col=0;col<CanvasFont.COLS;col++)json.append((char)(CanvasFont.TILE+row*CanvasFont.COLS+col));
            json.append('"');
        }
        json.append("]},{\"type\":\"space\",\"advances\":{\"").append((char)CanvasFont.BACK).append("\":-1,\"").append((char)CanvasFont.FORWARD).append("\":1}}]}");
        entry(zip,"assets/rpgdialog/font/canvas.json",json.toString().getBytes(StandardCharsets.UTF_8));
    }
}
