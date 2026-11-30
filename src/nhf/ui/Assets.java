package nhf.ui;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.ArrayList;

import javax.imageio.ImageIO;

public class Assets {
    private static final File DIR = new File("assets");
    public static BufferedImage BEAR, BEAR_LEFT, TREE, STUMP, CAMPFIRE, DOG, CUSTOMER, VENDOR, FENCE_H, FENCE_V, FENCE_RUIN_H,FENCE_RUIN_V, WALL, FURNACE, SAWMILL, GROUNDER, TOWER, COUNTER, RAW_MEAT, GROUND_MEAT, COOKED_MEAT, MONEY, WOOD, PLANK, OPEN,LOCKED = null;
    public static BufferedImage [][] PLAYER = new BufferedImage[5][6];
    public static String[] name = {"idle","walk0","walk1","walk2","walk3","attack"};
    private Assets(){}

    public static BufferedImage read(String name){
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
        for(int i=0;i<5;i++){
            for(int j =0;j<6;j++){
                PLAYER[i][j] = read("player_a"+i+"_"+name[j]+".png");
            }
        }
        BEAR = read("bear.png");
        BEAR_LEFT = read("bear_left.png");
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
        WALL = read("wall.png");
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
        OPEN = read("snow.png");
        LOCKED = read("snow_locked.png");
    }
}
