package nhf.combat;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Bear;
import nhf.entity.Entity;

public class Projectile extends Entity{
    public static final double PROJ_WIDTH = 8;
    public static final double PROJ_HEIGHT = 8;
    private Bear target;
    private double damage;
    private double v = 400;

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
            return;
        }
        double distance = Math.sqrt(Math.pow(target.getCenterX()-this.getCenterX(),2)+Math.pow(target.getCenterY()-this.getCenterY(), 2));
        if(distance<=v*dt){
            target.getHealth().damage(damage);
            this.setRemoved(true);
        }else{
            double dirX = (target.getCenterX()-this.getCenterX())/distance;
            double dirY = (target.getCenterY()-this.getCenterY())/distance;
            y = y+dirY*dt*v;
            x = x+dirX*dt*v;
        }
    }

    public void render(Graphics2D g){
        g.setColor(Color.BLACK);
        g.fillOval((int)x, (int)y, (int)width, (int)height);
    }

}
