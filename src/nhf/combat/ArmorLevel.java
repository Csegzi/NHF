package nhf.combat;

/**
 * A páncél egy szintje: a szinthez tartozó sebzéscsökkentés és a következő szint ára.
 *
 * <p>A játékos páncélszintjei egy listában vannak, és az aktuális szint ára az,
 * amennyibe a következő szintre lépés kerül. Ezért a legmagasabb szint ára 0.
 */
public class ArmorLevel {
    /** A szinten járó sebzéscsökkentés százalékban. */
    int protection;
    /** A következő páncélszint ára pénzben. */
    int price;

    /**
     * Létrehoz egy páncélszintet.
     *
     * @param prot a sebzéscsökkentés százalékban
     * @param price a következő szint ára pénzben
     */
    public ArmorLevel(int prot, int price){
        this.protection = prot;
        this.price = price;
    }

    /**
     * Visszaadja a szinten járó sebzéscsökkentést.
     *
     * @return a sebzéscsökkentés százalékban
     */
    public int getProtection(){
        return protection;
    }

    /**
     * Visszaadja a következő páncélszint árát.
     *
     * @return az ár pénzben; a legmagasabb szinten 0
     */
    public int getPrice(){
        return price;
    }
}
