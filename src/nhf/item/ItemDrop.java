package nhf.item;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Entity;
import nhf.ui.Assets;

public class ItemDrop extends Entity {
    public static final double ITEM_WIDTH = 35;
    public static final double ITEM_HEIGHT = 35;

    public static final Color RAW_MEAT_COLOR = new Color(255,111,111);
    public static final Color GROUND_MEAT_COLOR = new Color(255,1,90);
    public static final Color COOKED_MEAT_COLOR = new Color(151,93,93);
    public static final Color WOOD_COLOR = new Color(96,59,42);
    public static final Color PLANK_COLOR = new Color(186,140,99);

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

    public static void draw(Graphics2D g, double x, double y, ItemType i){
        switch(i){
            case RAW_MEAT:{
                if(Assets.RAW_MEAT == null){
                    g.setColor(RAW_MEAT_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.RAW_MEAT, (int)x, (int)y,(int)ItemDrop.ITEM_WIDTH,(int)ITEM_WIDTH,null);
                }
                break;
            }
            case WOOD:{
                if(Assets.WOOD == null){
                    g.setColor(WOOD_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.WOOD, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
            case GROUND_MEAT:{
                if(Assets.GROUND_MEAT == null){
                    g.setColor(GROUND_MEAT_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.GROUND_MEAT, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
            case COOKED_MEAT:{
                if(Assets.COOKED_MEAT == null){
                    g.setColor(COOKED_MEAT_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.COOKED_MEAT, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
            case PLANK:{
                if(Assets.PLANK == null){
                    g.setColor(PLANK_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.PLANK, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
            case MONEY:{
                if(Assets.PLANK == null){
                    g.setColor(Color.GREEN);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.MONEY, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
        }
    }
 
    public void render(Graphics2D g){
        draw(g,x,y,type);
    } 
}
