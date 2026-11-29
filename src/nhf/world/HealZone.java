package nhf.world;

import nhf.combat.Damageable;
import nhf.entity.Player;

public class HealZone extends Zone {
    private double heal;
    private boolean active;

    public HealZone(double x, double y,double w,double h, double heal){
        super(x,y,w,h);
        this.heal = heal;
        active = false;
    }

    public double getHeal(){
        return heal;
    }

    public boolean isActive(){
        return active;
    }

    public void setActive(boolean a){
        active=a;
    }

    public void heal(double dt, Player p){
        if(this.Overlaps(p) && isActive()){
            p.getHealth().heal(heal*dt);
        }
    }
}
