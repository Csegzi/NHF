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
        for(Region region : level.getRegions()){
            if(!region.isLocked()){
                openregions.add(region);
            }
        }
        if(openregions.isEmpty()){
            return null;
        }
        Bear currentbear = new Bear(0,0);
        List<Zone> base = new ArrayList<>();
        base.add(new Zone(Level.BASE_X,Level.BASE_Y,Level.BASE_WIDTH,Level.BASE_HEIGHT));
        for(int i = 0; i<maxTries;i++){
            if(!Placement.tryPlace(openregions, currentbear, level.getObstacles(), 0, random,base)){
                continue;
            }
            if(Entity.distanceBetween(e,currentbear)<minDistance){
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

