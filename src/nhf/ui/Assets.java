package nhf.ui;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.ArrayList;

import javax.imageio.ImageIO;

/**
 * A játék összes képének egyszeri betöltését és tárolását végző segédosztály.
 *
 * <p>A képeket a {@link #load()} egyszer, a program indulásakor olvassa be a
 * munkakönyvtárhoz viszonyított {@code assets/} mappából, és statikus mezőkben
 * tárolja, így a rajzoló kódnak nem kell minden képkockánál fájlt olvasnia.
 * Ha egy kép nem olvasható be, a hozzá tartozó mező {@code null} marad. A rajzoló
 * osztályok ezt ellenőrzik, és ilyenkor egyszerű színes alakzatokat rajzolnak
 * helyette, így a játék hiányzó képekkel is futtatható.
 *
 * <p>Az osztály nem példányosítható.
 */
public class Assets {
    /** A képfájlokat tartalmazó mappa, a munkakönyvtárhoz viszonyított {@code assets} könyvtár. */
    private static final File DIR = new File("assets");
    /**
     * A szereplők, pályaelemek, gépek és tárgyak betöltött képei.
     *
     * <p>Mindegyik mező {@code null}, amíg a {@link #load()} le nem fut, és akkor is az
     * marad, ha a fájl nem olvasható be; ilyenkor a rajzoló kód tartalék rajzolást
     * használ. A {@code BEAR_LEFT} a balra néző medve, a {@code FENCE_RUIN_H} és
     * {@code FENCE_RUIN_V} a lerombolt kerítés vízszintes és függőleges képe,
     * az {@code OPEN} a feloldott, a {@code LOCKED} a zárolt régiók háttérképe.
     */
    public static BufferedImage BEAR, BEAR_LEFT, TREE, STUMP, CAMPFIRE, DOG, CUSTOMER, VENDOR, FENCE_H, FENCE_V, FENCE_RUIN_H,FENCE_RUIN_V, WALL, FURNACE, SAWMILL, GROUNDER, TOWER, COUNTER, RAW_MEAT, GROUND_MEAT, COOKED_MEAT, MONEY, WOOD, PLANK, OPEN,LOCKED = null;
    /**
     * A játékos animációs képkockái páncélszint és animációs állapot szerint.
     *
     * <p>Az első index a páncélszint (0–4), a második az állapot a {@link #name}
     * tömb sorrendjében: 0 az álló, 1–4 a járás képkockái, 5 a támadás.
     * A fájlnév {@code "player_a" + páncélszint + "_" + állapot + ".png"} alakú.
     * Egy elem {@code null}, ha a hozzá tartozó kép nem olvasható be.
     */
    public static BufferedImage [][] PLAYER = new BufferedImage[5][6];
    /** A játékos animációs állapotainak fájlnévrészei a {@link #PLAYER} tömb második indexének sorrendjében. */
    public static String[] name = {"idle","walk0","walk1","walk2","walk3","attack"};
    /** Privát konstruktor, mert az osztály csak statikus tagokat tartalmaz, és nem kell példányosítani. */
    private Assets(){}

    /**
     * Beolvas egy képet az {@code assets} mappából.
     *
     * <p>Hiba esetén nem dob kivételt, hanem a fájl nevét kiírja a szabványos
     * hibakimenetre, és {@code null} értéket ad vissza, hogy a hívó tartalék
     * rajzolásra válthasson. Az {@link ImageIO#read(File)} akkor is {@code null}
     * értéket ad, ha a fájl formátumát nem ismeri fel.
     *
     * @param name a kép fájlneve az {@code assets} mappán belül, kiterjesztéssel együtt
     * @return a beolvasott kép, vagy {@code null}, ha nem sikerült beolvasni
     */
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

    /**
     * Betölti az összes képet a statikus mezőkbe.
     *
     * <p>A {@link GameFrame} konstruktora hívja meg egyszer, még a játékvilág első
     * kirajzolása előtt. Egy kép hibája nem állítja le a betöltést, csak az adott
     * mező marad {@code null}.
     */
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
