package nhf.combat;

/**
 * Egy fegyver (kard vagy fejsze) egy szintje: a szinthez tartozó fegyver és a következő szint ára.
 *
 * <p>Az aktuális szint ára az, amennyibe a következő szintre lépés kerül, ezért a
 * legmagasabb szint ára 0. A fejsze 0. szintjéhez nem tartozik fegyver
 * ({@code null}), mert a fejszét előbb meg kell vásárolni.
 */
public class WeaponLevel {
    /** A szinten használt fegyver; {@code null}, ha ezen a szinten nincs fegyver. */
    private Weapon weapon;
    /** A következő szint ára pénzben. */
    private int price;

    /**
     * Létrehoz egy fegyverszintet.
     *
     * @param w a szinten használt fegyver; lehet {@code null}
     * @param p a következő szint ára pénzben
     */
    public WeaponLevel(Weapon w, int p){
        weapon = w;
        price = p;
    }

    /**
     * Visszaadja a szinten használt fegyvert.
     *
     * @return a fegyver, vagy {@code null}, ha ezen a szinten nincs fegyver
     */
    public Weapon getWeapon(){
        return weapon;
    }

    /**
     * Visszaadja a következő szint árát.
     *
     * @return az ár pénzben; a legmagasabb szinten 0
     */
    public int getPrice(){
        return price;
    }
}
