package nhf.world;

import java.util.List;
import java.util.Random;

import nhf.entity.Entity;

public class Placement {
    public static boolean tryPlace(List<Region> regions, Entity candidate, List<? extends Entity> obstacles, double gap, Random rnd,  List<Zone> banned){
        Region currentRegion = regions.get(rnd.nextInt(regions.size()));
        double x = rnd.nextDouble(currentRegion.getX(),currentRegion.getX()+currentRegion.getWidth()-candidate.getWidth());
        double y = rnd.nextDouble(currentRegion.getY(),currentRegion.getY()+currentRegion.getHeight()-candidate.getHeight());
        candidate.setX(x);
        candidate.setY(y);
        if(CollisionSystem.collides(x-gap, y-gap, candidate.getWidth()+2*gap, candidate.getHeight()+2*gap, obstacles)){
                return false;
        }
        for(Zone i : banned){
            if(Entity.isOverlappedX(candidate.getX(),candidate.getWidth(),i.getX()-gap,i.getWidth()+2*gap)){
                if(Entity.isOverlappedY(candidate.getY(), candidate.getHeight(), i.getY()-gap, i.getHeight()+2*gap)){
                    return false;
                }
            }
        }
        return true;
    }
}
