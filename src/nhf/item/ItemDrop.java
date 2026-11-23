package nhf.item;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Entity;

public class ItemDrop extends Entity {
    public static final double ITEM_WIDTH = 20;
    public static final double ITEM_HEIGHT = 20;

    private final ItemType type;

    public ItemDrop(double x, double y, ItemType i){
        super(x,y,ITEM_WIDTH,ITEM_HEIGHT);
        type = i;
    }

    @Override 
    public boolean isSolid(){
        return false;
    }

    @Override 
    public boolean isMovable(){
        return false;
    }

    public ItemType getType(){
        return type;
    }

    @Override 
    public void update(double dt){
        //empty
    }

    public static void draw(Graphics2D g, double x, double y){
        g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
        g.setColor(new Color(84,45,45));
        g.setStroke(new BasicStroke(2));
        g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
    }

    @Override 
    public void render(Graphics2D g){
        switch(type){
            case RAW_MEAT:{
                g.setColor(new Color(255,111,111));
                break;
            }
            case WOOD:{
                g.setColor(new Color(186,140,99));
                break;
            }
            case GROUND_MEAT:{
                g.setColor(new Color(255,90,90));
                break;
            }
            case COOKED_MEAT:{
                g.setColor(new Color(151,93,93));
                break;
            }
        }
        draw(g, x, y);
    }
}
