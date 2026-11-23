package nhf.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import nhf.entity.Bear;
import nhf.entity.Entity;

public class Spawner {
    private Level level;
    private Random random;
    private double interval;
    private double timer;
    private int maxBears;
    private double minDistance;
    private int maxTries;

    public Spawner(Level lvl, Random rand){
        level = lvl;
        random = rand;
        interval = 5;
        minDistance = 200;
        maxTries = 10;
        maxBears = 20;
    }

    public Bear trySpawn(Entity e){
        List<Region> openregions = new ArrayList<>();
        for(Region region : level.getSpawnRegions()){
            if(!region.isLocked()){
                openregions.add(region);
            }
        }
        if(openregions.isEmpty()){
            return null;
        }
        Bear currentbear = new Bear(0,0);
        for(int i = 0; i<maxTries;i++){
            Region currentRegion = openregions.get(random.nextInt(openregions.size()));
            double x = random.nextDouble(currentRegion.getX(),currentRegion.getX()+currentRegion.getWidth()-Bear.BEAR_WIDTH);
            double y = random.nextDouble(currentRegion.getY(),currentRegion.getY()+currentRegion.getHeight()-Bear.BEAR_HEIGHT);
            currentbear.setX(x);
            currentbear.setY(y);
            if(Entity.distanceBetween(e,currentbear)<minDistance){
                continue;
            }
            if(CollisionSystem.collides(x, y, currentbear.getWidth(), currentbear.getHeight(), level.getObstacles())){
                continue;
            }
            if(Entity.isOverlappedX(currentbear.getX(),currentbear.getWidth(),Level.BASE_X,Level.BASE_WIDTH)){
                if(Entity.isOverlappedY(currentbear.getY(), currentbear.getHeight(), Level.BASE_Y, Level.BASE_HEIGHT)){
                    continue;
                }
            }
            return currentbear;
        }
        return null;
    }
    public Bear update(double dt, int currentBearCount, Entity e){
        timer += dt;
        if(timer<interval){
            return null;
        }
        if(currentBearCount>=maxBears){
            return null;
        }
        Bear b = trySpawn(e);
        if(b != null){
            timer -= interval;
            return b;
        }
        return null;
    }
}

