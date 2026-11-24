package nhf.world;

import java.util.List;
import java.util.Random;

import nhf.entity.Entity;

import nhf.entity.Bear;

public class Placement {
    public static boolean tryPlace(List<Region> regions, Entity candidate, List<? extends Entity> obstacles, double gap, Random rnd){
        Region currentRegion = regions.get(rnd.nextInt(regions.size()));
        double x = rnd.nextDouble(currentRegion.getX(),currentRegion.getX()+currentRegion.getWidth()-candidate.getWidth());
        double y = rnd.nextDouble(currentRegion.getY(),currentRegion.getY()+currentRegion.getHeight()-candidate.getHeight());
        candidate.setX(x);
        candidate.setY(y);
        if(CollisionSystem.collides(x-gap, y-gap, candidate.getWidth()+gap, candidate.getHeight()+gap, obstacles)){
                return false;
        }
        if(Entity.isOverlappedX(candidate.getX(),candidate.getWidth(),Level.BASE_X-gap,Level.BASE_WIDTH+gap)){
            if(Entity.isOverlappedY(candidate.getY(), candidate.getHeight(), Level.BASE_Y-gap, Level.BASE_HEIGHT+gap)){
                return false;
            }
        }
        return true;
    }
}
