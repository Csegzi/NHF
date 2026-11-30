package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Weapon;

public class Dog extends Entity {
    public static final double DOG_WDITH = 30;
    public static final double DOG_HEIGHT = 18; 
    private Weapon bite;
    private double v;
    private Bear target;
    private double dirX;
    private double dirY;
    private boolean xblock = false;
    private boolean yblock = false;
    private double dodgeX=0;
    private double dodgeY=0;
    private Player player;

    public Dog(double x, double y,Player p){
        super(x,y,DOG_WDITH, DOG_HEIGHT);  
        bite = new Weapon(10, 20, 0.5);
        v=180;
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
    public boolean isMovable(){
        return true;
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
        x=x+v*dt*dirX;
        y=y+v*dt*dirY;
    }

    public void render(Graphics2D g){
        g.setColor(Color.PINK);
        g.fillRect((int)x, (int)y, (int)width, (int)height);
    }
}
