package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Health;
import nhf.combat.Weapon;
import nhf.world.Fence;

public class Bear extends Entity {
    private double v = 70;
    private Health hp;
    private double dirX;
    private double dirY;
    private Weapon claws;
    private Fence target;

    public Bear(double x, double y, double w, double h){
        super(x,y,w,h);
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
                setDirection(target.getCenterX(), target.getCenterY());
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
