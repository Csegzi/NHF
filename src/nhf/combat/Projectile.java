package nhf.combat;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Bear;
import nhf.world.Tower;
import nhf.entity.Entity;

public class Projectile extends Entity{
    public static final double PROJ_WIDTH = 8;
    public static final double PROJ_HEIGHT = 2;
    private Bear target;
    private double damage;
    private double v;

    public Projectile(double x, double y, double dmg, Bear t){
        super(x,y,PROJ_WIDTH,PROJ_HEIGHT);
        target = t;
        damage = dmg;
    }

    @Override 
    public boolean isSolid(){
        return false;
    }

    public void update(double dt){
        if(target.isRemoved() || target.getHealth().isDead()){
            this.setRemoved(true);
        }
        double distance = Entity.distanceBetween(this, target);
        if(distance<=v*dt){
            target.getHealth().damage(damage);
            this.setRemoved(true);
        }else{
            double dirX = xDistanceBetween(this, target)/distance;
            double dirY = yDistanceBetween(this, target)/distance;
            y = y+dirY*dt*v;
            x = x+dirX*dt*v;
        }
    }

    public void render(Graphics2D g){
        g.setColor(Color.BLACK);
        g.fillOval((int)x, (int)y, (int)width, (int)height);
    }

}
