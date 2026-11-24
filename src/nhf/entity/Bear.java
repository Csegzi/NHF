package nhf.entity;

import static org.junit.jupiter.api.Assertions.fail;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Damageable;
import nhf.combat.Health;
import nhf.combat.Weapon;
import nhf.world.Fence;

public class Bear extends Entity implements Damageable {
    public static final double BEAR_WIDTH = 40;
    public static final double BEAR_HEIGHT = 80;

    private boolean xblock = false;
    private boolean yblock = false;
    private double v = 70;
    private Health hp;
    private double dirX;
    private double dirY;
    private Weapon claws;
    private Fence target;

    public Bear(double x, double y){
        super(x,y,BEAR_WIDTH,BEAR_HEIGHT);
        hp = new Health(50,50);
        claws = new Weapon(5, 5, 1);
    }

    public Health getHealth(){
        return hp;
    }

    public Weapon getClaws(){
        return claws;
    }

    public Fence getTarget(){
        return target;
    }

    public void setTarget(Fence f){
        target = f;
    }

    public double getDirX() {
        return dirX;
    }

    public double getDirY() {
        return dirY;
    }

    public void setBlockedX(boolean x){
        xblock = x;
    }

    public void setBlockedY(boolean y){
        yblock = y;
    }

    @Override
    public boolean isMovable(){
        return true;
    }

    @Override 
    public boolean isSolid(){
        return false;
    }

    public void setDirection(double dX, double dY) {
        double ilength = Math.sqrt(dX * dX + dY * dY);
        if (ilength != 0) {
            // normalizacio, iranyvektor hosssza 1
            dirX = dX / ilength;
            dirY = dY / ilength;
        } else {
            dirX = 0;
            dirY = 0;
        }
    }

    @Override
    public void update(double dt){
        claws.update(dt);
        if(target==null){
            dirX=0;
            dirY=0;
        }else{
            if(Entity.distanceBetween(this, target)<=claws.getRange()){
                claws.attack(target);
            }else{
                if(xblock){
                    dirY=1;
                }
                if(yblock){
                    dirX=1;
                }
                setDirection(target.getCenterX()-this.getCenterX(), target.getCenterY()-this.getCenterY());
                x=x+dirX*v*dt;
                y=y+dirY*v*dt;
            }
        }
    }
    @Override 
    public void render(Graphics2D g){
        g.setColor(Color.WHITE);
        g.fillRect((int)x, (int)y, (int)width, (int)height);
    }
}
