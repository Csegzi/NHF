package nhf.world;

import java.util.ArrayList;
import java.util.List;

public class Level {
    private double width, height;
    private List<Fence> fences;
    private List<Region> regions;
    private List<Region> spawnregions;

    public Level() {
        width = 2400;
        height = 1600;
        fences = new ArrayList<>();
        fences.add(new Fence(0, 555, 100, 25));
        fences.add(new Fence(100, 555, 100, 25));
        fences.add(new Fence(0, 580, 25, 100));
        fences.add(new Fence(0, 680, 25, 100));
        fences.add(new Fence(0, 780, 100, 25));
        fences.add(new Fence(100, 780, 100, 25));
        fences.add(new Fence(200, 745, 25, 60));
        fences.add(new Fence(200, 555, 25, 60));
        regions = new ArrayList<>();
        regions.add(new Region("default", 0, 0, 1200, 800, false));
        regions.add(new Region("south", 0, 800, 1200, 800, true));
        regions.add(new Region("west",1200,0,1200,800,true));
        regions.add(new Region("southwest", 1200, 800, 1200, 800, true));
        spawnregions = new ArrayList<>();
        spawnregions.add(regions.get(1));
        spawnregions.add(regions.get(2));
        spawnregions.add(regions.get(3));
        spawnregions.add(new Region("around base",0,0,1200,500,false));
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

    public List<Region> getRegions() {
        return regions;
    }

    public List<Region> getSpawnRegions(){
        return spawnregions;
    }
}
