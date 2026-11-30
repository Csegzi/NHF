package nhf.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import nhf.entity.Bear;
import nhf.entity.Entity;

/**
 * Időközönként új medvéket hoz létre a pálya nyitott régióiban.
 *
 * <p>A medvék csak nyitott (nem lezárt) régióban, akadályoktól mentes helyen és a bázison
 * kívül jelenhetnek meg, és nem kerülhetnek túl közel a megadott entitáshoz (a játékoshoz),
 * hogy ne a szeme előtt bukkanjanak fel.
 */
public class Spawner {
    /**
     * A pálya, amelynek régióit és akadályait az elhelyezés használja.
     */
    private Level level;
    /**
     * A medvék helyének kiválasztásához használt véletlenszám-generátor.
     */
    private Random random;
    /**
     * Két medve megjelenése között eltelő idő másodpercben.
     */
    private double interval;
    /**
     * Az utolsó sikeres megjelenés óta felgyűlt idő másodpercben.
     */
    private double timer;
    /**
     * Az egyszerre a pályán lévő medvék maximális száma.
     */
    private int maxBears;
    /**
     * A megadott entitástól megkövetelt minimális távolság a megjelenéskor pixelben.
     */
    private double minDistance;
    /**
     * Egy megjelenési kísérlet során legfeljebb ennyi véletlen pozíciót próbál ki.
     */
    private int maxTries;

    /**
     * Létrehoz egy medvegenerátort az alapértelmezett beállításokkal.
     *
     * <p>Ötmásodpercenként próbál egy medvét létrehozni, legfeljebb 20 medvéig, a megadott
     * entitástól legalább 200 pixel távolságra, alkalmanként legfeljebb 10 kísérlettel.
     *
     * @param lvl a pálya, amelyen a medvék megjelennek
     * @param rand a pozíciók kiválasztásához használt véletlenszám-generátor
     */
    public Spawner(Level lvl, Random rand){
        level = lvl;
        random = rand;
        interval = 5;
        minDistance = 200;
        maxTries = 10;
        maxBears = 20;
    }

    /**
     * Megpróbál létrehozni egy medvét egy véletlen, érvényes helyen.
     *
     * <p>Legfeljebb {@code maxTries} alkalommal próbál a {@link Placement#tryPlace} segítségével
     * a nyitott régiók egyikében akadályoktól mentes, a bázison kívüli helyet találni. Egy hely
     * csak akkor elfogadható, ha a medve legalább {@code minDistance} pixelre van a megadott
     * entitástól. A létrehozott medvét nem adja hozzá a világhoz, ez a hívó feladata.
     *
     * @param e az entitás (jellemzően a játékos), amelytől a medvének távol kell lennie
     * @return az elhelyezett új medve, vagy {@code null}, ha nincs nyitott régió vagy egyik kísérlet sem sikerült
     */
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
    /**
     * Lépteti az időzítőt, és ha letelt az időköz, megpróbál egy új medvét létrehozni.
     *
     * <p>Nem hoz létre medvét, ha még nem telt le az időköz, vagy ha a medvék száma elérte a
     * maximumot. Az időzítőből csak sikeres létrehozás után von le egy időközt, így sikertelen
     * kísérlet esetén a következő frissítéskor újra próbálkozik.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     * @param currentBearCount a pályán jelenleg lévő medvék száma
     * @param e az entitás (jellemzően a játékos), amelytől a medvének távol kell lennie
     * @return az új medve, vagy {@code null}, ha ebben a frissítésben nem jött létre medve
     */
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

