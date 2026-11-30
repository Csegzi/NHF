package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Damageable;
import nhf.combat.Health;
import nhf.combat.Weapon;
import nhf.ui.Assets;
import nhf.world.Fence;

public class Bear extends Creature implements Damageable {
    public static final double BEAR_WIDTH = 80;
    public static final double BEAR_HEIGHT = 40;
    public static final double AGRO_DISTANCE = 200;

    private Health hp;
    private Weapon claws;
    private Entity target;

    public Bear(double x, double y){
        super(x,y,BEAR_WIDTH,BEAR_HEIGHT,60);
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

    @Override 
    public boolean isSolid(){
        return false;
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
                moveTowards(dx, dy, dt);
            }
        }
    }
    @Override 
    public void render(Graphics2D g){
        if(dirX > 0){
            if(Assets.BEAR==null){
                g.setColor(Color.WHITE);
                g.fillRect((int)x, (int)y, (int)width, (int)height);
            }else{
                g.drawImage(Assets.BEAR, (int)x, (int)y,(int)width,(int)height,null);
            }
        }else{
            if(Assets.BEAR_LEFT == null){
                g.setColor(Color.WHITE);
                g.fillRect((int)x, (int)y, (int)width, (int)height);
            }else{
                g.drawImage(Assets.BEAR_LEFT, (int)x, (int)y,(int)width,(int)height,null);
            }
        }

    }
}
