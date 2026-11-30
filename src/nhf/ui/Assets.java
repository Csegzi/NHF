package nhf.ui;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.ArrayList;

import javax.imageio.ImageIO;

public class Assets {
    private static final File DIR = new File("assets");
    public static BufferedImage PLAYER, PLAYER_WALK_0, PLAYER_WALK_1, PLAYER_WALK_2, PLAYER_WALK_3, PLAYER_ATTACK, BEAR, BEAR_LEFT, TREE, STUMP, CAMPFIRE, DOG, CUSTOMER, VENDOR, FENCE_H, FENCE_V, FENCE_RUIN_H,FENCE_RUIN_V, WALL, FURNACE, SAWMILL, GROUNDER, TOWER, COUNTER, RAW_MEAT, GROUND_MEAT, COOKED_MEAT, MONEY, WOOD, PLANK = null;
    public static List<BufferedImage> movement = new ArrayList<>();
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
        PLAYER = read("player_a0_idle.png");
        movement.add(PLAYER_WALK_0 = read("player_a0_walk0.png"));
        movement.add(PLAYER_WALK_1 = read("player_a0_walk1.png"));
        movement.add(PLAYER_WALK_2 = read("player_a0_walk2.png"));
        movement.add(PLAYER_WALK_3 = read("player_a0_walk3.png"));
        PLAYER_ATTACK = read("player_a0_attack.png");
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
    }
}
