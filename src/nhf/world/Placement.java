package nhf.world;

import java.util.List;
import java.util.Random;

import nhf.entity.Entity;

/**
 * Segédosztály entitások véletlenszerű, ütközésmentes elhelyezéséhez a pálya régióiban.
 */
public class Placement {
    /** Alapértelmezett konstruktor. Az osztály csak statikus metódust tartalmaz, ezért nem kell példányosítani. */
    public Placement() {
    }

    /**
     * Egyetlen kísérletet tesz arra, hogy az entitást egy véletlen helyre tegye.
     *
     * <p>Véletlenszerűen kiválaszt egy régiót a listából, azon belül pedig egy olyan véletlen
     * pozíciót, ahol az entitás teljes egészében a régióban marad, és oda állítja az entitást.
     * A kísérlet sikertelen, ha az entitás minden irányban {@code gap} pixellel megnövelt
     * befoglaló téglalapja egy szilárd akadállyal átfed, vagy ha az entitás egy tiltott zóna
     * {@code gap} pixellel megnövelt területébe lóg. A hézag biztosítja, hogy az elhelyezett
     * elemek ne kerüljenek túl közel egymáshoz.
     *
     * <p>Az entitás pozíciója sikertelen kísérlet után is megváltozik, ezért a hívó felelőssége
     * újrapróbálni vagy eldobni az entitást. A metódus az entitást nem adja hozzá egyik listához sem.
     *
     * @param regions a régiók, amelyek közül véletlenszerűen választ; nem lehet üres
     * @param candidate az elhelyezendő entitás, amelynek a pozícióját beállítja
     * @param obstacles az akadályok, amelyekkel az entitás nem ütközhet
     * @param gap a megkövetelt minimális távolság az akadályoktól és a tiltott zónáktól pixelben
     * @param rnd a használt véletlenszám-generátor; azonos állapotú generátorral az eredmény ismételhető
     * @param banned azok a zónák, amelyekbe az entitás nem kerülhet
     * @return igaz, ha a kiválasztott pozíció megfelelő, hamis, ha a kísérlet sikertelen
     */
    public static boolean tryPlace(List<Region> regions, Entity candidate, List<? extends Entity> obstacles, double gap, Random rnd,  List<Zone> banned){
        Region currentRegion = regions.get(rnd.nextInt(regions.size()));
        double x = rnd.nextDouble(currentRegion.getX(),currentRegion.getX()+currentRegion.getWidth()-candidate.getWidth());
        double y = rnd.nextDouble(currentRegion.getY(),currentRegion.getY()+currentRegion.getHeight()-candidate.getHeight());
        candidate.setX(x);
        candidate.setY(y);
        if(CollisionSystem.collides(x-gap, y-gap, candidate.getWidth()+2*gap, candidate.getHeight()+2*gap, obstacles)){
                return false;
        }
        for(Zone i : banned){
            if(Entity.isOverlappedX(candidate.getX(),candidate.getWidth(),i.getX()-gap,i.getWidth()+2*gap)){
                if(Entity.isOverlappedY(candidate.getY(), candidate.getHeight(), i.getY()-gap, i.getHeight()+2*gap)){
                    return false;
                }
            }
        }
        return true;
    }
}
