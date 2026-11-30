package nhf.world;

import java.awt.Color;
import java.awt.Graphics2D;
import nhf.entity.Entity;
import nhf.ui.Assets;

public class Campfire extends Entity{
    public static final double CAMPFIRE_WIDTH = 50;
    public static final double CAMPFIRE_HEIGHT = 50;
    private boolean built;
    private HealZone healZone;

    public Campfire(double x, double y,HealZone healZone){
        super(x,y,CAMPFIRE_WIDTH,CAMPFIRE_HEIGHT);
        built = false;
        this.healZone = healZone;
    }

    @Override 
    public boolean isSolid(){
        return built;
    }

    public HealZone getHealZone(){
        return healZone;
    }

    public void setBuilt(){
        built = true;
        healZone.setActive(true);
    }

    @Override
    public void update(double dt) {
        //empty
    }

    @Override 
    public void render(Graphics2D g){
        g.setColor(Color.RED);
        if(built){
            if(Assets.CAMPFIRE == null){
                g.fillRect((int)x, (int)y, (int)width, (int)height);
            }else{
                g.drawImage(Assets.CAMPFIRE, (int)x, (int)y,(int)width,(int)height,null);
            }
        }else{
            g.drawRect((int)x, (int)y, (int)width, (int)height);
        }
    }
}
