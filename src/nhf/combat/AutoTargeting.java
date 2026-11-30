package nhf.combat;

import java.util.ArrayList;
import java.util.List;

import nhf.entity.Entity;

/**
 * Segédosztály a legközelebbi élő célpont automatikus kiválasztásához.
 *
 * <p>A játékos, a kutya, a tornyok és a medvék is ezzel választják ki, kit
 * támadjanak, így a játékosnak nem kell célozni.
 */
public class AutoTargeting {
    /** Alapértelmezett konstruktor. Az osztály csak statikus metódust tartalmaz, ezért nem kell példányosítani. */
    public AutoTargeting() {
    }

    /**
     * Megkeresi a jelöltek közül a hatótávon belüli legközelebbi élő célpontot.
     *
     * <p>A halott és a világból már eltávolított jelöltek nem számítanak. A távolság
     * a két befoglaló téglalap közötti rés
     * ({@link Entity#distanceBetween(Entity, Entity)}), így az egymást érintő
     * entitások távolsága 0. Azonos távolság esetén a lista későbbi eleme nyer.
     *
     * @param <T> a célpont típusa, amely entitás és sebezhető is
     * @param from az az entitás, amelytől a távolságot méri
     * @param canditates a lehetséges célpontok listája; lehet {@code null}
     * @param range a legnagyobb megengedett távolság pixelben, a határt is beleértve
     * @return a legközelebbi megfelelő célpont, vagy {@code null}, ha nincs ilyen
     */
    static public <T extends Entity&Damageable> T findNearest(Entity from, List<T> canditates, double range){
        if(canditates == null){
            return null;
        }
        T nearest=null;
        double nearestdistance = range;
        for(T e: canditates){
            if(!e.getHealth().isDead() && !e.isRemoved()){
                double currentdistance= Entity.distanceBetween(from, e);
                if(currentdistance<=nearestdistance){
                    nearest = e;
                    nearestdistance = currentdistance;
                }
            }
        }
        return nearest;
    }
}
