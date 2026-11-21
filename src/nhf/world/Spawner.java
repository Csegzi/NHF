package nhf.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import nhf.entity.Bear;
import nhf.entity.Entity;
import nhf.entity.Player;

import javax.swing.Timer;

public class Spawner {
    private Level level;
    private Random random;
    private double interval;
    private double timer;
    private int maxBears;
    private double minDistance;
    private int maxTries;
    private List<Region> openregions;

    public Spawner(Level lvl, Random rand){
        level = lvl;
        random = rand;
        interval = 5;
        minDistance = 600;
        maxTries = 10;
        maxBears = 20;
        openregions = new ArrayList<>();
        for(Region region : level.getSpawRegions()){
            if(!region.isLocked()){
                openregions.add(region);
            }
        }
    }

    public Bear trySpawn(Entity e){
        if(openregions == null){
            return null;
        }
        Bear currentbear = new Bear(0,0,Bear.BEAR_WIDTH,Bear.BEAR_HEIGHT);
        for(int i = 0; i<maxTries;i++){
            Region currentRegion = openregions.get(random.nextInt(openregions.size()));
            double x = random.nextDouble(currentRegion.getX(),currentRegion.getX()+currentRegion.getWidth()-Bear.BEAR_WIDTH);
            double y = random.nextDouble(currentRegion.getY(),currentRegion.getY()+currentRegion.getHeight()-Bear.BEAR_HEIGHT);
            currentbear.setX(x);
            currentbear.setY(y);
            if(Entity.distanceBetween(e,currentbear)<minDistance){
                continue;
            }
            if(CollisionSystem.collides(x, y, currentbear.getWidth(), currentbear.getHeight(), level.getFences())){
                continue;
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

