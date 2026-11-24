package nhf.world;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import nhf.entity.Entity;
import nhf.item.ItemType;
import nhf.station.Machine;

public class Level {
    public static final double BASE_X = 150;
    public static final double BASE_Y = 150;
    public static final double BASE_WIDTH = 600;
    public static final double BASE_HEIGHT = 450;
    private static final double GATE_Y = BASE_Y + (BASE_HEIGHT-100)/2;
    private double width, height;
    private List<Fence> fences;
    private List<Region> regions;
    private List<Region> spawnregions;
    private List<Machine> machines;
    private List<Tree> trees;
    private Random random;
    private List<Entity> obstacles;

    public Level(long seed) {
        width = 2400;
        height = 1600;
        fences = new ArrayList<>();
        addHorizontalFence(BASE_X, BASE_X+BASE_WIDTH, BASE_Y);
        addVerticalFence(BASE_X, BASE_Y+25, BASE_Y+BASE_HEIGHT-25);
        addHorizontalFence(BASE_X, BASE_X+BASE_WIDTH, BASE_Y+BASE_HEIGHT-25);
        addVerticalFence(BASE_X+BASE_WIDTH-25, BASE_Y+25, GATE_Y);
        addVerticalFence(BASE_X+BASE_WIDTH-25, GATE_Y+100, BASE_Y+BASE_HEIGHT-25);
        regions = new ArrayList<>();
        regions.add(new Region("default", 0, 0, 1200, 800, false));
        regions.add(new Region("south", 0, 800, 1200, 800, true));
        regions.add(new Region("east",1200,0,1200,800,true));
        regions.add(new Region("southeast", 1200, 800, 1200, 800, true));
        spawnregions = new ArrayList<>();
        spawnregions.add(regions.get(0));
        spawnregions.add(regions.get(1));
        spawnregions.add(regions.get(2));
        spawnregions.add(regions.get(3));
        machines = new ArrayList<>();
        machines.add(new Machine(BASE_X+25,BASE_Y+25,150,75,ItemType.RAW_MEAT,ItemType.GROUND_MEAT,10,10,new Zone(BASE_X+25,BASE_Y+25+75,60,30),new Zone(BASE_X+25+90,BASE_Y+25+75,60,30),Color.gray));
        machines.add(new Machine(BASE_X+25+150+50,BASE_Y+25, 150, 75,ItemType.GROUND_MEAT,ItemType.COOKED_MEAT,10,10,new Zone(BASE_X+25+150+50,BASE_Y+25+75,60,30), new Zone(BASE_X+25+150+50+90,BASE_Y+25+75,60,30),Color.DARK_GRAY));
        random = new Random(seed);
        obstacles = new ArrayList<>();
        obstacles.addAll(fences);
        obstacles.addAll(machines);
        trees = new ArrayList<>();
        for(int i = 0; i<40;i++){
            Tree newtree = new Tree(0,0);
            for(int j = 0;j<20;j++){
                if(Placement.tryPlace(regions, newtree, obstacles, 100, random)){
                     trees.add(newtree);
                     obstacles.add(newtree);
                }
            }
        }
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public List<Fence> getFences() {
        return fences;
    }

    public List<Entity> getObstacles(){
        return obstacles;
    }

    public List<Region> getRegions() {
        return regions;
    }

    public List<Region> getSpawnRegions(){
        return spawnregions;
    }

    public List<Machine> getMachines(){
        return machines;
    }

    public List<Tree> getTrees(){
        return trees;
    }
    private void addVerticalFence(double x, double y1, double y2){
        for(double i = y1; i<y2; i+=100){
            fences.add(new Fence(x,i,25,Math.min(100,y2-i)));
        }
    }
    private void addHorizontalFence(double x1, double x2, double y){
        for(double i = x1;i<x2;i+=100){
            fences.add(new Fence(i,y,Math.min(100,x2-i),25));
        }
    }
}
