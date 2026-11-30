package nhf.entity;

import nhf.ui.Assets;
import nhf.world.Level;

import java.awt.Color;
import java.awt.Graphics2D;

public class Vendor extends Entity {
    public Vendor(){
        super(Level.BASE_X+Level.BASE_WIDTH+70,0,25,50);
    }

    @Override 
    public boolean isSolid(){
        return false;
    }

    @Override 
    public void update(double dt){

    }

    @Override 
    public void render(Graphics2D g){
        if(Assets.VENDOR == null){
            g.setColor(Color.YELLOW);
            g.fillRect((int)x, (int)y, (int)width, (int)height);
        }else{
            g.drawImage(Assets.VENDOR, (int)x, (int)y,(int)width,(int)height,null);
        }
    }
}
