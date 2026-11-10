package nhf.world;

import java.util.ArrayList;
import java.util.List;

public class Level {
    private double width, height;
    private List<Fence> fences;
    private List<Region> regions;

    public Level() {
        width = 2400;
        height = 1600;
        fences = new ArrayList<>();
        fences.add(new Fence(350, 155, 100, 25));
        fences.add(new Fence(450, 155, 100, 25));
        fences.add(new Fence(350, 180, 25, 100));
        fences.add(new Fence(350, 280, 25, 100));
        fences.add(new Fence(350, 380, 100, 25));
        fences.add(new Fence(450, 380, 100, 25));
        fences.add(new Fence(550, 345, 25, 60));
        fences.add(new Fence(550, 155, 25, 60));
        fences.add(new Fence(960,640,25,100));
        fences.add(new Fence(960, 790,25,100));
        fences.add (new Fence(1100,700,100,25));
        regions = new ArrayList<>();
        regions.add(new Region("alap", 0, 0, 1800, 1200, false));
        regions.add(new Region("zart", 0, 1200, 1800, 400, true));
        regions.add(new Region("masik zart",1800,0,600,2600,true));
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
}
