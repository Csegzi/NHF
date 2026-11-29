package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Damageable;
import nhf.combat.Health;
import nhf.combat.Weapon;
import nhf.world.Fence;

public class Bear extends Entity implements Damageable {
    public static final double BEAR_WIDTH = 40;
    public static final double BEAR_HEIGHT = 80;
    public static final double AGRO_DISTANCE = 200;

    private boolean xblock = false;
    private boolean yblock = false;
    private double dodgeX=0;
    private double dodgeY=0;
    private double v = 70;
    private Health hp;
    private double dirX;
    private double dirY;
    private Weapon claws;
    private Entity target;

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

    public Entity getTarget(){
        return target;
    }

    public <T extends Entity&Damageable> void setTarget(T f){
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
            double dx= target.getCenterX()-this.getCenterX();
            double dy= target.getCenterY()-this.getCenterY();
            if(Entity.distanceBetween(this, target)<=claws.getRange()){
                claws.attack((Damageable)target);
            }else{
                setDirection(dx, dy);
                if(xblock){
                    if(dodgeY==0){
                        if(dy>=0){
                            dodgeY=1;
                        }else{
                            dodgeY=-1;
                        }
                    }
                    setDirection(Math.signum(dx), dodgeY);
                }else{
                    dodgeY=0;
                }
                if(yblock){
                    if(dodgeX==0){
                        if(dx>=0){
                            dodgeX=1;
                        }else{
                            dodgeX=-1;
                        }
                    }
                    setDirection(dodgeX,Math.signum(dy));
                }else{
                    dodgeX=0;
                }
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
