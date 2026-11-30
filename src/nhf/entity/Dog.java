package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Weapon;
import nhf.ui.Assets;

public class Dog extends Creature {
    public static final double DOG_WDITH = 38;
    public static final double DOG_HEIGHT = 24; 
    private Weapon bite;
    private Bear target;
    private Player player;

    public Dog(double x, double y,Player p){
        super(x,y,DOG_WDITH, DOG_HEIGHT,150);  
        bite = new Weapon(5, 20, 0.65);
        target = null;
        player = p;
    }

    public Bear getTarget(){
        return target;
    }

    public void setTarget(Bear t){
        target = t;
    }

    public Player getPlayer(){
        return player;
    }

    @Override 
    public boolean isSolid(){
        return false;
    }

    @Override
    public void update(double dt){
        double dx=0;
        double dy=0;
        bite.update(dt);
        if(target!=null){
            if(Entity.distanceBetween(this, target)<=bite.getRange()){
                bite.attack(target);
                return;
            }else{
                dx= target.getCenterX()-this.getCenterX();
                dy= target.getCenterY()-this.getCenterY();
            }
        }else{
            if(Entity.distanceBetween(this, player)>=40){
                dx= player.getCenterX()-this.getCenterX();
                dy= player.getCenterY()-this.getCenterY();
            }
        }
        moveTowards(dx, dy, dt);
    }

    public void render(Graphics2D g){
        if(Assets.DOG == null){
            g.setColor(Color.PINK);
            g.fillRect((int)x, (int)y, (int)width, (int)height);
        }else{
            g.drawImage(Assets.DOG, (int)x, (int)y,(int)width,(int)height,null);
        }
    }
}
