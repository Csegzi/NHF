package nhf.world;

import nhf.combat.Damageable;
import nhf.entity.Player;

/**
 * Olyan téglalap alakú zóna, amely aktív állapotban folyamatosan gyógyítja a benne álló játékost.
 *
 * <p>A zóna inaktív állapotban jön létre; a kemence melletti zónát a pálya rögtön
 * aktiválja, a tábortűzhöz tartozót pedig a tábortűz megépítése kapcsolja be.
 */
public class HealZone extends Zone {
    /**
     * A gyógyítás mértéke életerő-egység per másodpercben.
     */
    private double heal;
    /**
     * Igaz, ha a zóna jelenleg gyógyít.
     */
    private boolean active;

    /**
     * Létrehoz egy inaktív gyógyító zónát.
     *
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param w a zóna szélessége pixelben
     * @param h a zóna magassága pixelben
     * @param heal a gyógyítás mértéke életerő-egység per másodpercben
     */
    public HealZone(double x, double y,double w,double h, double heal){
        super(x,y,w,h);
        this.heal = heal;
        active = false;
    }

    /**
     * Visszaadja a gyógyítás mértékét.
     *
     * @return a gyógyítás mértéke életerő-egység per másodpercben
     */
    public double getHeal(){
        return heal;
    }

    /**
     * Megadja, hogy a zóna aktív-e.
     *
     * @return igaz, ha a zóna jelenleg gyógyít
     */
    public boolean isActive(){
        return active;
    }

    /**
     * Be- vagy kikapcsolja a zónát.
     *
     * @param a igaz esetén a zóna gyógyít, hamis esetén nem
     */
    public void setActive(boolean a){
        active=a;
    }

    /**
     * Gyógyítja a játékost, ha a zóna aktív és a játékos átfed vele.
     *
     * <p>A gyógyítás mértéke arányos az eltelt idővel, így független a képkockasebességtől.
     * A játékos életereje nem nőhet a maximumánál nagyobbra.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     * @param p a játékos, akit a zóna gyógyít
     */
    public void heal(double dt, Player p){
        if(this.Overlaps(p) && isActive()){
            p.getHealth().heal(heal*dt);
        }
    }
}
