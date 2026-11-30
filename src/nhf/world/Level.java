package nhf.world;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import nhf.entity.Entity;
import nhf.entity.Player;
import nhf.entity.Vendor;
import nhf.item.ItemType;
import nhf.station.Machine;
import nhf.upgrade.UpgradeType;
import nhf.upgrade.UpgradeZone;
import nhf.station.Counter;

public class Level {
    public static final double BASE_X = 0;
    public static final double BASE_Y = 0;
    public static final double BASE_WIDTH = 600;
    public static final double BASE_HEIGHT = 450;
    private static final double GATE_Y = BASE_Y + (BASE_HEIGHT-100)/2;
    private List<Zone> banned;
    private double width, height;
    private List<Fence> fences;
    private List<Wall> walls;
    private List<Region> regions;
    private List<Machine> machines;
    private Counter counter;
    private List<Tree> trees;
    private Random random;
    private List<Entity> obstacles;
    private List<UpgradeZone> upgradeZones;
    private List<Tower> towers;
    private List<HealZone> healZones;
    private Campfire campfire;
    private Vendor vendor;

    public Level(long seed) {
        width = 2400;
        height = 1600;
        fences = new ArrayList<>();
        walls = new ArrayList<>();
        addHorizontalWall(BASE_X, BASE_X+BASE_WIDTH-25-200, BASE_Y+150);
        addVerticalFence(BASE_X, BASE_Y+175, BASE_Y+BASE_HEIGHT-25);
        addHorizontalFence(BASE_X, BASE_X+BASE_WIDTH, BASE_Y+BASE_HEIGHT-25);
        addVerticalFence(BASE_X+BASE_WIDTH-25, BASE_Y, GATE_Y);
        addVerticalFence(BASE_X+BASE_WIDTH-25, GATE_Y+100, BASE_Y+BASE_HEIGHT-25);
        regions = new ArrayList<>();
        regions.add(new Region("default", 0, 0, 1200, 800, false));
        regions.add(new Region("south", 0, 800, 1200, 800, true));
        regions.add(new Region("east",1200,0,1200,800,true));
        regions.add(new Region("southeast", 1200, 800, 1200, 800, true));
        banned = new ArrayList<>();
        banned.add(new Zone(BASE_X, BASE_Y, BASE_WIDTH, BASE_HEIGHT));
        machines = new ArrayList<>();
        machines.add(new Machine(BASE_X+25,BASE_Y+BASE_HEIGHT-75-25,150,75,ItemType.RAW_MEAT,ItemType.GROUND_MEAT,10,10,new Zone(BASE_X+25,BASE_Y+BASE_HEIGHT-75-30-25,60,30),new Zone(BASE_X+25+90,BASE_Y+BASE_HEIGHT-25-75-30,60,30),Color.gray));
        machines.add(new Machine(BASE_X+25+150+50,BASE_Y+BASE_HEIGHT-75-25, 150, 75,ItemType.GROUND_MEAT,ItemType.COOKED_MEAT,10,10,new Zone(BASE_X+25+150+50,BASE_Y+BASE_HEIGHT-75-30-25,60,30), new Zone(BASE_X+25+150+50+90,BASE_Y+BASE_HEIGHT-25-75-30,60,30),Color.DARK_GRAY));
        machines.add(new Machine(BASE_X+25+300+100,BASE_Y+BASE_HEIGHT-75-25,150,75,ItemType.WOOD, ItemType.PLANK,10,10,new Zone(BASE_X+25+300+100,BASE_Y+BASE_HEIGHT-75-30-25,60,30),new Zone(BASE_X+25+300+100+90,BASE_Y+BASE_HEIGHT-25-75-30,60,30),new Color(231,207,180)));
        counter = new Counter(BASE_X+BASE_WIDTH-25-275,BASE_Y,75,150,100,new Zone(BASE_X+BASE_WIDTH-25-200,BASE_Y,30,60),new Zone(BASE_X+BASE_WIDTH-25-200,BASE_Y+90,30,60),Color.CYAN);
        towers = new ArrayList<>();
        towers.add(new Tower(BASE_X+(BASE_WIDTH)/2-37.5, BASE_Y+BASE_HEIGHT+100, 75, 75));
        random = new Random(seed);
        vendor = new Vendor();
        obstacles = new ArrayList<>();
        obstacles.addAll(fences);
        obstacles.addAll(walls);
        obstacles.addAll(machines);
        obstacles.add(counter);
        obstacles.addAll(towers);
        upgradeZones = new ArrayList<>();
        upgradeZones.add(new UpgradeZone(regions.get(0).getX()+regions.get(0).getWidth()-50,regions.get(0).getY()+regions.get(0).getHeight()/2-25, UpgradeType.UNLOCK_REGION, 400, 15));
        upgradeZones.get(0).setRegionId("east");
        upgradeZones.add(new UpgradeZone(regions.get(0).getX()+regions.get(0).getWidth()/2-25,regions.get(0).getY()+regions.get(0).getHeight()-50, UpgradeType.UNLOCK_REGION, 500, 20));
        upgradeZones.get(1).setRegionId("south");
        upgradeZones.add(new UpgradeZone(regions.get(1).getX()+regions.get(1).getWidth()/2-25,regions.get(1).getY()+regions.get(1).getHeight()-50, UpgradeType.UNLOCK_REGION, 600, 30));
        upgradeZones.get(2).setRegionId("southeast");
        upgradeZones.add(new UpgradeZone(BASE_X+25, BASE_Y+200, UpgradeType.REPAIR_FENCE, 50, 10));
        upgradeZones.add(new UpgradeZone(vendor.getX()-60, 0, UpgradeType.BUY_DOG, 5, 0));
        upgradeZones.add(new UpgradeZone(vendor.getX()+vendor.getWidth()+10, 0, UpgradeType.BUY_ARMOR, 10, 0));
        int k=0;
        for(Tower t : towers){
            UpgradeZone u = new UpgradeZone(t.getCenterX()-UpgradeZone.UPGRADEZONE_WIDTH/2, t.getCenterY()-UpgradeZone.UPGRADEZONE_HEIGTH/2,UpgradeType.TOWER, 5, 2);
            u.setTowerIndex(k++);
            upgradeZones.add(u);
            banned.add(new Zone(t.getX(), t.getY(), t.getWidth(), t.getHeight()));            
        }
        for(UpgradeZone u : upgradeZones){
            banned.add(u.getZone());
        }
        trees = new ArrayList<>();
        for(int i = 0; i<40;i++){
            Tree newtree = new Tree(0,0);
            for(int j = 0;j<20;j++){
                if(Placement.tryPlace(regions, newtree, obstacles, 100, random,banned)){
                    trees.add(newtree);
                    obstacles.add(newtree);
                    break;
                }
            }
        }
        Machine furnace = machines.get(1);
        healZones = new ArrayList<>();
        HealZone furnicezone=new HealZone(furnace.getX()-15, furnace.getY()-50, furnace.getWidth()+30, furnace.getHeight()+50, 10);
        furnicezone.setActive(true);
        healZones.add(furnicezone);
        HealZone campfirezone = new HealZone((BASE_X+BASE_WIDTH-Campfire.CAMPFIRE_WIDTH)/2-75, BASE_Y+175, 200, 150, 20);
        campfire = new Campfire(campfirezone.getX()+75, campfirezone.getY(),campfirezone);
        healZones.add(campfirezone);
        upgradeZones.add(new UpgradeZone(campfire.getX(), campfire.getY(), UpgradeType.CAMPFIRE_BUILD, 0, 1));
        obstacles.add(campfire);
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

    public List<Machine> getMachines(){
        return machines;
    }

    public List<Tree> getTrees(){
        return trees;
    }

    public List<Wall> getWalls(){
        return walls;
    }

    public Counter getCounter(){
        return counter;
    }

    public List<Tower> getTowers(){
        return towers;
    }

    public List<UpgradeZone> getUpgradeZones(){
        return upgradeZones;
    }

    public Campfire getCampfire(){
        return campfire;
    }

    public List<HealZone> getHealZones(){
        return healZones;
    }

    public Vendor getVendor(){
        return vendor;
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
    private void addHorizontalWall(double x1, double x2, double y){
        for(double i = x1; i<x2; i+=100){
            walls.add(new Wall(i,y,Math.min(100,x2-i),25));
        }
    }
}
