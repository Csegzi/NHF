package nhf.world;

import nhf.entity.Entity;
import nhf.ui.Assets;

import java.awt.Color;
import java.awt.Graphics2D;

public class Wall extends Entity {
    public Wall(double x, double y, double w, double h){
        super(x,y,w,h);
    }

    @Override 
    public boolean isSolid(){
        return true;
    }

    @Override
    public void update(double dt){}
    
    @Override
    public void render(Graphics2D g){
        if(Assets.WALL == null){
            g.setColor(Color.DARK_GRAY);
            g.fillRect((int)x, (int)y, (int)width, (int)height);
        }else{
            g.drawImage(Assets.WALL, (int)x, (int)y,(int)width,(int)height,null);
        }
    }
}
