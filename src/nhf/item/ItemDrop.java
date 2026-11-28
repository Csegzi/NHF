package nhf.item;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Entity;

public class ItemDrop extends Entity {
    public static final double ITEM_WIDTH = 20;
    public static final double ITEM_HEIGHT = 20;

    public static final Color RAW_MEAT_COLOR = new Color(255,111,111);
    public static final Color GROUND_MEAT_COLOR = new Color(255,1,90);
    public static final Color COOKED_MEAT_COLOR = new Color(151,93,93);
    public static final Color WOOD_COLOR = new Color(96,59,42);
    public static final Color PLANK_COLOR = new Color(186,140,99);

    private ItemType type;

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

    public void setType(ItemType i){
        type = i;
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
 
    public void render(Graphics2D g){
        switch(type){
            case RAW_MEAT:{
                g.setColor(RAW_MEAT_COLOR);
                break;
            }
            case WOOD:{
                g.setColor(WOOD_COLOR);
                break;
            }
            case GROUND_MEAT:{
                g.setColor(GROUND_MEAT_COLOR);
                break;
            }
            case COOKED_MEAT:{
                g.setColor(COOKED_MEAT_COLOR);
                break;
            }
            case PLANK:{
                g.setColor(PLANK_COLOR);
            }
        }
        draw(g, x, y);
    } 
}
