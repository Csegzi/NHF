package nhf.combat;

/**
 * Egy sebezhető objektum életereje, maximális értékkel és százalékos sebzéscsökkentéssel.
 *
 * <p>A sebzést a {@link #damage(double)} a sebzéscsökkentéssel arányosan
 * csökkenti; ezt a játékos páncélja állítja be.
 */
public class Health {

    /** A maximális életerő. */
    private double max;
    /** Az aktuális életerő; a sebzés és a gyógyítás 0 és a maximum között tartja. */
    private double current;
    /** A sebzéscsökkentés százalékban; alapértéke 0. */
    private int protection;

    /**
     * Létrehoz egy életerőt a megadott maximális és kezdeti értékkel, sebzéscsökkentés nélkül.
     *
     * @param m a maximális életerő
     * @param c a kezdeti életerő
     */
    public Health(double m, double c){
        max = m;
        current = c;
        protection = 0;
    }

    /**
     * Sebzést okoz, a sebzéscsökkentés százalékával csökkentve.
     *
     * <p>A ténylegesen levont érték {@code dmg * (100 - protection) / 100}, és az
     * életerő nem csökken 0 alá.
     *
     * @param dmg a sebzés életerőpontban, a sebzéscsökkentés előtt
     */
    public void damage(double dmg){
        current = Math.max(current - (dmg*((double)(100-protection)/100.0)),0);
    }
    /**
     * Gyógyítja az objektumot; az életerő legfeljebb a maximumig nő.
     *
     * @param heal a visszaadott életerő pontban
     */
    public void heal(double heal){
        current = Math.min(current+heal,max);
    }
    /**
     * Megadja, hogy az életerő elfogyott-e.
     *
     * @return {@code true}, ha az aktuális életerő legfeljebb 0
     */
    public boolean isDead(){
        return current<=0;
    }
    /**
     * Visszaadja az aktuális és a maximális életerő arányát.
     *
     * @return 0 és 1 közötti arány; ebből számolja a kirajzolás az életerőcsík kitöltését
     */
    public double getRatio(){
        return current/max;
    }
    /**
     * Visszaadja az aktuális életerőt.
     *
     * @return az aktuális életerő pontban
     */
    public double getCurrent() {
        return current;
    }

    /**
     * Beállítja az aktuális életerőt.
     *
     * <p>Az értéket nem korlátozza 0 és a maximum közé.
     *
     * @param c az új életerő pontban
     */
    public void setCurrent(double c){
        current = c;
    }
    
    /**
     * Visszaadja a maximális életerőt.
     *
     * @return a maximális életerő pontban
     */
    public double getMax(){
        return max;
    }
    /**
     * Megnöveli a maximális életerőt; az aktuális életerőt nem változtatja.
     *
     * @param addition a maximumhoz adott életerő pontban
     */
    public void addMax(double addition){
        max += addition;
    }

    /**
     * Visszaadja a sebzéscsökkentést.
     *
     * @return a sebzéscsökkentés százalékban
     */
    public int getProtection(){
        return protection;
    }

    /**
     * Beállítja a sebzéscsökkentést; a játékos páncélszintjének váltásakor hívódik.
     *
     * @param p a sebzéscsökkentés százalékban
     */
    public void setProtection(int p){
        protection = p;
    }
}
