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

/**
 * A játék pályája: létrehozza és tárolja a világ összes statikus elemét.
 *
 * <p>A pálya 2400 x 1600 pixeles, négy régióra oszlik, amelyek közül kezdetben csak a bal
 * felső ({@code default}) nyitott. A bal felső sarokban található a bázis a kerítéssel, a
 * gépekkel, a pulttal, a tábortűzzel és a gyógyító zónákkal, a bázison kívül egy
 * megépíthető torony áll, a fák pedig véletlenszerűen helyezkednek el.
 *
 * <p>A lerombolható vagy megépíthető elemek (kerítés, fa, torony, tábortűz) sosem kerülnek
 * ki a listákból; az állapotukat az {@code isSolid()} jelzi. Ezért a mentés index szerint
 * állíthatja vissza az állapotukat egy azonos maggal újra létrehozott pályán.
 */
public class Level {
    /**
     * A bázis bal felső sarkának x koordinátája pixelben.
     */
    public static final double BASE_X = 0;
    /**
     * A bázis bal felső sarkának y koordinátája pixelben.
     */
    public static final double BASE_Y = 0;
    /**
     * A bázis szélessége pixelben.
     */
    public static final double BASE_WIDTH = 600;
    /**
     * A bázis magassága pixelben.
     */
    public static final double BASE_HEIGHT = 450;
    /**
     * A bázis jobb oldali kerítésén nyitott, 100 pixel magas kapu felső szélének y koordinátája pixelben.
     *
     * <p>Úgy van kiszámítva, hogy a kapu függőlegesen a bázis közepén legyen.
     */
    private static final double GATE_Y = BASE_Y + (BASE_HEIGHT-100)/2;
    /**
     * Azok a zónák, ahová fát nem szabad elhelyezni.
     *
     * <p>Tartalmazza a bázist, a tornyokat és a fejlesztési zónákat, hogy a fák ne zárják el
     * ezeket. Csak a konstruktorban, a fák elhelyezésekor használt.
     */
    private List<Zone> banned;
    /**
     * A pálya mérete pixelben.
     */
    private double width, height;
    /**
     * A bázist körülvevő kerítésszakaszok.
     */
    private List<Fence> fences;
    /**
     * A bázison belüli falszakaszok, amelyek nem rombolhatók le.
     */
    private List<Wall> walls;
    /**
     * A pálya régiói, amelyek nyitott vagy lezárt állapotban lehetnek.
     */
    private List<Region> regions;
    /**
     * A feldolgozó gépek sorrendben: daráló, kemence, fűrésztelep.
     */
    private List<Machine> machines;
    /**
     * Az eladópult, ahol a vásárlók átveszik az árut.
     */
    private Counter counter;
    /**
     * A pályán elhelyezett fák, a kivágottakat is beleértve.
     */
    private List<Tree> trees;
    /**
     * A fák elhelyezéséhez használt, a konstruktorban kapott maggal inicializált véletlenszám-generátor.
     */
    private Random random;
    /**
     * Az ütközésvizsgálatban részt vevő összes akadály közös listája.
     *
     * <p>Kerítést, falat, gépeket, a pultot, a tornyokat, a fákat és a tábortüzet tartalmazza;
     * hogy egy elem éppen akadályoz-e, azt az {@code isSolid()} dönti el.
     */
    private List<Entity> obstacles;
    /**
     * A pályához tartozó fejlesztési zónák, amelyeken állva a játékos fizethet egy fejlesztésért.
     */
    private List<UpgradeZone> upgradeZones;
    /**
     * A pályán megépíthető tornyok.
     */
    private List<Tower> towers;
    /**
     * A pálya gyógyító zónái: a kemence melletti és a tábortűzhöz tartozó.
     */
    private List<HealZone> healZones;
    /**
     * A bázison belül megépíthető tábortűz.
     */
    private Campfire campfire;
    /**
     * A bázis mellett álló árus, akinek a közelében a kutya vásárlására szolgáló fejlesztési zóna van.
     */
    private Vendor vendor;

    /**
     * Felépíti a teljes pályát a megadott véletlenszám-maggal.
     *
     * <p>A kerítések, falak, régiók, gépek, a pult, a torony, a fejlesztési zónák, a gyógyító
     * zónák és a tábortűz helye rögzített. Egyedül a fák helye véletlenszerű: legfeljebb 40 fát
     * próbál elhelyezni, mindegyiket legfeljebb 20 kísérlettel, a {@link Placement#tryPlace}
     * segítségével, a régiókon belül, más akadályoktól legalább 100 pixel távolságra és a tiltott
     * zónákon kívül. Ha egy fát 20 próbálkozásra sem sikerül elhelyezni, kimarad.
     *
     * <p>A véletlenszám-generátor a megadott maggal jön létre, így azonos mag mellett a fák
     * elhelyezése és sorrendje mindig ugyanaz. Erre a betöltés épít: a mentés csak a magot és a
     * fák állapotát tárolja, a pozíciókat a pálya újragenerálása állítja elő.
     *
     * @param seed a fák elhelyezését meghatározó véletlenszám-mag
     */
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
        machines.add(new Machine(BASE_X+25,BASE_Y+BASE_HEIGHT-75-25,150,75,ItemType.RAW_MEAT,ItemType.GROUND_MEAT,10,10,new Zone(BASE_X+25,BASE_Y+BASE_HEIGHT-75-30-25,60,30),new Zone(BASE_X+25+90,BASE_Y+BASE_HEIGHT-25-75-30,60,30),"Grounder"));
        machines.add(new Machine(BASE_X+25+150+50,BASE_Y+BASE_HEIGHT-75-25, 150, 75,ItemType.GROUND_MEAT,ItemType.COOKED_MEAT,10,10,new Zone(BASE_X+25+150+50,BASE_Y+BASE_HEIGHT-75-30-25,60,30), new Zone(BASE_X+25+150+50+90,BASE_Y+BASE_HEIGHT-25-75-30,60,30),"Furnace"));
        machines.add(new Machine(BASE_X+25+300+100,BASE_Y+BASE_HEIGHT-75-25,150,75,ItemType.WOOD, ItemType.PLANK,10,10,new Zone(BASE_X+25+300+100,BASE_Y+BASE_HEIGHT-75-30-25,60,30),new Zone(BASE_X+25+300+100+90,BASE_Y+BASE_HEIGHT-25-75-30,60,30),"Sawmill"));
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
        upgradeZones.add(new UpgradeZone(regions.get(0).getX()+regions.get(0).getWidth()-50,regions.get(0).getY()+regions.get(0).getHeight()/2-25, UpgradeType.UNLOCK_REGION, 10, 0));
        upgradeZones.get(0).setRegionId("east");
        upgradeZones.add(new UpgradeZone(regions.get(0).getX()+regions.get(0).getWidth()/2-25,regions.get(0).getY()+regions.get(0).getHeight()-50, UpgradeType.UNLOCK_REGION, 500, 20));
        upgradeZones.get(1).setRegionId("south");
        upgradeZones.add(new UpgradeZone(regions.get(1).getX()+regions.get(1).getWidth()/2-25,regions.get(1).getY()+regions.get(1).getHeight()-50, UpgradeType.UNLOCK_REGION, 600, 30));
        upgradeZones.get(2).setRegionId("southeast");
        upgradeZones.add(new UpgradeZone(BASE_X+25, BASE_Y+200, UpgradeType.REPAIR_FENCE, 50, 10));
        upgradeZones.add(new UpgradeZone(vendor.getX()-60, 0, UpgradeType.BUY_DOG, 5, 0));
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

    /**
     * Visszaadja a pálya szélességét.
     *
     * @return a pálya szélessége pixelben
     */
    public double getWidth() {
        return width;
    }

    /**
     * Visszaadja a pálya magasságát.
     *
     * @return a pálya magassága pixelben
     */
    public double getHeight() {
        return height;
    }

    /**
     * Visszaadja a kerítésszakaszok listáját.
     *
     * @return a kerítésszakaszok módosítható listája, a lerombolt szakaszokat is beleértve
     */
    public List<Fence> getFences() {
        return fences;
    }

    /**
     * Visszaadja az ütközésvizsgálatban részt vevő akadályok listáját.
     *
     * @return az összes akadály módosítható listája, szilárdságtól függetlenül
     */
    public List<Entity> getObstacles(){
        return obstacles;
    }

    /**
     * Visszaadja a pálya régióit.
     *
     * @return a régiók módosítható listája
     */
    public List<Region> getRegions() {
        return regions;
    }

    /**
     * Visszaadja a feldolgozó gépeket.
     *
     * @return a gépek módosítható listája (daráló, kemence, fűrésztelep sorrendben)
     */
    public List<Machine> getMachines(){
        return machines;
    }

    /**
     * Visszaadja a pálya fáit.
     *
     * @return a fák módosítható listája, a kivágott fákat is beleértve
     */
    public List<Tree> getTrees(){
        return trees;
    }

    /**
     * Visszaadja a falszakaszokat.
     *
     * @return a falszakaszok módosítható listája
     */
    public List<Wall> getWalls(){
        return walls;
    }

    /**
     * Visszaadja az eladópultot.
     *
     * @return az eladópult
     */
    public Counter getCounter(){
        return counter;
    }

    /**
     * Visszaadja a tornyokat.
     *
     * @return a tornyok módosítható listája, a megépítetleneket is beleértve
     */
    public List<Tower> getTowers(){
        return towers;
    }

    /**
     * Visszaadja a pályához tartozó fejlesztési zónákat.
     *
     * @return a fejlesztési zónák módosítható listája; a játékvilág ehhez további zónákat ad hozzá
     */
    public List<UpgradeZone> getUpgradeZones(){
        return upgradeZones;
    }

    /**
     * Visszaadja a tábortüzet.
     *
     * @return a tábortűz, akár meg van építve, akár nincs
     */
    public Campfire getCampfire(){
        return campfire;
    }

    /**
     * Visszaadja a gyógyító zónákat.
     *
     * @return a gyógyító zónák módosítható listája
     */
    public List<HealZone> getHealZones(){
        return healZones;
    }

    /**
     * Visszaadja az árust.
     *
     * @return az árus
     */
    public Vendor getVendor(){
        return vendor;
    }

    /**
     * Függőleges kerítést épít 100 pixel hosszú szakaszokból a megadott x oszlopban.
     *
     * <p>Az utolsó szakasz rövidebb lehet, hogy a kerítés pontosan {@code y2}-ig érjen.
     * A szakaszok 25 pixel szélesek.
     *
     * @param x a kerítés bal szélének x koordinátája pixelben
     * @param y1 a kerítés felső végének y koordinátája pixelben
     * @param y2 a kerítés alsó végének y koordinátája pixelben (kizárólagos)
     */
    private void addVerticalFence(double x, double y1, double y2){
        for(double i = y1; i<y2; i+=100){
            fences.add(new Fence(x,i,25,Math.min(100,y2-i)));
        }
    }
    /**
     * Vízszintes kerítést épít 100 pixel hosszú szakaszokból a megadott y sorban.
     *
     * <p>Az utolsó szakasz rövidebb lehet, hogy a kerítés pontosan {@code x2}-ig érjen.
     * A szakaszok 25 pixel magasak.
     *
     * @param x1 a kerítés bal végének x koordinátája pixelben
     * @param x2 a kerítés jobb végének x koordinátája pixelben (kizárólagos)
     * @param y a kerítés felső szélének y koordinátája pixelben
     */
    private void addHorizontalFence(double x1, double x2, double y){
        for(double i = x1;i<x2;i+=100){
            fences.add(new Fence(i,y,Math.min(100,x2-i),25));
        }
    }
    /**
     * Vízszintes falat épít 100 pixel hosszú szakaszokból a megadott y sorban.
     *
     * <p>Az utolsó szakasz rövidebb lehet, hogy a fal pontosan {@code x2}-ig érjen.
     * A szakaszok 25 pixel magasak.
     *
     * @param x1 a fal bal végének x koordinátája pixelben
     * @param x2 a fal jobb végének x koordinátája pixelben (kizárólagos)
     * @param y a fal felső szélének y koordinátája pixelben
     */
    private void addHorizontalWall(double x1, double x2, double y){
        for(double i = x1; i<x2; i+=100){
            walls.add(new Wall(i,y,Math.min(100,x2-i),25));
        }
    }
}
