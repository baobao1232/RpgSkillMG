package king.rpgtest.QuestsSystem.dialogengine;

import java.util.*;

/** Renderer-independent logical coordinates, in GUI pixels. */
public record DialogLayout(int width,int height,List<Element> elements) {
    public enum Kind { BACKGROUND, PORTRAIT, TEXT, CHOICE }
    public record Element(String id,Kind kind,int x,int y,int width,int height,int layer,String value,String action) {
        public Element {
            Objects.requireNonNull(id);Objects.requireNonNull(kind);Objects.requireNonNull(value);
            if(x<0||y<0||width<1||height<1)throw new IllegalArgumentException("Invalid bounds "+id);
            if(kind==Kind.CHOICE&&(action==null||action.isBlank()))throw new IllegalArgumentException("Missing action "+id);
        }
    }
    public DialogLayout {
        if(width<1||height<1)throw new IllegalArgumentException("Invalid canvas");
        elements=List.copyOf(elements);
        Set<String> ids=new HashSet<>();
        for(Element e:elements){
            if(!ids.add(e.id())||e.x()+e.width()>width||e.y()+e.height()>height)throw new IllegalArgumentException("Invalid element "+e.id());
        }
        elements=elements.stream().sorted(Comparator.comparingInt(Element::layer)).toList();
    }
    public List<Element> choices(){return elements.stream().filter(e->e.kind()==Kind.CHOICE).toList();}
    public Optional<Element> hit(int x,int y){
        for(int i=elements.size()-1;i>=0;i--){
            Element e=elements.get(i);
            if(e.kind()==Kind.CHOICE&&x>=e.x()&&x<e.x()+e.width()&&y>=e.y()&&y<e.y()+e.height())return Optional.of(e);
        }
        return Optional.empty();
    }
}
