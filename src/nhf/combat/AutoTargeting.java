package nhf.combat;

import java.util.ArrayList;
import java.util.List;

import nhf.entity.Entity;

public class AutoTargeting {
    static public <T extends Entity&Damageable> T findNearest(Entity from, List<T> canditates, double range){
        if(canditates == null){
            return null;
        }
        T nearest=null;
        double nearestdistance = range;
        for(T e: canditates){
            if(!e.getHealth().isDead() && !e.isRemoved()){
                double currentdistance= Entity.distanceBetween(from, e);
                if(currentdistance<=nearestdistance){
                    nearest = e;
                    nearestdistance = currentdistance;
                }
            }
        }
        return nearest;
    }
}
