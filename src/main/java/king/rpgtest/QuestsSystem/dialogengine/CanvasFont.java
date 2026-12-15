package king.rpgtest.QuestsSystem.dialogengine;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/** Font encoding shared by the compiler and the renderer. */
public final class CanvasFont {
    public static final Key KEY=Key.key("rpgdialog","canvas");
    public static final int COLS=20, ROWS=10, CELL=16;
    public static final int WIDTH=COLS*CELL, HEIGHT=ROWS*CELL;
    public static final int TILE=0xE200, BACK=0xE400, FORWARD=0xE401;
    private CanvasFont(){}
    public static Component glyph(int cp){
        return Component.text(new String(Character.toChars(cp)),NamedTextColor.WHITE).font(KEY);
    }
    /** Each row is an exact 320px logical span with explicit 1px correction. */
    public static Component row(int row){
        if(row<0||row>=ROWS)throw new IllegalArgumentException("row");
        Component c=Component.empty();
        for(int col=0;col<COLS;col++){
            c=c.append(glyph(TILE+row*COLS+col)).append(glyph(BACK));
        }
        return c;
    }
}
