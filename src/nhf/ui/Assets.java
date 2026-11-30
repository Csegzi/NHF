package nhf.ui;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;

import javax.imageio.ImageIO;

public class Assets {
    private static final File DIR = new File("assets");
    public static BufferedImage PLAYER, BEAR, TREE, STUMP, CAMPFIRE, DOG, CUSTOMER, VENDOR, FENCE_H, FENCE_V, FENCE_RUIN_H,FENCE_RUIN_V, FURNACE, SAWMILL, GROUNDER, TOWER, COUNTER, RAW_MEAT, GROUND_MEAT, COOKED_MEAT, MONEY, WOOD, PLANK = null;
    private Assets(){}

    private static BufferedImage read(String name){
        BufferedImage i;
        try{
            i = ImageIO.read(new File(DIR,name));
        }catch(IOException e){
            PrintStream s = System.err;
            s.print(name);
            return null;
        }
        return i;
    }

    public static void load(){
        PLAYER = read("player.png");
        BEAR = read("bear.png");
        TREE = read("tree.png");
        STUMP = read("stump.png");
        CAMPFIRE = read("campfire.png");
        DOG = read("dog.png");
        CUSTOMER = read("customer.png");
        VENDOR = read("vendor.png");
        FENCE_H = read("fence_h.png");
        FENCE_V = read("fence_v.png");
        FENCE_RUIN_H = read("fence_ruin_h.png");
        FENCE_RUIN_V = read("fence_ruin_v.png");
        FURNACE = read("furnace.png");
        SAWMILL = read("sawmill.png");
        GROUNDER = read("grounder.png");
        COUNTER = read("counter.png");
        TOWER = read("tower.png");
        RAW_MEAT = read("raw_meat.png");
        GROUND_MEAT = read("ground_meat.png");
        COOKED_MEAT = read("cooked_meat.png");
        MONEY = read("money.png");
        WOOD =read("wood.png");
        PLANK = read("plank.png");
    }
}
